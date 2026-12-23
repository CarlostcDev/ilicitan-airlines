package com.carlostcdev.ilicitanairlines.ui.screens.booking

import androidx.lifecycle.ViewModel
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.model.BaggageAssignments
import com.carlostcdev.ilicitanairlines.model.BookingPassenger
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.SeatAssignments
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.TravelType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

class BookingViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun setSearch(
        origin: AirportResponse,
        destination: AirportResponse,
        outboundDate: LocalDate,
        inboundDate: LocalDate?,
        travelType: TravelType,
        travelClass: CabinClassType,
        adultPassengers: Int,
        minorPassengers: Int
    ) {
        _uiState.value = BookingUiState(
            originAirport = origin,
            destinationAirport = destination,
            outboundDate = outboundDate,
            inboundDate = if (travelType == TravelType.ROUND_TRIP) inboundDate else null,
            travelType = travelType,
            travelClass = travelClass,
            adultPassengers = adultPassengers,
            minorPassengers = minorPassengers
        )
    }

    fun setFlights(outbound: Flight, inbound: Flight?) {
        _uiState.update {
            it.copy(
                outboundFlight = outbound,
                inboundFlight = if (it.isRoundTrip) inbound else null,
                baggages = BaggageAssignments(),
                seats = SeatAssignments(),
                confirmedPassengers = emptyList()
            )
        }
    }

    fun setBaggages(baggages: BaggageAssignments) {
        _uiState.update { state ->
            require(baggages.isComplete(state.totalPassengers, state.isRoundTrip))
            state.copy(baggages = baggages)
        }
    }

    fun setSeats(seats: SeatAssignments) {
        _uiState.update { state ->
            require(seats.isComplete(state.totalPassengers, state.isRoundTrip))
            state.copy(seats = seats)
        }
    }

    fun setPassengers(passengers: List<BookingPassenger>) {
        _uiState.update { state ->
            require(passengers.size == state.totalPassengers)
            require(passengers.map { it.passengerNumber } == (1..state.totalPassengers).toList())
            val travelStartDate = requireNotNull(state.outboundDate)
            require(passengers.zip(state.passengerTypes).all { [passenger, type] ->
                !passenger.birthDate.isAfter(LocalDate.now()) && type.matchesAge(passenger.birthDate, travelStartDate)
            })
            state.copy(confirmedPassengers = passengers.toList())
        }
    }

    fun reset() {
        _uiState.value = BookingUiState()
    }
}