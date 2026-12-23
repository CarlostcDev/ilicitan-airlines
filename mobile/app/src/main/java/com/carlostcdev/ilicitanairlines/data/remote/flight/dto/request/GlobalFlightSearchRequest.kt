package com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request

import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class GlobalFlightSearchRequest(
    val originIata: String,
    @Serializable(with = LocalDateSerializer::class)
    val departureDate: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    val returnDate: LocalDate? = null,
    val passengers: Int = 1,
    val cabinClass: String = "ECONOMY"
)