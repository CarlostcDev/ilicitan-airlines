package com.carlostcdev.ilicitanairlines.data.local.useraccount

import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse

sealed interface UserAccountState {
    data object Empty : UserAccountState
    data object Loading : UserAccountState
    data class Success(val user: UserAccountResponse) : UserAccountState
    data object NetworkError : UserAccountState
    data object Error : UserAccountState
}