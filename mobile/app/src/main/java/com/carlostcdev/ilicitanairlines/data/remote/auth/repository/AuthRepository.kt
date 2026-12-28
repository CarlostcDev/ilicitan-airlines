package com.carlostcdev.ilicitanairlines.data.remote.auth.repository

import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.response.AuthResponse
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.response.OAuthChallengeResponse

interface AuthRepository {
    suspend fun requestGoogleChallenge(): OAuthChallengeResponse
    suspend fun loginWithGoogle(idToken: String): AuthResponse
    suspend fun linkGoogleAccount(idToken: String, password: String): AuthResponse
    suspend fun refreshToken(refreshToken: String): AuthResponse
    suspend fun logout(refreshToken: String)
    suspend fun login(email: String, password: String): AuthResponse
    suspend fun requestEmailVerification(email: String)
    suspend fun register(firstName: String, lastName: String, email: String, verificationCode: String, password: String, phone: String? = null)
    suspend fun requestPasswordReset(email: String)
    suspend fun confirmPasswordReset(email: String, verificationCode: String, newPassword: String)
}