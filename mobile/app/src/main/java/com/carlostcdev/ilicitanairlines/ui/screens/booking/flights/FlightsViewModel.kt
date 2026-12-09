package com.carlostcdev.ilicitanairlines.ui.screens.booking.flights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.repository.FlightRepository
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class FlightsViewModel @Inject constructor(
    private val flightRepository: FlightRepository
): ViewModel() {
    private var searchJob: Job? = null
    private var currentSearch: FlightSearchRequest? = null
    private val _uiState = MutableStateFlow(FlightsUiState())
    val uiState: StateFlow<FlightsUiState> = _uiState.asStateFlow()

    private fun createRequest(booking: BookingUiState): FlightSearchRequest? {
        val origin = booking.originAirport ?: return null
        val destination = booking.destinationAirport ?: return null
        val departureDate = booking.outboundDate ?: return null
        val returnDate = if (booking.isRoundTrip) booking.inboundDate ?: return null else null

        return FlightSearchRequest(
            originIata = origin.iataCode,
            destinationIata = destination.iataCode,
            departureDate = departureDate,
            returnDate = returnDate,
            passengers = booking.passengers,
            cabinClass = booking.travelClass.name
        )
    }

    fun searchFlights(booking: BookingUiState) {
        searchJob?.cancel()
        val request = createRequest(booking)
        val origin = booking.originAirport
        val destination = booking.destinationAirport

        if (request == null || origin == null || destination == null) {
            currentSearch = null
            _uiState.value = FlightsUiState(isLoading = false, isError = true)
            return
        }

        currentSearch = request
        _uiState.value = FlightsUiState(isLoading = true)
        searchJob = viewModelScope.launch {
            try {
                val response = flightRepository.searchFlights(request)
                coroutineContext.ensureActive()

                _uiState.update {
                    it.copy(
                        outboundFlights = mapFlights(response.outboundFlights, origin.cityName, destination.cityName),
                        returnFlights = mapFlights(response.returnFlights, destination.cityName, origin.cityName),
                        isLoading = false,
                        isError = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                coroutineContext.ensureActive()
                _uiState.update { it.copy(isLoading = false, isError = true) }
            }
        }
    }

    private fun mapFlights(options: List<FlightOptionResponse>, originCity: String, destinationCity: String): List<Flight> {
        return options.flatMap { option ->
            option.fares.map { fare ->
                Flight(
                    option = option,
                    fare = fare,
                    originCity = originCity,
                    destinationCity = destinationCity
                )
            }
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