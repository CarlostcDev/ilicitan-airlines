package com.carlostcdev.ilicitanairlines.data.repository.flight

import com.carlostcdev.ilicitanairlines.data.remote.FlightApiService
import com.carlostcdev.ilicitanairlines.data.remote.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.dto.request.GlobalFlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.dto.response.FlightSearchResponse
import com.carlostcdev.ilicitanairlines.data.remote.dto.response.GlobalFlightDestinationResponse
import javax.inject.Inject

class NetworkFlightRepository @Inject constructor(
    private val flightApiService: FlightApiService
) : FlightRepository {
    override suspend fun searchFlights(request: FlightSearchRequest): FlightSearchResponse {
        return flightApiService.searchFlights(request)
    }

    override suspend fun searchGlobalFlights(request: GlobalFlightSearchRequest): List<GlobalFlightDestinationResponse> {
        return flightApiService.searchGlobalFlights(request)
    }
}