package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.lifecycle.ViewModel
import com.carlostcdev.ilicitanairlines.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun onOriginChange(value: String) {
        _uiState.update {
            it.copy(origin = value, originError = null)
        }
    }

    fun onDestinationChange(value: String) {
        _uiState.update {
            it.copy(destination = value, destinationError = null)
        }
    }

    fun validate(): Boolean {
        val oErr = when {
            _uiState.value.origin.isBlank() -> R.string.input_error_empty
            _uiState.value.origin.trim().length != 3 -> R.string.input_error_length
            else -> null
        }
        val dErr = when {
            _uiState.value.destination.isBlank() -> R.string.input_error_empty
            _uiState.value.destination.trim().equals(_uiState.value.origin.trim(), ignoreCase = true) -> R.string.input_error_same
            _uiState.value.destination.trim().length != 3 -> R.string.input_error_length
            else -> null
        }

        _uiState.update {
            it.copy(
                originError = oErr,
                destinationError = dErr
            )
        }

        return oErr == null && dErr == null
    }
}