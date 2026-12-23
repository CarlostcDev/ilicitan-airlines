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
        _uiState.value = SeatsUiState(
            selectedSeatOutbound = booking.outboundSeat,
            selectedRandomOutbound = booking.outboundRandomSeat,
            selectedSeatInbound = booking.inboundSeat,
            selectedRandomInbound = booking.inboundRandomSeat
        )
    }

    fun onSelectSeat(seat: Seat, flightType: FlightType) {
        _uiState.update {
            when (flightType) {
                FlightType.OUTBOUND -> it.copy(selectedSeatOutbound = seat, selectedRandomOutbound = false)
                FlightType.INBOUND -> it.copy(selectedSeatInbound = seat, selectedRandomInbound = false)
            }
        }
    }

    fun onDeleteSeat(flightType: FlightType) {
        _uiState.update {
            when (flightType) {
                FlightType.OUTBOUND -> it.copy(selectedSeatOutbound = null, selectedRandomOutbound = false)
                FlightType.INBOUND -> it.copy(selectedSeatInbound = null, selectedRandomInbound = false)
            }
        }
    }

    fun onRandomSeat(flightType: FlightType) {
        _uiState.update {
            when (flightType) {
                FlightType.OUTBOUND -> it.copy(selectedSeatOutbound = null, selectedRandomOutbound = true)
                FlightType.INBOUND -> it.copy(selectedSeatInbound = null, selectedRandomInbound = true)
            }
        }
    }
}