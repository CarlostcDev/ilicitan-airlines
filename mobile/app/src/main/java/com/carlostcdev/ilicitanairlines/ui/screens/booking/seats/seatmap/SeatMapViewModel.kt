package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.seatmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.repository.SeatRepository
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.request
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeatMapViewModel @Inject constructor(
    private val seatRepository: SeatRepository
) : ViewModel() {
    private var seatMapJob: Job? = null
    private val _uiState = MutableStateFlow(SeatMapUiState())
    val uiState = _uiState.asStateFlow()

    fun getSeatMap(flight: Flight, selectedSeatId: Long? = null, excludedSeatIds: Set<Long> = emptySet()) {
        seatMapJob?.cancel()
        _uiState.value = SeatMapUiState(seatMapStatus = RequestStatus.Loading, excludedSeatIds = excludedSeatIds)
        seatMapJob = viewModelScope.launch {
            val result = request {
                seatRepository.getSeatMap(flight.id, flight.fare.cabinClassCode, flight.commercialFareId)
            }
            _uiState.update {
                it.copy(
                    seatMapStatus = result,
                    selectedSeat = result.dataOrNull()?.seats?.firstOrNull { seat -> seat.id == selectedSeatId && seat.available && seat.id !in excludedSeatIds }
                )
            }
        }
    }

    fun onSelectSeat(seat: SeatResponse) {
        _uiState.update { state ->
            val availableSeat = state.availableSeats.firstOrNull { it.id == seat.id } ?: return@update state
            state.copy(selectedSeat = availableSeat)
        }
    }
}