package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.carlostcdev.ilicitanairlines.IlicitanAirlinesApplication
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.repository.AirportRepository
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
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun onOriginChange(value: String) {
        _uiState.update {
            it.copy(origin = value, originError = null)
        }
    }

    fun onDestinationChange(value: String) {
        _uiState.update {
            it.copy(destination = value, destinationError = null)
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

    fun validate(): Boolean {
        val current = _uiState.value
        val originError = when {
            current.origin.isBlank() -> R.string.input_error_empty
            current.origin.trim().length != 3 -> R.string.input_error_length
            else -> null
        }
        val destinationError = when {
            current.destination.isBlank() -> R.string.input_error_empty
            current.destination.trim().equals(current.origin.trim(), ignoreCase = true) -> R.string.input_error_same
            current.destination.trim().length != 3 -> R.string.input_error_length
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

    init {
        loadDepartureAirports()
    }

    fun loadDepartureAirports() {
        if (_uiState.value.departureAirportsStatus is AirportRequestStatus.Loading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(departureAirportsStatus = AirportRequestStatus.Loading)
            }

            try {
                val airports = airportRepository.getDepartureAirports()

                _uiState.update {
                    it.copy(departureAirportsStatus = AirportRequestStatus.Success(airports))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(departureAirportsStatus = AirportRequestStatus.Error)
                }
            }
        }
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