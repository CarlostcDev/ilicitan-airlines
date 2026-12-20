package com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository

import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse

interface UserAccountRepository {
    suspend fun getCurrentUser(): UserAccountResponse
}