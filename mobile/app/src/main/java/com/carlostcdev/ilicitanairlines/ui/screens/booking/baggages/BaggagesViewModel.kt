package com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.baggage.repository.BaggageRepository
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.util.mappers.toBaggage
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.request
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BaggagesViewModel @Inject constructor(
    private val baggageRepository: BaggageRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BaggagesUiState())
    val uiState = _uiState.asStateFlow()

    fun getBaggageOptions(booking: BookingUiState) {
        if (_uiState.value.baggageOptionsStatus == RequestStatus.Loading) return

        viewModelScope.launch {
            _uiState.value = BaggagesUiState(baggageOptionsStatus = RequestStatus.Loading)
            val result = request {
                baggageRepository.getAllActiveBaggageOptions().map { it.toBaggage() }.sortedBy { it.type.ordinal }
            }
            _uiState.value = BaggagesUiState(baggageOptionsStatus = result).restoreSelection(booking)
        }
    }

    fun onBaggageClick(baggage: Baggage, directSelection: Boolean) {
        _uiState.update { it.select(baggage, directSelection) }
    }

    fun onTogglePassengers(flightType: FlightType, passengers: Set<Int>) {
        _uiState.update { it.copy(draft = it.draft?.toggle(flightType, passengers)) }
    }

    fun onSaveSelection() {
        _uiState.update { state -> state.draft?.let { state.withSelection(it) } ?: state }
    }

    fun onDismissSelection() {
        _uiState.update { it.copy(draft = null) }
    }
}
