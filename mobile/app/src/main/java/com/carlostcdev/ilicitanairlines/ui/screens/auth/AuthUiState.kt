package com.carlostcdev.ilicitanairlines.ui.screens.auth

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.ui.enums.AccountType

data class AuthUiState(
    val accountType: AccountType = AccountType.INITIALIZING,
    val pendingGoogleAccount: String? = null,
    val pendingRegistrationEmail: String? = null,
    val isRegistrationCompleted: Boolean = false,
    val verificationResendAvailableAt: Long = 0L,
    val isLoading: Boolean = false,
    val isSelectingGoogleAccount: Boolean = false,
    @param:StringRes val error: Int? = null
) {
    val isInitializing: Boolean get() = accountType == AccountType.INITIALIZING
    val isGuest: Boolean get() = accountType == AccountType.GUEST
    val isLogged: Boolean get() = accountType == AccountType.LOGGED
    val isUnauthenticated: Boolean get() = accountType == AccountType.UNAUTHENTICATED
    val isBusy: Boolean get() = isLoading || isSelectingGoogleAccount
}