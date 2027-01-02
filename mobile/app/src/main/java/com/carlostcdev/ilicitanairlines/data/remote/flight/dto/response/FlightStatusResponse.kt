package com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response

import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.model.enums.FlightStatus
import com.carlostcdev.ilicitanairlines.util.serializers.OffsetDateTimeSerializer
import kotlinx.serialization.Serializable
import java.time.OffsetDateTime

@Serializable
data class FlightStatusResponse(
    val flightIata: String,
    val aircraftModel: String,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val departureTimeUtc: OffsetDateTime?,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val arrivalTimeUtc: OffsetDateTime?,
    val originTimezone: String,
    val destinationTimezone: String,
    val originAirport: AirportResponse,
    val destinationAirport: AirportResponse,
    val durationMinutes: Long,
    val status: FlightStatus
)