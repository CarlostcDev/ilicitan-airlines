package com.carlostcdev.ilicitanairlines.data.remote.flight.service

import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.GlobalFlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightSearchResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightStatusResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.GlobalFlightDestinationResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface FlightApiService {
    @POST("flights/search")
    suspend fun searchFlights(@Body request: FlightSearchRequest): FlightSearchResponse

    @POST("flights/search/global")
    suspend fun searchGlobalFlights(@Body request: GlobalFlightSearchRequest): List<GlobalFlightDestinationResponse>

    @GET("flights/status")
    suspend fun getFlightStatus(@Query("flightIata") flightIata: String, @Query("departureDate") departureDate: String): FlightStatusResponse
}