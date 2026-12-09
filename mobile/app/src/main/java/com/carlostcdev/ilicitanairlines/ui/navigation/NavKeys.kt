package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Home: NavKey

@Serializable
data class Flights(val isReturn: Boolean = false): NavKey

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