package com.carlostcdev.ilicitanairlines.data.repository.flight

import com.carlostcdev.ilicitanairlines.data.remote.FlightApiService
import com.carlostcdev.ilicitanairlines.data.remote.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.dto.response.FlightSearchResponse

class NetworkFlightRepository(
    private val flightApiService: FlightApiService
) : FlightRepository {
    override suspend fun searchFlights(request: FlightSearchRequest): FlightSearchResponse {
        return flightApiService.searchFlights(request)
    }
}