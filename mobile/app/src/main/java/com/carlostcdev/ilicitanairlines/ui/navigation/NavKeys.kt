package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.util.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data object Home: NavKey

@Serializable
data class Flights(
    val originIataCode: String,
    val destinationIataCode: String,
    @Serializable(with = LocalDateSerializer::class)
    val startDate: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    val endDate: LocalDate
) : NavKey

@Serializable
data object Search: NavKey

@Serializable
data object Reservations: NavKey

@Serializable
data object Profile: NavKey

@Serializable
data object Configuration: NavKey