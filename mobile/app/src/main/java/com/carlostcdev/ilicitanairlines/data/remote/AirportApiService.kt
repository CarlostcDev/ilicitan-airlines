package com.carlostcdev.ilicitanairlines.data.remote

import com.carlostcdev.ilicitanairlines.model.Airport
import retrofit2.http.GET

interface AirportApiService {
    @GET("airports/departures")
    suspend fun getDepartureAirports(): List<Airport>
}