package com.carlostcdev.ilicitanairlines.ui.screens.booking.flights

import com.carlostcdev.ilicitanairlines.model.Flight

data class FlightsUiState(
    val outboundFlights: List<Flight> = emptyList(),
    val returnFlights: List<Flight> = emptyList(),
    val isLoading: Boolean = true,
    val isError: Boolean = false
)