package com.carlostcdev.ilicitanairlines.data.remote.reservation.repository

import com.carlostcdev.ilicitanairlines.data.local.reservation.ReservationStorage
import com.carlostcdev.ilicitanairlines.data.local.reservation.SavedReservation
import com.carlostcdev.ilicitanairlines.data.network.SessionTag
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ApiDataRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.CreateReservationRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ReservationAccessRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ApiDataResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.BoardingPassResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.CheckinResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationAccessResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCancellationResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCheckoutResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationDetailResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationFlightResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationPageResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.service.ReservationApiService
import com.carlostcdev.ilicitanairlines.di.Authenticated
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import java.time.Instant
import javax.inject.Inject

class NetworkReservationRepository @Inject constructor(
    private val reservationApiService: ReservationApiService,
    @param:Authenticated private val authenticatedReservationApiService: ReservationApiService,
    private val reservationStorage: ReservationStorage
) : ReservationRepository {
    private val accessMutex = Mutex()
    private val accessTokens = mutableMapOf<SavedReservation, ReservationAccessResponse>()

    override suspend fun createReservation(request: CreateReservationRequest, sessionId: String?): ReservationCheckoutResponse =
        if (sessionId == null) reservationApiService.createReservation(request, null)
        else authenticatedReservationApiService.createReservation(request, SessionTag(sessionId))

    override suspend fun getReservations(sessionId: String, page: Int, size: Int): ReservationPageResponse =
        authenticatedReservationApiService.getReservations(page, size, SessionTag(sessionId))

    override suspend fun getSavedReservations(): List<SavedReservation> = reservationStorage.getReservations()

    override suspend fun addReservation(request: ReservationAccessRequest): SavedReservation = accessMutex.withLock {
        val access = reservationApiService.openReservation(request)
        val reservation = SavedReservation(access.reservationId, request.bookingReference, request.passengerName)
        reservationStorage.save(reservation)
        accessTokens.keys.removeAll { it.reservationId == reservation.reservationId }
        accessTokens[reservation] = access
        reservation
    }

    override suspend fun removeReservation(reservationId: Long) {
        accessMutex.withLock {
            reservationStorage.remove(reservationId)
            accessTokens.keys.removeAll { it.reservationId == reservationId }
        }
    }

    private suspend fun tokenFor(reservation: SavedReservation): String = accessMutex.withLock {
        val cached = accessTokens[reservation]
        if (cached != null && Instant.now().plusSeconds(30).isBefore(cached.expiresAt)) return@withLock cached.accessToken

        val access = reservationApiService.openReservation(reservation.toRequest())
        if (access.reservationId != reservation.reservationId) throw SerializationException("Reservation mismatch")
        accessTokens[reservation] = access
        access.accessToken
    }

    private suspend fun <T> withAccess(
        access: ReservationAccess,
        block: suspend (ReservationApiService, String?, SessionTag?) -> T
    ): T = when (access) {
        is ReservationAccess.Account -> block(authenticatedReservationApiService, null, SessionTag(access.sessionId))
        is ReservationAccess.Saved -> block(reservationApiService, tokenFor(access.reservation), null)
    }

    override suspend fun getReservation(access: ReservationAccess): ReservationDetailResponse =
        withAccess(access) { api, token, tag -> api.getReservation(access.reservationId, token, tag) }

    override suspend fun getFlights(access: ReservationAccess): List<ReservationFlightResponse> =
        withAccess(access) { api, token, tag -> api.getFlights(access.reservationId, token, tag) }

    override suspend fun getFlight(access: ReservationAccess, segmentId: Long): ReservationFlightResponse =
        withAccess(access) { api, token, tag -> api.getFlight(access.reservationId, segmentId, token, tag) }

    override suspend fun getApiData(access: ReservationAccess, ticketId: Long): ApiDataResponse =
        withAccess(access) { api, token, tag -> api.getApiData(access.reservationId, ticketId, token, tag) }

    override suspend fun updateApiData(access: ReservationAccess, ticketId: Long, request: ApiDataRequest): ApiDataResponse =
        withAccess(access) { api, token, tag -> api.updateApiData(access.reservationId, ticketId, request, token, tag) }

    override suspend fun getCheckin(access: ReservationAccess, segmentId: Long): CheckinResponse =
        withAccess(access) { api, token, tag -> api.getCheckin(access.reservationId, segmentId, token, tag) }

    override suspend fun checkIn(access: ReservationAccess, segmentId: Long): CheckinResponse =
        withAccess(access) { api, token, tag -> api.checkIn(access.reservationId, segmentId, token, tag) }

    override suspend fun getBoardingPasses(access: ReservationAccess, segmentId: Long): List<BoardingPassResponse> =
        withAccess(access) { api, token, tag -> api.getBoardingPasses(access.reservationId, segmentId, token, tag) }

    override suspend fun cancelReservation(access: ReservationAccess): ReservationCancellationResponse =
        withAccess(access) { api, token, tag -> api.cancelReservation(access.reservationId, token, tag) }
}
