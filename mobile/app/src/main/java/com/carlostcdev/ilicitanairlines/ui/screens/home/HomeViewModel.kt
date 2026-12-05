package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.carlostcdev.ilicitanairlines.IlicitanAirlinesApplication
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.repository.airport.AirportRepository
import com.carlostcdev.ilicitanairlines.model.Airport
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.coroutines.cancellation.CancellationException

class HomeViewModel(
    private val airportRepository: AirportRepository
) : ViewModel() {
    private var arrivalAirportsJob: Job? = null
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadDepartureAirports()
    }

    fun onOriginChange(value: String) {
        if (_uiState.value.origin == value) return
        arrivalAirportsJob?.cancel()
        _uiState.update {
            it.copy(
                origin = value,
                originError = null,
                selectedOrigin = null,
                destination = "",
                destinationError = null,
                selectedDestination = null,
                arrivalAirportsStatus = AirportRequestStatus.Idle
            )
        }
    }

    fun onDestinationChange(value: String) {
        if (_uiState.value.destination == value) return
        _uiState.update {
            it.copy(
                destination = value,
                destinationError = null,
                selectedDestination = null
            )
        }
    }

    fun onOriginSelected(airport: Airport) {
        if (_uiState.value.selectedOrigin?.id == airport.id) return
        arrivalAirportsJob?.cancel()
        _uiState.update {
            it.copy(
                origin = airport.iataCode,
                originError = null,
                selectedOrigin = airport,
                destination = "",
                destinationError = null,
                selectedDestination = null,
                arrivalAirportsStatus = AirportRequestStatus.Loading
            )
        }
        loadArrivalAirports(airport.id)
    }

    fun onDestinationSelected(airport: Airport) {
        _uiState.update {
            it.copy(
                destination = airport.iataCode,
                destinationError = null,
                selectedDestination = airport
            )
        }
    }

    fun onDatesSelected(start: LocalDate?, end: LocalDate?) {
        _uiState.update {
            it.copy(
                departureDate = start,
                arrivalDate = end,
                departureError = null,
                arrivalError = null
            )
        }
    }

    fun loadDepartureAirports() {
        if (_uiState.value.departureAirportsStatus is AirportRequestStatus.Loading) return
        viewModelScope.launch {
            _uiState.update { it.copy(departureAirportsStatus = AirportRequestStatus.Loading) }
            try {
                val airports = airportRepository.getDepartureAirports()
                _uiState.update { it.copy(departureAirportsStatus = AirportRequestStatus.Success(airports)) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(departureAirportsStatus = AirportRequestStatus.Error) }
            }
        }
    }

    private fun loadArrivalAirports(originId: Long) {
        arrivalAirportsJob = viewModelScope.launch {
            try {
                val airports = airportRepository.getArrivalAirports(originId)
                _uiState.update {
                    if (it.selectedOrigin?.id == originId) it.copy(arrivalAirportsStatus = AirportRequestStatus.Success(airports))
                    else it
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    if (it.selectedOrigin?.id == originId) it.copy(arrivalAirportsStatus = AirportRequestStatus.Error)
                    else it
                }
            }
        }
    }

    fun validate(): Boolean {
        val current = _uiState.value
        val originError = when {
            current.origin.isBlank() -> R.string.input_error_empty
            current.origin.trim().length != 3 -> R.string.input_error_length
            current.selectedOrigin == null -> R.string.input_error_empty
            else -> null
        }
        val destinationError = when {
            current.destination.isBlank() -> R.string.input_error_empty
            current.destination.trim().equals(current.origin.trim(), ignoreCase = true) -> R.string.input_error_same
            current.destination.trim().length != 3 -> R.string.input_error_length
            current.selectedDestination == null -> R.string.input_error_empty
            else -> null
        }
        val departureError = when {
            current.departureDate == null -> R.string.input_error_empty
            else -> null
        }
        val arrivalError = when {
            current.arrivalDate == null -> R.string.input_error_empty
            current.departureDate != null && current.arrivalDate.isBefore(current.departureDate) -> R.string.input_error_future_date
            else -> null
        }

        _uiState.update {
            it.copy(
                originError = originError,
                destinationError = destinationError,
                departureError = departureError,
                arrivalError = arrivalError
            )
        }

        return originError == null && destinationError == null && departureError == null && arrivalError == null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as IlicitanAirlinesApplication
                HomeViewModel(application.container.airportRepository)
            }
        }
    }
}