package com.carlostcdev.ilicitanairlines.data.remote.reservation.service

import com.carlostcdev.ilicitanairlines.data.network.SessionTag
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.CreateReservationRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCheckoutResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Tag

interface ReservationApiService {
    @POST("reservations")
    suspend fun createReservation(
        @Body request: CreateReservationRequest,
        @Tag sessionTag: SessionTag?
    ): ReservationCheckoutResponse
}