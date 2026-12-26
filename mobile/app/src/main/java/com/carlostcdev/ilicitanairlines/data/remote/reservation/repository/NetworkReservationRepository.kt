package com.carlostcdev.ilicitanairlines.data.remote.reservation.repository

import com.carlostcdev.ilicitanairlines.data.network.SessionTag
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.CreateReservationRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCheckoutResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.service.ReservationApiService
import com.carlostcdev.ilicitanairlines.di.Authenticated
import javax.inject.Inject

class NetworkReservationRepository @Inject constructor(
    private val reservationApiService: ReservationApiService,
    @param:Authenticated private val authenticatedReservationApiService: ReservationApiService
) : ReservationRepository {
    override suspend fun createReservation(request: CreateReservationRequest, sessionId: String?): ReservationCheckoutResponse {
        return if (sessionId == null) {
            reservationApiService.createReservation(request, null)
        } else {
            authenticatedReservationApiService.createReservation(request, SessionTag(sessionId))
        }
    }
}