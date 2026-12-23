package com.carlostcdev.ilicitanairlines.ui.screens.auth.login

import androidx.lifecycle.ViewModel
import com.carlostcdev.ilicitanairlines.util.validation.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun validate(): Boolean {
        val emailError = AuthValidator.validateEmail(_uiState.value.email.text.toString())
        val passwordError = AuthValidator.validatePassword(_uiState.value.password.text.toString())
        _uiState.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError
            )
        }
        return emailError == null && passwordError == null
    }
}