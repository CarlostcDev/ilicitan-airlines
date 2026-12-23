package com.carlostcdev.ilicitanairlines.ui.screens.auth.registration

import androidx.lifecycle.ViewModel
import com.carlostcdev.ilicitanairlines.util.validation.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RegistrationViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState = _uiState.asStateFlow()

    fun validate(): Boolean {
        val state = _uiState.value
        val firstNameError = AuthValidator.validateFirstName(state.firstName.text.toString().trim())
        val lastNameError = AuthValidator.validateLastName(state.lastName.text.toString().trim())
        val emailError = AuthValidator.validateEmail(state.email.text.toString())
        val passwordError = AuthValidator.validateRegistrationPassword(state.password.text.toString())
        val acceptError = AuthValidator.validateAccept(state.accepted)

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

    fun validateVerificationCode(): Boolean {
        val error = AuthValidator.validateVerificationCode(_uiState.value.verificationCode.text.toString())
        _uiState.update { it.copy(verificationCodeError = error) }
        return error == null
    }

    fun clearVerificationCode() {
        _uiState.value.verificationCode.edit {
            replace(0, length, "")
        }
        _uiState.update { it.copy(verificationCodeError = null) }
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