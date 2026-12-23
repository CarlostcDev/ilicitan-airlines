package com.carlostcdev.ilicitanairlines.ui.screens.booking

import androidx.lifecycle.ViewModel
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.model.BookingPassenger
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.Seat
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
                outboundBaggages = emptySet(),
                inboundBaggages = emptySet(),
                outboundSeat = null,
                inboundSeat = null,
                outboundRandomSeat = false,
                inboundRandomSeat = false,
                confirmedPassengers = emptyList()
            )
        }
    }

    fun setBaggages(outbound: Set<Baggage>, inbound: Set<Baggage>) {
        _uiState.update {
            it.copy(
                outboundBaggages = outbound,
                inboundBaggages = if (it.isRoundTrip) inbound else emptySet(),
                baggagesConfirmed = true
            )
        }
    }
    fun setSeats(
        outbound: Seat?,
        inbound: Seat?,
        randomOutbound: Boolean,
        randomInbound: Boolean
    ) {
        _uiState.update {
            it.copy(
                outboundSeat = if (randomOutbound) null else outbound,
                inboundSeat = if (it.isRoundTrip && !randomInbound) inbound else null,
                outboundRandomSeat = randomOutbound,
                inboundRandomSeat = it.isRoundTrip && randomInbound
            )
        }
    }

    fun setPassengers(passengers: List<BookingPassenger>) {
        _uiState.update { state ->
            require(passengers.size == state.totalPassengers)
            state.copy(
                confirmedPassengers = passengers.toList()
            )
        }
    }

    fun reset() {
        _uiState.value = BookingUiState()
    }
}