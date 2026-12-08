package com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response

import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import kotlinx.serialization.Serializable

@Serializable
data class GlobalFlightDestinationResponse(
    val airportResponse: AirportResponse,
    val cheapestPrice: Double
)
