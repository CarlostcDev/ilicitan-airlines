package com.carlostcdev.ilicitanairlines.data.local.session

import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.response.AuthResponse
import com.carlostcdev.ilicitanairlines.data.remote.auth.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.security.UnrecoverableKeyException
import javax.crypto.AEADBadTagException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val sessionStorage: SessionStorage,
    private val authRepository: AuthRepository
) {
    private val mutex = Mutex()
    private val _session = MutableStateFlow<StoredSession?>(null)
    val session = _session.asStateFlow()

    suspend fun restoreSession(): StoredSession? = mutex.withLock {
        val storedSession = try {
            sessionStorage.getSession()
        } catch (_: UnrecoverableKeyException) {
            clearStoredSession()
            return@withLock null
        } catch (_: AEADBadTagException) {
            clearStoredSession()
            return@withLock null
        } catch (_: SerializationException) {
            clearStoredSession()
            return@withLock null
        } catch (_: IllegalArgumentException) {
            clearStoredSession()
            return@withLock null
        }

        when (storedSession) {
            null -> {
                _session.value = null
                null
            }
            StoredSession.Guest -> {
                _session.value = storedSession
                storedSession
            }
            is StoredSession.Authenticated -> {
                when {
                    storedSession.isRefreshTokenExpired -> {
                        clearStoredSession()
                        null
                    }
                    storedSession.isAccessTokenExpired -> renewSession(storedSession)
                    else -> {
                        _session.value = storedSession
                        storedSession
                    }
                }
            }
        }
    }

    suspend fun saveSession(response: AuthResponse) = mutex.withLock {
        persistSession(StoredSession.Authenticated.from(response))
    }

    suspend fun continueAsGuest() = mutex.withLock {
        persistSession(StoredSession.Guest)
    }

    suspend fun logout() = mutex.withLock {
        val current = _session.value as? StoredSession.Authenticated
        try {
            if (current != null) authRepository.logout(current.refreshToken)
        } finally {
            clearStoredSession()
        }
    }

    suspend fun clearSession() = mutex.withLock {
        clearStoredSession()
    }

    suspend fun clearSession(sessionId: String) = mutex.withLock {
        if ((_session.value as? StoredSession.Authenticated)?.sessionId != sessionId) return@withLock
        clearStoredSession()
    }

    suspend fun getValidSession(sessionId: String): StoredSession.Authenticated? = mutex.withLock {
        val current = _session.value as? StoredSession.Authenticated ?: return@withLock null
        if (current.sessionId != sessionId) return@withLock null
        when {
            current.isRefreshTokenExpired -> {
                clearStoredSession()
                null
            }
            current.isAccessTokenExpired -> renewSession(current)
            else -> current
        }
    }

    suspend fun refreshAccessToken(previousToken: String, sessionId: String): String? = mutex.withLock {
        val current = _session.value as? StoredSession.Authenticated ?: return@withLock null
        if (current.sessionId != sessionId) return@withLock null
        if (current.isRefreshTokenExpired) {
            clearStoredSession()
            return@withLock null
        }
        if (current.accessToken != previousToken && !current.isAccessTokenExpired) {
            return@withLock current.accessToken
        }
        renewSession(current)?.accessToken
    }

    private suspend fun renewSession(current: StoredSession.Authenticated): StoredSession.Authenticated? {
        return try {
            val response = authRepository.refreshToken(current.refreshToken)
            val renewed = StoredSession.Authenticated.from(response, current.sessionId)
            persistSession(renewed)
            renewed
        } catch (e: HttpException) {
            if (e.code() != 401) throw e
            clearStoredSession()
            null
        }
    }

    private suspend fun persistSession(session: StoredSession) {
        sessionStorage.saveSession(session)
        _session.value = session
    }

    private suspend fun clearStoredSession() {
        sessionStorage.clearSession()
        _session.value = null
    }
}