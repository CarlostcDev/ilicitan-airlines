package com.carlostcdev.ilicitanairlines.ui.screens.auth.login

import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState

data class LoginUiState(
    val email: TextFieldState = TextFieldState(),
    val password: TextFieldState = TextFieldState(),
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null
)
