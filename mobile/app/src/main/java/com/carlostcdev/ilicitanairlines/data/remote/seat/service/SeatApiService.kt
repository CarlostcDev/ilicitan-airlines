package com.carlostcdev.ilicitanairlines.data.remote.seat.service

import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SeatApiService {
    @GET("flight-seats/{flightId}")
    suspend fun getSeatMap(@Path("flightId") flightId: Long, @Query("cabinClass") cabinClass: String, @Query("commercialFareId") commercialFareId: Long): SeatMapResponse
}