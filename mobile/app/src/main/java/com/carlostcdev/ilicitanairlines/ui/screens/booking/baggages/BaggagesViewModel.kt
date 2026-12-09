package com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.baggage.repository.BaggageRepository
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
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

            try {
                val baggageOptions = baggageRepository.getAllActiveBaggageOptions()
                val baggages = baggageOptions.map {
                    Baggage(
                        id = it.id,
                        name = it.name,
                        type = it.type,
                        weight = it.weight,
                        height = it.height,
                        width = it.width,
                        length = it.length,
                        price = it.price,
                        included = it.price == 0.0
                    )
                }

                _uiState.update { it.copy(baggageOptionsStatus = RequestStatus.Success(baggages)) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(baggageOptionsStatus = RequestStatus.Error) }
            }
        }
    }

    fun onBaggageToggle(id: Long, checked: Boolean, isReturn: Boolean) {
        _uiState.update { state ->
            val baggage = state.baggages.find { it.id == id } ?: return@update state
            if (baggage.included) return@update state

            val selectedIds = if (isReturn) state.selectedReturnBaggageIds else state.selectedOutboundBaggageIds
            val updatedIds = if (checked) selectedIds + id else selectedIds - id

            if (isReturn) state.copy(selectedReturnBaggageIds = updatedIds)
            else state.copy(selectedOutboundBaggageIds = updatedIds)
        }
    }

    fun onResetSelectedBaggages() {
        _uiState.update {
            it.copy(
                selectedOutboundBaggageIds = emptySet(),
                selectedReturnBaggageIds = emptySet()
            )
        }
    }
}