package com.carlostcdev.ilicitanairlines.ui.screens.auth.login

import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState

data class LoginUiState(
    val email: TextFieldState = TextFieldState(),
    val password: TextFieldState = TextFieldState(),
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null
)
