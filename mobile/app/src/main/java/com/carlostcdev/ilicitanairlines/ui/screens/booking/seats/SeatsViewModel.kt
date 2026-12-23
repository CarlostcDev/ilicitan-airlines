package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import androidx.lifecycle.ViewModel
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SeatsViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(SeatsUiState())
    val uiState: StateFlow<SeatsUiState> = _uiState.asStateFlow()

    fun restoreSelection(booking: BookingUiState) {
        _uiState.value = SeatsUiState(seats = booking.seats)
    }

    fun onSelectSeat(seat: Seat, flightType: FlightType, passengerNumber: Int) {
        _uiState.update {
            it.copy(seats = it.seats.select(flightType, passengerNumber, seat))
        }
    }

    fun onDeleteSeat(flightType: FlightType, passengerNumber: Int) {
        _uiState.update {
            it.copy(seats = it.seats.remove(flightType, passengerNumber))
        }
    }

    fun onRandomSeat(flightType: FlightType, passengerNumber: Int) {
        _uiState.update {
            it.copy(seats = it.seats.select(flightType, passengerNumber, null))
        }
    }
}