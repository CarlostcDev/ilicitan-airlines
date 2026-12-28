package com.carlostcdev.ilicitanairlines.data.remote.auth.repository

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
import com.carlostcdev.ilicitanairlines.data.remote.auth.service.AuthApiService
import javax.inject.Inject

class NetworkAuthRepository @Inject constructor(
    private val authApiService: AuthApiService
) : AuthRepository {
    override suspend fun requestGoogleChallenge(): OAuthChallengeResponse =
        authApiService.requestGoogleChallenge()

    override suspend fun loginWithGoogle(idToken: String): AuthResponse =
        authApiService.loginWithGoogle(GoogleLoginRequest(idToken))

    override suspend fun linkGoogleAccount(idToken: String, password: String): AuthResponse =
        authApiService.linkGoogleAccount(GoogleLinkRequest(idToken, password))

    override suspend fun refreshToken(refreshToken: String): AuthResponse =
        authApiService.refreshToken(RefreshTokenRequest(refreshToken))

    override suspend fun logout(refreshToken: String) = authApiService.logout(RefreshTokenRequest(refreshToken))

    override suspend fun login(email: String, password: String): AuthResponse =
        authApiService.login(LoginRequest(email, password, "MOBILE"))

    override suspend fun requestEmailVerification(email: String) {
        authApiService.requestEmailVerification(EmailVerificationRequest(email))
    }

    override suspend fun register(firstName: String, lastName: String, email: String, verificationCode: String, password: String, phone: String?) {
        authApiService.register(RegisterRequest(firstName, lastName, email, verificationCode, password, phone))
    }

    override suspend fun requestPasswordReset(email: String) {
        authApiService.requestPasswordReset(PasswordResetRequest(email))
    }

    override suspend fun confirmPasswordReset(email: String, verificationCode: String, newPassword: String) {
        authApiService.confirmPasswordReset(PasswordResetConfirmRequest(email, verificationCode, newPassword))
    }
}