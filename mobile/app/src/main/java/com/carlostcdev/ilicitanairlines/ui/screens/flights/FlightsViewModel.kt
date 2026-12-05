package com.carlostcdev.ilicitanairlines.ui.screens.flights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.carlostcdev.ilicitanairlines.IlicitanAirlinesApplication
import com.carlostcdev.ilicitanairlines.data.remote.dto.request.FlightSearchRequest
import com.carlostcdev.ilicitanairlines.data.remote.dto.response.FlightOptionResponse
import com.carlostcdev.ilicitanairlines.data.repository.flight.FlightRepository
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class FlightsViewModel(
    private val flightRepository: FlightRepository
) : ViewModel() {
    private var searchJob: Job? = null
    private val _uiState = MutableStateFlow(FlightsUiState())
    val uiState: StateFlow<FlightsUiState> = _uiState.asStateFlow()

    fun searchFlights(search: Flights) {
        searchJob?.cancel()
        _uiState.update { FlightsUiState(isLoading = true) }
        searchJob = viewModelScope.launch {
            try {
                val request = FlightSearchRequest(
                    originIata = search.originIataCode,
                    destinationIata = search.destinationIataCode,
                    departureDate = search.startDate,
                    returnDate = search.endDate,
                    passengers = search.passengers,
                    cabinClass = search.cabinClass
                )
                val response = flightRepository.searchFlights(request)

                _uiState.update {
                    it.copy(
                        outboundFlights = mapFlights(response.outboundFlights, search.originCity, search.destinationCity),
                        returnFlights = mapFlights(response.returnFlights, search.destinationCity, search.originCity),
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

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as IlicitanAirlinesApplication
                FlightsViewModel(application.container.flightRepository)
            }
        }
    }
}