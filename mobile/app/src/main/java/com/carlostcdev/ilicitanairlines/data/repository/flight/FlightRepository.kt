package com.carlostcdev.ilicitanairlines.data.repository.flight

import com.carlostcdev.ilicitanairlines.data.remote.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.dto.response.FlightSearchResponse

interface FlightRepository {
    suspend fun searchFlights(request: FlightSearchRequest): FlightSearchResponse
}