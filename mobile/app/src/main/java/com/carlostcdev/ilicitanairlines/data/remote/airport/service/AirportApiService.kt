package com.carlostcdev.ilicitanairlines.data.remote.airport.service

import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface AirportApiService {
    @GET("airports/departures")
    suspend fun getDepartureAirports(): List<AirportResponse>

    @GET("airports/departures/{id}")
    suspend fun getArrivalAirports(@Path("id") id: Long): List<AirportResponse>
}