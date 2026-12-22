package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository.UserAccountRepository
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class PassengersViewModel @Inject constructor(
    private val userAccountRepository: UserAccountRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PassengersUiState())
    val uiState = _uiState.asStateFlow()

    private var loadPassengersJob: Job? = null

    fun loadPassengers(isLogged: Boolean) {
        loadPassengersJob?.cancel()

        if (!isLogged) {
            _uiState.update { it.copy(savedPassengersStatus = RequestStatus.Idle) }
            return
        }

        _uiState.update { it.copy(savedPassengersStatus = RequestStatus.Loading) }

        loadPassengersJob = viewModelScope.launch {
            val result: RequestStatus<List<UserPassengerResponse>> = try {
                RequestStatus.Success(userAccountRepository.getPassengers())
            } catch (_: IOException) {
                RequestStatus.Error
            } catch (_: HttpException) {
                RequestStatus.Error
            } catch (_: SerializationException) {
                RequestStatus.Error
            }

            ensureActive()
            _uiState.update { it.copy(savedPassengersStatus = result) }
        }
    }
}