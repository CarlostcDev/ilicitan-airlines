package com.carlostcdev.ilicitanairlines.ui.screens.flights

import com.carlostcdev.ilicitanairlines.model.Flight

data class FlightsUiState(
    val outboundFlights: List<Flight> = emptyList(),
    val returnFlights: List<Flight> = emptyList(),
    val selectedOutbound: Flight? = null,
    val selectedReturn: Flight? = null,
    val isLoading: Boolean = true,
    val isError: Boolean = false
)
