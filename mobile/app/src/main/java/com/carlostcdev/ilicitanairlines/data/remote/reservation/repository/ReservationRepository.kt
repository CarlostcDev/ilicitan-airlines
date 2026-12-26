package com.carlostcdev.ilicitanairlines.data.remote.reservation.repository

import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.CreateReservationRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCheckoutResponse

interface ReservationRepository {
    suspend fun createReservation(request: CreateReservationRequest, sessionId: String?): ReservationCheckoutResponse
}