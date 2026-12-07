package com.carlostcdev.ilicitanairlines.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.repository.airport.AirportRepository
import com.carlostcdev.ilicitanairlines.model.Airport
import com.carlostcdev.ilicitanairlines.model.MapDestination
import com.carlostcdev.ilicitanairlines.ui.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val airportRepository: AirportRepository
) : ViewModel() {
    private var arrivalAirportsJob: Job? = null
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        loadDepartureAirports()
    }

    fun onChangeTab(index: Int) {
        _uiState.update {
            if (it.selectedTab == index) it
            else it.copy(
                selectedTab = index,
                selectedTravelType = when (index) {
                    TravelType.ROUND_TRIP.index -> TravelType.ROUND_TRIP
                    TravelType.ONE_WAY.index -> TravelType.ONE_WAY
                    else -> it.selectedTravelType
                },
                departureDate = null,
                arrivalDate = null,
                departureError = null,
                arrivalError = null
            )
        }
    }

    fun onChangeTravelType(travelType: TravelType) {
        _uiState.update {
            if (it.selectedTravelType == travelType) it
            else it.copy(
                selectedTab = if (it.selectedTab == it.selectedTravelType.index) travelType.index else it.selectedTab,
                selectedTravelType = travelType,
                departureDate = null,
                arrivalDate = null,
                departureError = null,
                arrivalError = null
            )
        }
    }

    fun onOriginChange(value: String) {
        if (_uiState.value.origin == value) return
        arrivalAirportsJob?.cancel()
        _uiState.update {
            it.copy(
                originError = null,
                selectedOrigin = null,
                destinationError = null,
                selectedDestination = null,
                arrivalAirportsStatus = RequestStatus.Idle,
                globalDestinations = emptyList(),
                selectedGlobalDestination = null
            )
        }
    }

    fun onDestinationChange(value: String) {
        if (_uiState.value.destination == value) return
        _uiState.update {
            it.copy(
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
                originError = null,
                selectedOrigin = airport,
                destinationError = null,
                selectedDestination = null,
                arrivalAirportsStatus = RequestStatus.Loading,
                globalDestinations = emptyList(),
                selectedGlobalDestination = null
            )
        }
        loadArrivalAirports(airport.id)
    }

    fun onDestinationSelected(airport: Airport) {
        _uiState.update {
            it.copy(
                destinationError = null,
                selectedDestination = airport
            )
        }
    }

    fun onGlobalDestinationSelected(airport: Airport) {
        _uiState.update {
            if (it.globalDestinations.any { destination -> destination.airport.id == airport.id }) {
                it.copy(selectedGlobalDestination = airport)
            } else it
        }
    }

    fun onDatesSelected(start: LocalDate?, end: LocalDate?) {
        _uiState.update {
            it.copy(
                departureDate = start,
                arrivalDate = if (it.isRoundTrip) end else null,
                departureError = null,
                arrivalError = null
            )
        }
    }

    fun onDateSelected(date: LocalDate?) {
        onDatesSelected(date, null)
    }

    fun loadDepartureAirports() {
        if (_uiState.value.departureAirportsStatus is RequestStatus.Loading) return
        _uiState.update { it.copy(departureAirportsStatus = RequestStatus.Loading) }

        viewModelScope.launch {
            try {
                val airports = airportRepository.getDepartureAirports()
                _uiState.update { it.copy(departureAirportsStatus = RequestStatus.Success(airports)) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(departureAirportsStatus = RequestStatus.Error) }
            }
        }
    }

    private fun loadArrivalAirports(originId: Long) {
        arrivalAirportsJob = viewModelScope.launch {
            try {
                val airports = airportRepository.getArrivalAirports(originId)
                val destinations = airports.map { MapDestination(airport = it, cheapestPrice = "") }

                _uiState.update {
                    if (it.selectedOrigin?.id == originId) {
                        it.copy(
                            arrivalAirportsStatus = RequestStatus.Success(airports),
                            globalDestinations = destinations
                        )
                    } else it
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    if (it.selectedOrigin?.id == originId) {
                        it.copy(
                            arrivalAirportsStatus = RequestStatus.Error,
                            globalDestinations = emptyList(),
                            selectedGlobalDestination = null
                        )
                    } else it
                }
            }
        }
    }

    fun validate(): Boolean {
        val current = _uiState.value
        val originError = when {
            current.selectedOrigin == null -> R.string.input_error_empty
            else -> null
        }
        val destinationError = when {
            current.selectedDestination == null -> R.string.input_error_empty
            current.selectedDestination.id == current.selectedOrigin?.id -> R.string.input_error_same
            else -> null
        }
        val departureError = when {
            current.departureDate == null -> R.string.input_error_empty
            else -> null
        }
        val arrivalError = when {
            !current.isRoundTrip -> null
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
}