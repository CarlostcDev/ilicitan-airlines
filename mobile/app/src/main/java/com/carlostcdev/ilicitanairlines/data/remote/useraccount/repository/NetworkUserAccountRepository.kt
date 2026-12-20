package com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository

import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.service.UserAccountApiService
import javax.inject.Inject

class NetworkUserAccountRepository @Inject constructor(
    private val userAccountApiService: UserAccountApiService
) : UserAccountRepository {
    override suspend fun getCurrentUser(): UserAccountResponse {
        return userAccountApiService.getCurrentUser()
    }
}