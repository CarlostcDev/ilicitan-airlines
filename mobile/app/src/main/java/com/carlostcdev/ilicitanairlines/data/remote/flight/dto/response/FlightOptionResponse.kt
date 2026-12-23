package com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response

import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateTimeSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class FlightOptionResponse(
    val id: Long,
    val flightNumber: String,
    val originIata: String,
    val destinationIata: String,
    @Serializable(with = LocalDateTimeSerializer::class)
    val departureTime: LocalDateTime,
    @Serializable(with = LocalDateTimeSerializer::class)
    val arrivalTime: LocalDateTime,
    @Serializable(with = LocalDateTimeSerializer::class)
    val estimatedDepartureTime: LocalDateTime? = null,
    @Serializable(with = LocalDateTimeSerializer::class)
    val estimatedArrivalTime: LocalDateTime? = null,
    val durationMinutes: Long,
    val status: String,
    val aircraftModel: String,
    val fares: List<FlightFareOptionResponse>
)