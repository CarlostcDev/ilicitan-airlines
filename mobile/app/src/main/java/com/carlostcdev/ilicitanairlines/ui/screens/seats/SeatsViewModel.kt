package com.carlostcdev.ilicitanairlines.ui.screens.seats

import androidx.lifecycle.ViewModel
import com.carlostcdev.ilicitanairlines.model.Seat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class SeatsViewModel(

): ViewModel() {
    private val _uiState = MutableStateFlow(SeatsUiState())
    val uiState: StateFlow<SeatsUiState> = _uiState.asStateFlow()

    fun onDeleteSeat(seat: Seat) {
        _uiState.update {
            when (seat) {
                it.selectedSeatOutbound -> it.copy(selectedSeatOutbound = null)
                it.selectedSeatInbound -> it.copy(selectedSeatInbound = null)
                else -> it
            }
        }
    }
}