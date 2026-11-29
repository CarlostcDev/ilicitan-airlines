package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Home: NavKey

@Serializable
data object Search: NavKey

@Serializable
data object Reservations: NavKey

@Serializable
data object Profile: NavKey

@Serializable
data object Configuration: NavKey