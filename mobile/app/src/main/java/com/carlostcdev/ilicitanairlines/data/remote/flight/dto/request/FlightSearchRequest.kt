package com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request

import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class FlightSearchRequest(
    val originIata: String,
    val destinationIata: String,
    @Serializable(with = LocalDateSerializer::class)
    val departureDate: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    val returnDate: LocalDate? = null,
    val passengers: Int,
    val cabinClass: String
)