package com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class FlightSearchResponse(
    val outboundFlights: List<FlightOptionResponse>,
    val returnFlights: List<FlightOptionResponse>
)