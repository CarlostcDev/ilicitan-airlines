package com.carlostcdev.ilicitanairlines.data.remote.useraccount.service

import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import retrofit2.http.GET

interface UserAccountApiService {
    @GET("user-accounts/me")
    suspend fun getCurrentUser(): UserAccountResponse
}