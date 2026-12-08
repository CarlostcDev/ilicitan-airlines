package com.carlostcdev.ilicitanairlines.ui.screens.flights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.repository.FlightRepository
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class FlightsViewModel @Inject constructor(
    private val flightRepository: FlightRepository
) : ViewModel() {
    private var searchJob: Job? = null
    private var currentSearch: Flights? = null
    private val _uiState = MutableStateFlow(FlightsUiState())
    val uiState: StateFlow<FlightsUiState> = _uiState.asStateFlow()

    fun searchFlights(search: Flights) {
        currentSearch = search.copy(isReturn = false)
        searchJob?.cancel()
        _uiState.update { FlightsUiState(isLoading = true) }
        searchJob = viewModelScope.launch {
            try {
                val request = FlightSearchRequest(
                    originIata = search.originAirportResponse.iataCode,
                    destinationIata = search.destinationAirportResponse.iataCode,
                    departureDate = search.startDate,
                    returnDate = search.endDate,
                    passengers = search.passengers,
                    cabinClass = search.cabinClass
                )
                val response = flightRepository.searchFlights(request)

                _uiState.update {
                    it.copy(
                        outboundFlights = mapFlights(response.outboundFlights, search.originAirportResponse.cityName, search.destinationAirportResponse.cityName),
                        returnFlights = mapFlights(response.returnFlights, search.destinationAirportResponse.cityName, search.originAirportResponse.cityName),
                        isLoading = false,
                        isError = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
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

    fun setOutboundFlight(flight: Flight) {
        _uiState.update {
            it.copy(selectedOutbound = flight, selectedReturn = null)
        }
    }

    fun setReturnFlight(flight: Flight) {
        _uiState.update {
            it.copy(selectedReturn = flight)
        }
    }

    fun ensureSearch(search: Flights) {
        val request = search.copy(isReturn = false)
        if (currentSearch != request) searchFlights(request)
    }
}