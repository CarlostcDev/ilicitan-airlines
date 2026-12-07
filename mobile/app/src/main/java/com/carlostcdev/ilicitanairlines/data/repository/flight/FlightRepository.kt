package com.carlostcdev.ilicitanairlines.data.repository.flight

import com.carlostcdev.ilicitanairlines.data.remote.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.dto.request.GlobalFlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.dto.response.FlightSearchResponse
import com.carlostcdev.ilicitanairlines.data.remote.dto.response.GlobalFlightDestinationResponse

interface FlightRepository {
    suspend fun searchFlights(request: FlightSearchRequest): FlightSearchResponse
    suspend fun searchGlobalFlights(request: GlobalFlightSearchRequest): List<GlobalFlightDestinationResponse>
}