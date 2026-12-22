package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.text.input.TextFieldState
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

    fun initializePassengers(count: Int) {
        _uiState.update { state ->
            if (state.forms.size == count) state
            else state.copy(forms = List(count) { PassengerFormState() })
        }
    }

    fun selectSavedPassenger(index: Int, passenger: UserPassengerResponse) {
        _uiState.update { state ->
            state.copy(
                forms = state.forms.mapIndexed { position, form ->
                    if (position == index) {
                        PassengerFormState(
                            savedPassengerId = passenger.id,
                            firstName = TextFieldState(passenger.firstName),
                            lastName = TextFieldState(passenger.lastName),
                            birthDate = TextFieldState(passenger.birthDate.orEmpty()),
                            gender = passenger.gender,
                            nationalityCountry = TextFieldState(passenger.nationalityCountry.orEmpty())
                        )
                    } else form
                }
            )
        }
    }

    fun onChangeGender(index: Int, gender: String) {
        _uiState.update { state ->
            state.copy(
                forms = state.forms.mapIndexed { position, form ->
                    if (position == index) form.copy(gender = gender)
                    else form
                }
            )
        }
    }

    fun clearPassenger(index: Int) {
        _uiState.update { state ->
            state.copy(
                forms = state.forms.mapIndexed { position, form ->
                    if (position == index) PassengerFormState()
                    else form
                }
            )
        }
    }
}