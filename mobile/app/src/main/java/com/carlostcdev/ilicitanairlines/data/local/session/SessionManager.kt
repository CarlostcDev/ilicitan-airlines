package com.carlostcdev.ilicitanairlines.data.local.session

import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.response.AuthResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor() {
    private val _session = MutableStateFlow<AuthResponse?>(null)
    val session = _session.asStateFlow()

    fun saveSession(response: AuthResponse) {
        _session.value = response
    }

    fun clearSession() {
        _session.value = null
    }
}