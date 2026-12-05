package com.carlostcdev.ilicitanairlines.data.remote

import com.carlostcdev.ilicitanairlines.model.Airport
import retrofit2.http.GET
import retrofit2.http.Path

interface AirportApiService {
    @GET("airports/departures")
    suspend fun getDepartureAirports(): List<Airport>

    @GET("airports/departures/{id}")
    suspend fun getArrivalAirports(@Path("id") id: Long): List<Airport>
}