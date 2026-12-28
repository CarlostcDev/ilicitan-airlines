package com.carlostcdev.ilicitanairlines.data.local.session

import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.response.AuthResponse
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
sealed interface StoredSession {
    val sessionKey: String
        get() = when (this) {
            Guest -> "guest"
            is Authenticated -> sessionId
        }

    @Serializable
    data object Guest: StoredSession

    @Serializable
    class Authenticated(
        val accessToken: String,
        val refreshToken: String,
        val tokenType: String,
        val accessTokenExpiresAt: Long,
        val refreshTokenExpiresAt: Long,
        val sessionId: String = UUID.randomUUID().toString()
    ) : StoredSession {
        val isAccessTokenExpired: Boolean get() = System.currentTimeMillis() >= accessTokenExpiresAt
        val isRefreshTokenExpired: Boolean get() = System.currentTimeMillis() >= refreshTokenExpiresAt

        companion object {
            fun from(response: AuthResponse, sessionId: String = UUID.randomUUID().toString()): Authenticated {
                val now = System.currentTimeMillis()
                return Authenticated(
                    accessToken = response.accessToken,
                    refreshToken = response.refreshToken,
                    tokenType = response.tokenType,
                    accessTokenExpiresAt = now + response.expiresIn * 1000L,
                    refreshTokenExpiresAt = now + response.refreshExpiresIn * 1000L,
                    sessionId = sessionId
                )
            }
        }
    }
}