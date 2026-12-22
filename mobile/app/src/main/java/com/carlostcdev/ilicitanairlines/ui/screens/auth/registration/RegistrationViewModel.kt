package com.carlostcdev.ilicitanairlines.ui.screens.auth.registration

import androidx.lifecycle.ViewModel
import com.carlostcdev.ilicitanairlines.ui.validation.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RegistrationViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState = _uiState.asStateFlow()

    fun validate(): Boolean {
        val firstNameError = AuthValidator.validateFirstName(_uiState.value.firstName.toString())
        val lastNameError = AuthValidator.validateLastName(_uiState.value.lastName.toString())
        val emailError = AuthValidator.validateEmail(_uiState.value.email.text.toString())
        val passwordError = AuthValidator.validatePassword(_uiState.value.password.text.toString())
        val acceptError = AuthValidator.validateAccept(_uiState.value.accepted)

        _uiState.update {
            it.copy(
                firstNameError = firstNameError,
                lastNameError = lastNameError,
                emailError = emailError,
                passwordError = passwordError,
                acceptError = acceptError
            )
        }
        return firstNameError == null && lastNameError == null && emailError == null && passwordError == null && acceptError == null
    }

    fun onChangeAccepted(accepted: Boolean) {
        _uiState.update { state ->
            state.copy(
                accepted = accepted,
                acceptError = if (accepted) null else state.acceptError
            )
        }
    }
}