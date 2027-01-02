package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Home: NavKey

@Serializable
data class Flights(val isReturn: Boolean = false): NavKey

@Serializable
data object Baggages: NavKey

@Serializable
data class Seats(val isReturn: Boolean = false): NavKey

@Serializable
data object Payment: NavKey

@Serializable
data object Search: NavKey

@Serializable
data object Reservations: NavKey

@Serializable
data class ReservationDetail(val reservationId: Long): NavKey

@Serializable
data object Profile: NavKey

@Serializable
data object Settings: NavKey

@Serializable
data object Login: NavKey

@Serializable
data object Register: NavKey

@Serializable
data object Welcome: NavKey

@Serializable
data object ResetPassword: NavKey

@Serializable
data object Passengers: NavKey

@Serializable
data class StatusFlight(val flightIata: String, val departureDate: String): NavKey
