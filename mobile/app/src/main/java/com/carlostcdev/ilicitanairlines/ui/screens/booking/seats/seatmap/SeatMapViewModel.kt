package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.seatmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.repository.SeatRepository
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.request
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SeatMapViewModel @Inject constructor(
    private val seatRepository: SeatRepository
): ViewModel() {
    private var seatMapJob: Job? = null
    private val _uiState = MutableStateFlow(SeatMapUiState())
    val uiState = _uiState.asStateFlow()

    fun getSeatMap(flightId: Long, cabinClass: CabinClassType, selectedSeatId: Long? = null) {
        seatMapJob?.cancel()
        _uiState.value = SeatMapUiState(seatMapStatus = RequestStatus.Loading)
        seatMapJob = viewModelScope.launch {
            val result = request {
                seatRepository.getSeatMap(flightId, cabinClass.name)
            }
            _uiState.update {
                it.copy(
                    seatMapStatus = result,
                    selectedSeat = result.dataOrNull()?.seats?.firstOrNull { seat -> seat.id == selectedSeatId }
                )
            }
        }
    }

    fun onSelectSeat(seat: SeatResponse) {
        _uiState.update { it.copy(selectedSeat = seat) }
    }
}