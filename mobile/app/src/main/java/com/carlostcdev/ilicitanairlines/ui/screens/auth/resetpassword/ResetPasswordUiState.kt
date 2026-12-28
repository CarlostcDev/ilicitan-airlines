package com.carlostcdev.ilicitanairlines.ui.screens.auth.resetpassword

import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState
import com.carlostcdev.ilicitanairlines.ui.enums.ResetPasswordMode

data class ResetPasswordUiState(
    val email: TextFieldState = TextFieldState(),
    val currentPassword: TextFieldState = TextFieldState(),
    val newPassword: TextFieldState = TextFieldState(),
    val verificationCode: TextFieldState = TextFieldState(),
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val currentPasswordError: Int? = null,
    @param:StringRes val newPasswordError: Int? = null,
    @param:StringRes val verificationCodeError: Int? = null,
    @param:StringRes val verificationError: Int? = null,
    val pendingResetEmail: String? = null,
    val verificationResendAvailableAt: Long = 0L,
    val isLoading: Boolean = false,
    val completedMode: ResetPasswordMode? = null
)