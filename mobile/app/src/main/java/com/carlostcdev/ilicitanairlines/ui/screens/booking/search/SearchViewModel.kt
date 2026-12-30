package com.carlostcdev.ilicitanairlines.ui.screens.booking.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.local.configuration.ConfigurationStorage
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.data.remote.airport.repository.AirportRepository
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.GlobalFlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.repository.FlightRepository
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.PassengerType
import com.carlostcdev.ilicitanairlines.model.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.enums.SearchTab
import com.carlostcdev.ilicitanairlines.util.rules.BookingRules
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.request
import com.carlostcdev.ilicitanairlines.util.validation.SearchValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val airportRepository: AirportRepository,
    private val flightRepository: FlightRepository,
    private val configurationStorage: ConfigurationStorage
) : ViewModel() {
    private var arrivalAirportsJob: Job? = null
    private var globalSearchJob: Job? = null
    private var preferredAirportIata: String? = null
    private var cabinClassChanged = false

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val configuration = configurationStorage.configuration.first()

            preferredAirportIata = configuration.airportIata

            if (!cabinClassChanged) {
                _uiState.update {
                    it.copy(selectedCabinClass = configuration.cabinClass)
                }
            }

            loadDepartureAirports()
        }
    }

    fun onChangeTab(tab: SearchTab) {
        if (_uiState.value.selectedTab == tab) return

        _uiState.update {
            val travelType = tab.travelType ?: it.selectedTravelType
            val typeChanged = travelType != it.selectedTravelType

            it.copy(
                selectedTab = tab,
                selectedTravelType = travelType,
                selectedDestination = if (tab == SearchTab.GLOBAL) null else it.selectedDestination,
                departureDate = if (typeChanged) null else it.departureDate,
                arrivalDate = if (typeChanged) null else it.arrivalDate,
                originError = null,
                destinationError = null,
                departureError = null,
                arrivalError = null
            )
        }
        clearGlobalDestinations()
    }

    fun onChangeTravelType(travelType: TravelType) {
        if (_uiState.value.selectedTravelType == travelType) return
        _uiState.update {
            it.copy(
                selectedTab = if (it.isGlobalView) SearchTab.GLOBAL else SearchTab.fromTravelType(travelType),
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
        cabinClassChanged = true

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

    fun onRemovePassenger(passengerType: PassengerType) {
        _uiState.update { state ->
            when (passengerType) {
                PassengerType.ADULT -> state.copy(passengers = (state.passengers - 1).coerceAtLeast(BookingRules.MIN_ADULT_PASSENGERS))
                PassengerType.MINOR -> state.copy(minorPassengers = (state.minorPassengers - 1).coerceAtLeast(BookingRules.MIN_MINOR_PASSENGERS))
            }
        }
        clearGlobalDestinations()
    }

    fun onAddPassenger(passengerType: PassengerType) {
        _uiState.update { state ->
            if (state.totalPassengers >= BookingRules.MAX_PASSENGERS) state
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
            val result = request {
                airportRepository.getDepartureAirports()
            }

            _uiState.update { it.copy(departureAirportsStatus = result) }

            if (result is RequestStatus.Success) {
                val airportIata = preferredAirportIata
                preferredAirportIata = null

                if (airportIata != null && _uiState.value.selectedOrigin == null) {
                    result.data.firstOrNull { it.iataCode == airportIata }?.let {
                        onOriginSelected(it)
                    }
                }
            }
        }
    }

    private fun loadArrivalAirports(originId: Long) {
        arrivalAirportsJob = viewModelScope.launch {
            val result = request {
                airportRepository.getArrivalAirports(originId)
            }
            _uiState.update {
                if (it.selectedOrigin?.id == originId) it.copy(arrivalAirportsStatus = result)
                else it
            }
        }
    }

    fun loadGlobalDestinations(): Boolean {
        if (_uiState.value.globalDestinationsStatus == RequestStatus.Loading) return false
        if (!_uiState.value.isGlobalView || !validate(requireDestination = false)) return false

        clearGlobalDestinations()

        val current = _uiState.value
        val origin = current.selectedOrigin ?: return false
        val departureDate = current.departureDate ?: return false
        val returnDate = if (current.isRoundTrip) current.arrivalDate ?: return false else null
        val searchRequest = GlobalFlightSearchRequest(
            originIata = origin.iataCode,
            departureDate = departureDate,
            returnDate = returnDate,
            passengers = current.totalPassengers,
            cabinClass = current.selectedCabinClass.name
        )
        _uiState.update { it.copy(globalDestinationsStatus = RequestStatus.Loading) }

        globalSearchJob = viewModelScope.launch {
            val result = request {
                flightRepository.searchGlobalFlights(searchRequest)
            }
            _uiState.update { it.copy(globalDestinationsStatus = result) }
        }

        return true
    }

    fun validate(requireDestination: Boolean = true): Boolean {
        val current = _uiState.value
        val originError = SearchValidator.validateOrigin(current.selectedOrigin?.id)
        val destinationError = SearchValidator.validateDestination(current.selectedOrigin?.id, current.selectedDestination?.id, requireDestination)
        val departureError = SearchValidator.validateDepartureDate(current.departureDate)
        val arrivalError = SearchValidator.validateArrivalDate(current.departureDate, current.arrivalDate, current.isRoundTrip)

        _uiState.update {
            it.copy(
                originError = originError,
                destinationError = destinationError,
                departureError = departureError,
                arrivalError = arrivalError
            )
        }

        return originError == null && destinationError == null && departureError == null && arrivalError == null &&
                BookingRules.isValidPassengerCount(current.passengers, current.minorPassengers)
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