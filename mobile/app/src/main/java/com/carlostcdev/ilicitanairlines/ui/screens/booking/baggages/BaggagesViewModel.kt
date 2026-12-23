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
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class BaggagesViewModel @Inject constructor(
    private val baggageRepository: BaggageRepository
): ViewModel() {
    private var baggageJob: Job? = null
    private val _uiState = MutableStateFlow(BaggagesUiState())
    val uiState = _uiState.asStateFlow()

    init {
        getBaggageOptions()
    }

    fun getBaggageOptions() {
        baggageJob?.cancel()
        baggageJob = viewModelScope.launch {
            _uiState.update { it.copy(baggageOptionsStatus = RequestStatus.Loading) }
            val result = request {
                baggageRepository.getAllActiveBaggageOptions().map { it.toBaggage() }
            }
            _uiState.update { it.copy(baggageOptionsStatus = result) }
        }
    }

    fun restoreSelection(booking: BookingUiState) {
        fun getExtraIds(baggages: Map<Int, Set<Baggage>>): Map<Int, Set<Long>> {
            return baggages.mapValues { (_, selected) ->
                selected.filterNot { it.included || it.price == 0.0 }.map { it.id }.toSet()
            }
        }

        _uiState.update {
            it.copy(
                selectedOutboundBaggageIds = getExtraIds(booking.baggages.outbound),
                selectedReturnBaggageIds = getExtraIds(booking.baggages.inbound)
            )
        }
    }

    fun onBaggageToggle(id: Long, checked: Boolean, flightType: FlightType, passengerNumber: Int) {
        _uiState.update { state ->
            val baggage = state.baggages.find { it.id == id } ?: return@update state
            if (baggage.included || baggage.price == 0.0) return@update state

            val selectedIds = when (flightType) {
                FlightType.OUTBOUND -> state.selectedOutboundBaggageIds
                FlightType.INBOUND -> state.selectedReturnBaggageIds
            }
            val passengerIds = selectedIds[passengerNumber].orEmpty()
            val updatedIds = if (checked) passengerIds + id else passengerIds - id
            val updatedSelections = selectedIds + (passengerNumber to updatedIds)

            when (flightType) {
                FlightType.OUTBOUND -> state.copy(selectedOutboundBaggageIds = updatedSelections)
                FlightType.INBOUND -> state.copy(selectedReturnBaggageIds = updatedSelections)
            }
        }
    }

    fun onResetSelectedBaggages() {
        _uiState.update {
            it.copy(
                selectedOutboundBaggageIds = emptyMap(),
                selectedReturnBaggageIds = emptyMap()
            )
        }
    }
}