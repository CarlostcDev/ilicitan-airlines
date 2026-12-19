package com.carlostcdev.ilicitanairlines.ui.screens.booking.search

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.data.remote.airport.repository.AirportRepository
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.GlobalFlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.repository.FlightRepository
import com.carlostcdev.ilicitanairlines.ui.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.ui.enums.PassengerType
import com.carlostcdev.ilicitanairlines.ui.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val airportRepository: AirportRepository,
    private val flightRepository: FlightRepository
): ViewModel() {
    private var arrivalAirportsJob: Job? = null
    private var globalSearchJob: Job? = null
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    init { loadDepartureAirports() }

    fun onChangeTab(index: Int) {
        if (_uiState.value.selectedTab == index) return
        _uiState.update {
            it.copy(
                selectedTab = index,
                selectedTravelType = when (index) {
                    TravelType.ROUND_TRIP.index -> TravelType.ROUND_TRIP
                    TravelType.ONE_WAY.index -> TravelType.ONE_WAY
                    else -> it.selectedTravelType
                },
                selectedDestination = if (index == 2) null else it.selectedDestination,
                arrivalDate = null,
                originError = null,
                destinationError = null,
                arrivalError = null
            )
        }
        clearGlobalDestinations()
    }

    fun onChangeTravelType(travelType: TravelType) {
        if (_uiState.value.selectedTravelType == travelType) return
        _uiState.update {
            it.copy(
                selectedTab = if (it.isGlobalView) it.selectedTab else travelType.index,
                selectedTravelType = travelType,
                departureDate = null,
                arrivalDate = null,
                departureError = null,
                arrivalError = null
            )
        }
        clearGlobalDestinations()
    }

    fun onChangeCabinClassType(cabinClassType: CabinClassType) {
        if (_uiState.value.selectedCabinClass == cabinClassType) return
        _uiState.update { it.copy(selectedCabinClass = cabinClassType) }
        clearGlobalDestinations()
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
                arrivalAirportsStatus = RequestStatus.Idle
            )
        }
        clearGlobalDestinations()
    }

    fun onDestinationChange(value: String) {
        if (_uiState.value.destination == value) return
        _uiState.update { it.copy(destinationError = null, selectedDestination = null) }
    }

    fun onOriginSelected(airportResponse: AirportResponse) {
        if (_uiState.value.selectedOrigin?.id == airportResponse.id) return
        arrivalAirportsJob?.cancel()
        _uiState.update {
            it.copy(
                originError = null,
                selectedOrigin = airportResponse,
                destinationError = null,
                selectedDestination = null,
                arrivalAirportsStatus = RequestStatus.Loading
            )
        }
        loadArrivalAirports(airportResponse.id)
        clearGlobalDestinations()
    }

    fun onDestinationSelected(airportResponse: AirportResponse) {
        _uiState.update {
            if (it.isGlobalView && it.globalDestinations.none { destination -> destination.airportResponse.id == airportResponse.id }) it
            else it.copy(destinationError = null, selectedDestination = airportResponse)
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
        clearGlobalDestinations()
    }

    fun onDateSelected(date: LocalDate?) {
        onDatesSelected(date, null)
    }

    fun onRemovePassenger(passengerType: PassengerType) {
        _uiState.update { state ->
            when (passengerType) {
                PassengerType.ADULT -> state.copy(passengers = (state.passengers - 1).coerceAtLeast(1))
                PassengerType.MINOR -> state.copy(minorPassengers = (state.minorPassengers - 1).coerceAtLeast(0))
            }
        }
        clearGlobalDestinations()
    }

    fun onAddPassenger(passengerType: PassengerType) {
        _uiState.update { state ->
            if (state.totalPassengers >= 8) state
            else when (passengerType) {
                PassengerType.ADULT -> state.copy(passengers = state.passengers + 1)
                PassengerType.MINOR -> state.copy(minorPassengers = state.minorPassengers + 1)
            }
        }
        clearGlobalDestinations()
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
                _uiState.update {
                    if (it.selectedOrigin?.id == originId) it.copy(arrivalAirportsStatus = RequestStatus.Success(airports))
                    else it
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    if (it.selectedOrigin?.id == originId) it.copy(arrivalAirportsStatus = RequestStatus.Error)
                    else it
                }
            }
        }
    }

    fun loadGlobalDestinations() {
        if (!_uiState.value.isGlobalView || !validate(requireDestination = false)) return

        clearGlobalDestinations()

        val current = _uiState.value
        val origin = current.selectedOrigin ?: return
        val departureDate = current.departureDate ?: return
        val returnDate = if (current.isRoundTrip) current.arrivalDate ?: return else null
        val request = GlobalFlightSearchRequest(
            originIata = origin.iataCode,
            departureDate = departureDate,
            returnDate = returnDate,
            passengers = current.totalPassengers,
            cabinClass = current.selectedCabinClass.name
        )
        _uiState.update { it.copy(globalDestinationsStatus = RequestStatus.Loading) }
        globalSearchJob = viewModelScope.launch {
            try {
                Log.d("GLOBAL_SEARCH", "Request: $request")
                val response = flightRepository.searchGlobalFlights(request)
                Log.d("GLOBAL_SEARCH", "Response: $response")
                coroutineContext.ensureActive()
                _uiState.update { it.copy(globalDestinationsStatus = RequestStatus.Success(response)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("GLOBAL_SEARCH", "Error", e)
                coroutineContext.ensureActive()
                _uiState.update { it.copy(globalDestinationsStatus = RequestStatus.Error) }
            }
        }
    }

    fun validate(requireDestination: Boolean = true): Boolean {
        val current = _uiState.value
        val originError = when {
            current.selectedOrigin == null -> R.string.input_error_empty
            else -> null
        }
        val destinationError = when {
            !requireDestination -> null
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

    private fun clearGlobalDestinations() {
        globalSearchJob?.cancel()
        _uiState.update {
            it.copy(
                globalDestinationsStatus = RequestStatus.Idle,
                selectedDestination = if (it.isGlobalView) null else it.selectedDestination
            )
        }
    }
}