package com.carlostcdev.ilicitanairlines.data.remote

import com.carlostcdev.ilicitanairlines.data.remote.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.dto.response.FlightSearchResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface FlightApiService {
    @POST("flights/search")
    suspend fun searchFlights(@Body request: FlightSearchRequest): FlightSearchResponse
}