package com.carlostcdev.ilicitanairlines.ui.screens.booking.flights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.repository.FlightRepository
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.util.mappers.toFlights
import com.carlostcdev.ilicitanairlines.util.rules.BookingRules
import com.carlostcdev.ilicitanairlines.util.state.RequestErrorType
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
class FlightsViewModel @Inject constructor(
    private val flightRepository: FlightRepository
) : ViewModel() {
    private var searchJob: Job? = null
    private var currentSearch: FlightSearchRequest? = null
    private val _uiState = MutableStateFlow(FlightsUiState())
    val uiState: StateFlow<FlightsUiState> = _uiState.asStateFlow()

    private fun createRequest(booking: BookingUiState): FlightSearchRequest? {
        val origin = booking.originAirport ?: return null
        val destination = booking.destinationAirport ?: return null
        val departureDate = booking.outboundDate ?: return null
        if (!BookingRules.isValidPassengerCount(booking.adultPassengers, booking.minorPassengers) || origin.id == destination.id) return null
        val returnDate = if (booking.isRoundTrip) booking.inboundDate ?: return null else null

        return FlightSearchRequest(
            originIata = origin.iataCode,
            destinationIata = destination.iataCode,
            departureDate = departureDate,
            returnDate = returnDate,
            passengers = booking.totalPassengers,
            cabinClass = booking.travelClass.name
        )
    }

    fun searchFlights(booking: BookingUiState) {
        searchJob?.cancel()
        val searchRequest = createRequest(booking)
        val origin = booking.originAirport
        val destination = booking.destinationAirport
        if (searchRequest == null || origin == null || destination == null) {
            currentSearch = null
            _uiState.value = FlightsUiState(RequestStatus.Error(RequestErrorType.INVALID_REQUEST))
            return
        }

        currentSearch = searchRequest
        _uiState.value = FlightsUiState(RequestStatus.Loading)
        searchJob = viewModelScope.launch {
            val result = request {
                val response = flightRepository.searchFlights(searchRequest)
                FlightSearchResult(
                    outboundFlights = response.outboundFlights.flatMap { it.toFlights(origin.cityName, destination.cityName) },
                    returnFlights = response.returnFlights.flatMap { it.toFlights(destination.cityName, origin.cityName) }
                )
            }
            _uiState.value = FlightsUiState(result)
        }
    }

    fun ensureSearch(booking: BookingUiState) {
        val request = createRequest(booking)
        if (request == null || currentSearch != request) searchFlights(booking)
    }

    fun reset() {
        searchJob?.cancel()
        currentSearch = null
        _uiState.value = FlightsUiState()
    }
}