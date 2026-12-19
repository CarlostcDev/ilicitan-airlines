package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.seatmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.repository.SeatRepository
import com.carlostcdev.ilicitanairlines.ui.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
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
            try {
                val response = seatRepository.getSeatMap(flightId, cabinClass.name)
                coroutineContext.ensureActive()
                _uiState.update {
                    it.copy(
                        seatMapStatus = RequestStatus.Success(response),
                        selectedSeat = response.seats.firstOrNull { seat -> seat.id == selectedSeatId }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                coroutineContext.ensureActive()
                _uiState.update { it.copy(seatMapStatus = RequestStatus.Error) }
            }
        }
    }

    fun onSelectSeat(seat: SeatResponse) {
        _uiState.update { it.copy(selectedSeat = seat) }
    }
}