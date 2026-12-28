package com.carlostcdev.ilicitanairlines.data.remote.reservation.repository

import com.carlostcdev.ilicitanairlines.data.local.reservation.SavedReservation
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ApiDataRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.CreateReservationRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ReservationAccessRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ApiDataResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.BoardingPassResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.CheckinResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCancellationResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCheckoutResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationDetailResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationFlightResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationPageResponse

interface ReservationRepository {
    suspend fun createReservation(request: CreateReservationRequest, sessionId: String?): ReservationCheckoutResponse
    suspend fun getReservations(sessionId: String, page: Int = 0, size: Int = 20): ReservationPageResponse
    suspend fun getSavedReservations(): List<SavedReservation>
    suspend fun addReservation(request: ReservationAccessRequest): SavedReservation
    suspend fun removeReservation(reservationId: Long)
    suspend fun getReservation(access: ReservationAccess): ReservationDetailResponse
    suspend fun getFlights(access: ReservationAccess): List<ReservationFlightResponse>
    suspend fun getFlight(access: ReservationAccess, segmentId: Long): ReservationFlightResponse
    suspend fun getApiData(access: ReservationAccess, ticketId: Long): ApiDataResponse
    suspend fun updateApiData(access: ReservationAccess, ticketId: Long, request: ApiDataRequest): ApiDataResponse
    suspend fun getCheckin(access: ReservationAccess, segmentId: Long): CheckinResponse
    suspend fun checkIn(access: ReservationAccess, segmentId: Long): CheckinResponse
    suspend fun getBoardingPasses(access: ReservationAccess, segmentId: Long): List<BoardingPassResponse>
    suspend fun cancelReservation(access: ReservationAccess): ReservationCancellationResponse
}
