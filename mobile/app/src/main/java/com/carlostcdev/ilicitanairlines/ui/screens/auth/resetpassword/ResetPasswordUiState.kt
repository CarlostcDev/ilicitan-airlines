package com.carlostcdev.ilicitanairlines.ui.screens.auth.resetpassword

import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState
import com.carlostcdev.ilicitanairlines.ui.enums.ResetPasswordMode

data class ResetPasswordUiState(
    val email: TextFieldState = TextFieldState(),
    val currentPassword: TextFieldState = TextFieldState(),
    val newPassword: TextFieldState = TextFieldState(),
    @StringRes val emailError: Int? = null,
    @StringRes val currentPasswordError: Int? = null,
    @StringRes val newPasswordError: Int? = null,
    val isLoading: Boolean = false,
    val completedMode: ResetPasswordMode? = null
)