package com.carlostcdev.ilicitanairlines.data.remote.flight.repository

import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.GlobalFlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightSearchResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightStatusResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.GlobalFlightDestinationResponse

interface FlightRepository {
    suspend fun searchFlights(request: FlightSearchRequest): FlightSearchResponse
    suspend fun searchGlobalFlights(request: GlobalFlightSearchRequest): List<GlobalFlightDestinationResponse>
    suspend fun getFlightStatus(flightIata: String, departureDate: String): FlightStatusResponse
}