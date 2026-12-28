package com.carlostcdev.ilicitanairlines.data.local.useraccount

import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.local.session.StoredSession
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository.UserAccountRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserAccountManager @Inject constructor(
    private val sessionManager: SessionManager,
    private val userAccountRepository: UserAccountRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshTrigger = MutableStateFlow(0)
    private val _state = MutableStateFlow<UserAccountState>(UserAccountState.Empty)
    val state = _state.asStateFlow()

    init {
        scope.launch {
            sessionManager.session
                .map { (it as? StoredSession.Authenticated)?.sessionId }
                .distinctUntilChanged()
                .combine(refreshTrigger) { sessionId, _ -> sessionId }
                .collectLatest { sessionId ->
                    if (sessionId == null) {
                        _state.value = UserAccountState.Empty
                        return@collectLatest
                    }

                    _state.value = UserAccountState.Loading

                    val result = try {
                        UserAccountState.Success(userAccountRepository.getCurrentUser(sessionId))
                    } catch (_: IOException) {
                        UserAccountState.NetworkError
                    } catch (_: HttpException) {
                        UserAccountState.Error
                    } catch (_: SerializationException) {
                        UserAccountState.Error
                    }

                    if ((sessionManager.session.value as? StoredSession.Authenticated)?.sessionId == sessionId) {
                        _state.value = result
                    }
                }
        }
    }

    fun refresh() {
        if (sessionManager.session.value !is StoredSession.Authenticated) return
        if (_state.value == UserAccountState.Loading) return
        refreshTrigger.update { it + 1 }
    }
}