package com.carlostcdev.ilicitanairlines.ui.screens.statusflight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.flight.repository.FlightRepository
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.request
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatusFlightViewModel @Inject constructor(
    private val flightRepository: FlightRepository
) : ViewModel() {
    private var searchJob: Job? = null
    private val _uiState = MutableStateFlow(StatusFlightUiState())
    val uiState: StateFlow<StatusFlightUiState> = _uiState.asStateFlow()

    fun searchFlight(flightIata: String, departureDate: String) {
        searchJob?.cancel()
        _uiState.value = StatusFlightUiState(RequestStatus.Loading)

        searchJob = viewModelScope.launch {
            val result = request {
                flightRepository.getFlightStatus(flightIata, departureDate)
            }
            _uiState.value = StatusFlightUiState(result)
        }
    }

    fun retry(flightIata: String, departureDate: String) {
        searchFlight(flightIata, departureDate)
    }
}