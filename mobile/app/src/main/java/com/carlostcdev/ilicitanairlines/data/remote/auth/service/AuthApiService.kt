package com.carlostcdev.ilicitanairlines.data.remote.auth.service

import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.EmailVerificationRequest
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.GoogleLinkRequest
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.GoogleLoginRequest
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.LoginRequest
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.PasswordResetConfirmRequest
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.PasswordResetRequest
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.RefreshTokenRequest
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.RegisterRequest
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.response.AuthResponse
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.response.OAuthChallengeResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/google/challenge")
    suspend fun requestGoogleChallenge(): OAuthChallengeResponse

    @POST("auth/google/login")
    suspend fun loginWithGoogle(@Body request: GoogleLoginRequest): AuthResponse

    @POST("auth/google/link")
    suspend fun linkGoogleAccount(@Body request: GoogleLinkRequest): AuthResponse

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): AuthResponse

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest)

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/email-verification/request")
    suspend fun requestEmailVerification(@Body request: EmailVerificationRequest)

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest)

    @POST("auth/password-reset/request")
    suspend fun requestPasswordReset(@Body request: PasswordResetRequest)

    @POST("auth/password-reset/confirm")
    suspend fun confirmPasswordReset(@Body request: PasswordResetConfirmRequest)
}