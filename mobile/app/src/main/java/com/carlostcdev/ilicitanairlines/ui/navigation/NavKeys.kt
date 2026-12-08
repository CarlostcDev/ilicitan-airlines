package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.util.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data object Home: NavKey

@Serializable
data class Flights(
    val originAirportResponse: AirportResponse,
    val destinationAirportResponse: AirportResponse,
    @Serializable(with = LocalDateSerializer::class)
    val startDate: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    val endDate: LocalDate? = null,
    val passengers: Int = 1,
    val cabinClass: String = "ECONOMY",
    val isReturn: Boolean = false
) : NavKey

@Serializable
data class Baggages(
    val originCity: String,
    val destinationCity: String,
    val isRoundTrip: Boolean = false
) : NavKey

@Serializable
data class Seats(
    val originCity: String,
    val destinationCity: String,
    val isRoundTrip: Boolean = false
) : NavKey

@Serializable
data object Search: NavKey

@Serializable
data object Reservations: NavKey

@Serializable
data object Profile: NavKey

@Serializable
data object Configuration: NavKey