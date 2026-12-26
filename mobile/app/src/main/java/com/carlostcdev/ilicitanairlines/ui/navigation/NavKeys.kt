package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import kotlinx.serialization.Serializable

@Serializable
data object Home: NavKey

@Serializable
data class Flights(val isReturn: Boolean = false): NavKey

@Serializable
data object Baggages: NavKey

@Serializable
data object Seats: NavKey

@Serializable
data class SeatMap(val flightType: FlightType, val passengerNumber: Int): NavKey

@Serializable
data object TravelResume: NavKey

@Serializable
data object Payment: NavKey

@Serializable
data object Search: NavKey

@Serializable
data object Reservations: NavKey

@Serializable
data object Profile: NavKey

@Serializable
data object Configuration: NavKey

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