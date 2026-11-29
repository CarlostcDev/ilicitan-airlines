package com.carlostcdev.ilicitanairlines.ui.screens.flights

import androidx.lifecycle.ViewModel
import com.carlostcdev.ilicitanairlines.model.Flight
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FlightsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FlightsUiState())
    val uiState: StateFlow<FlightsUiState> = _uiState.asStateFlow()

    fun setOutboundFlight(flight: Flight) {
        _uiState.update {
            it.copy(selectedOutbound = flight)
        }
    }

    fun setReturnFlight(flight: Flight) {
        _uiState.update {
            it.copy(selectedReturn = flight)
        }
    }
}