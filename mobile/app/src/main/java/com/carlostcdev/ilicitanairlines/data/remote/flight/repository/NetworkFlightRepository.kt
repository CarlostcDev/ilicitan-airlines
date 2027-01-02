package com.carlostcdev.ilicitanairlines.data.remote.flight.repository

import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.GlobalFlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightSearchResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightStatusResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.GlobalFlightDestinationResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.service.FlightApiService
import javax.inject.Inject

class NetworkFlightRepository @Inject constructor(
    private val flightApiService: FlightApiService
) : FlightRepository {
    override suspend fun searchFlights(request: FlightSearchRequest): FlightSearchResponse = flightApiService.searchFlights(request)
    override suspend fun searchGlobalFlights(request: GlobalFlightSearchRequest): List<GlobalFlightDestinationResponse> = flightApiService.searchGlobalFlights(request)
    override suspend fun getFlightStatus(flightIata: String, departureDate: String): FlightStatusResponse = flightApiService.getFlightStatus(flightIata, departureDate)
}