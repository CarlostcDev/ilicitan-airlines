package com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response

import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GlobalFlightDestinationResponse(
    @SerialName("airport")
    val airportResponse: AirportResponse,
    val cheapestPrice: Double
)
