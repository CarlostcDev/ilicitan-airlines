package com.carlostcdev.ilicitanairlines.ui.screens.auth.registration

import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState

data class RegistrationUiState(
    val firstName: TextFieldState = TextFieldState(),
    val lastName: TextFieldState = TextFieldState(),
    val email: TextFieldState = TextFieldState(),
    val password: TextFieldState = TextFieldState(),
    val verificationCode: TextFieldState = TextFieldState(),
    val accepted: Boolean = false,
    @param:StringRes val firstNameError: Int? = null,
    @param:StringRes val lastNameError: Int? = null,
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    @param:StringRes val acceptError: Int? = null,
    @param:StringRes val verificationCodeError: Int? = null
)