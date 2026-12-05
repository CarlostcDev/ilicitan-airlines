package com.carlostcdev.ilicitanairlines.ui.screens.baggages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.repository.baggage.BaggageRepository
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class BaggagesViewModel @Inject constructor(
    private val baggageRepository: BaggageRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BaggagesUiState())
    val uiState = _uiState.asStateFlow()

    init {
        getBaggageOptions()
    }

    fun getBaggageOptions() {
        viewModelScope.launch {
            _uiState.update { it.copy(baggageOptionsStatus = RequestStatus.Loading) }

            try {
                val baggageOptions = baggageRepository.getAllActiveBaggageOptions()
                _uiState.update { it.copy(baggageOptionsStatus = RequestStatus.Success(baggageOptions)) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(baggageOptionsStatus = RequestStatus.Error) }
            }
        }
    }
}