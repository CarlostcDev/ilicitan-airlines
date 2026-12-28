package com.carlostcdev.ilicitanairlines.ui.screens.auth

import android.app.Activity
import android.os.SystemClock
import androidx.annotation.StringRes
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.auth.GoogleAuthManager
import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.local.session.StoredSession
import com.carlostcdev.ilicitanairlines.data.local.useraccount.UserAccountManager
import com.carlostcdev.ilicitanairlines.data.remote.auth.repository.AuthRepository
import com.carlostcdev.ilicitanairlines.ui.enums.AccountType
import com.carlostcdev.ilicitanairlines.util.state.RequestErrorType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.notifyRequestError
import com.carlostcdev.ilicitanairlines.util.state.request
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.security.GeneralSecurityException
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val googleAuthManager: GoogleAuthManager,
    private val sessionManager: SessionManager,
    private val userAccountManager: UserAccountManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()
    val userAccountState = userAccountManager.state

    init {
        restoreSession()
    }

    private fun showError(@StringRes messageRes: Int) {
        if (_uiState.value.pendingGoogleAccount != null || _uiState.value.pendingRegistrationEmail != null) {
            _uiState.update { it.copy(error = messageRes) }
        } else {
            notifyRequestError(messageRes)
        }
    }

    private fun authErrorMessage(error: RequestStatus.Error, httpError: (Int) -> Int): Int =
        error.httpCode?.let(httpError) ?: when (error.type) {
            RequestErrorType.CONNECTION,
            RequestErrorType.TIMEOUT,
            RequestErrorType.SECURE_CONNECTION -> R.string.auth_network_error
            else -> R.string.auth_error
        }

    fun restoreSession() {
        if (_uiState.value.isLoading || !_uiState.value.isInitializing) return
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                sessionManager.restoreSession()
            } catch (_: IOException) {
                _uiState.update { it.copy(isLoading = false, error = R.string.auth_network_error) }
                return@launch
            } catch (e: HttpException) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = if (e.code() == 429) R.string.auth_rate_limit else R.string.auth_error
                    )
                }
                return@launch
            } catch (_: GeneralSecurityException) {
                _uiState.update { it.copy(isLoading = false, error = R.string.auth_error) }
                return@launch
            }

            sessionManager.session.collect { session ->
                val accountType = when (session) {
                    null -> AccountType.UNAUTHENTICATED
                    StoredSession.Guest -> AccountType.GUEST
                    is StoredSession.Authenticated -> AccountType.LOGGED
                }

                _uiState.update {
                    if (it.accountType == accountType) it else AuthUiState(accountType = accountType)
                }
            }
        }
    }

    suspend fun loginWithGoogle(activity: Activity) {
        if (_uiState.value.pendingGoogleAccount != null) return
        authenticateWithGoogle(activity)
    }

    suspend fun linkGoogleAccount(activity: Activity, password: String) {
        if (_uiState.value.pendingGoogleAccount == null || password.isBlank()) return
        authenticateWithGoogle(activity, password)
    }

    fun login(email: String, password: String) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val response = request(
                    onError = { error ->
                        notifyRequestError(authErrorMessage(error) { code ->
                            when (code) {
                                400, 401 -> R.string.auth_invalid_credentials
                                403 -> R.string.auth_verification_required
                                429 -> R.string.auth_rate_limit
                                else -> R.string.auth_error
                            }
                        })
                    }
                ) {
                    authRepository.login(email.trim(), password)
                }.dataOrNull() ?: return@launch

                sessionManager.saveSession(response)
            } catch (_: IOException) {
                notifyRequestError(R.string.auth_storage_error)
            } catch (_: GeneralSecurityException) {
                notifyRequestError(R.string.auth_storage_error)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun authenticateWithGoogle(activity: Activity, password: String? = null) {
        if (_uiState.value.isLoading || _uiState.value.isSelectingGoogleAccount) return
        _uiState.update { it.copy(isSelectingGoogleAccount = true, error = null) }

        val onError: (RequestStatus.Error) -> Unit = { error ->
            showError(authErrorMessage(error) { code ->
                when (code) {
                    400 -> R.string.auth_invalid_profile
                    401 -> R.string.auth_invalid_credentials
                    403 -> if (password != null) R.string.auth_google_link_denied else R.string.auth_verification_required
                    409 -> R.string.auth_google_link_conflict
                    429 -> R.string.auth_rate_limit
                    else -> R.string.auth_error
                }
            })
        }

        try {
            val challenge = request(onError = onError) {
                authRepository.requestGoogleChallenge()
            }.dataOrNull() ?: return

            val credential = googleAuthManager.getCredential(activity, challenge.nonce)
            _uiState.update { it.copy(isSelectingGoogleAccount = false, isLoading = true) }

            val email = credential.email?.takeIf { it.isNotBlank() } ?: run {
                showError(R.string.auth_invalid_profile)
                return
            }

            val response = if (password == null) {
                request(
                    onError = { error ->
                        if (error.httpCode == 409) {
                            _uiState.update { it.copy(pendingGoogleAccount = email) }
                        } else {
                            onError(error)
                        }
                    }
                ) {
                    authRepository.loginWithGoogle(credential.idToken)
                }.dataOrNull() ?: return
            } else {
                if (!email.equals(_uiState.value.pendingGoogleAccount, ignoreCase = true)) {
                    showError(R.string.auth_google_account_mismatch)
                    return
                }

                request(onError = onError) {
                    authRepository.linkGoogleAccount(credential.idToken, password)
                }.dataOrNull() ?: return
            }

            sessionManager.saveSession(response)
        } catch (_: GetCredentialCancellationException) {
            _uiState.update { it.copy(error = null) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            showError(R.string.auth_network_error)
        } catch (_: GetCredentialException) {
            showError(R.string.auth_google_error)
        } catch (_: GoogleIdTokenParsingException) {
            showError(R.string.auth_google_error)
        } catch (_: IllegalStateException) {
            showError(R.string.auth_google_error)
        } catch (_: GeneralSecurityException) {
            showError(R.string.auth_storage_error)
        } finally {
            _uiState.update { it.copy(isLoading = false, isSelectingGoogleAccount = false) }
        }
    }

    fun requestEmailVerification(email: String) {
        val state = _uiState.value
        if (state.isBusy || state.isLogged || state.pendingGoogleAccount != null) return
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)
        if (state.pendingRegistrationEmail == normalizedEmail && SystemClock.elapsedRealtime() < state.verificationResendAvailableAt) return
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val result = request(
                    onError = { error ->
                        showError(authErrorMessage(error) { code ->
                            when (code) {
                                429 -> R.string.auth_rate_limit
                                else -> R.string.auth_error
                            }
                        })
                    }
                ) {
                    authRepository.requestEmailVerification(normalizedEmail)
                }

                if (result is RequestStatus.Success) {
                    _uiState.update {
                        it.copy(
                            pendingRegistrationEmail = normalizedEmail,
                            isRegistrationCompleted = false,
                            verificationResendAvailableAt = SystemClock.elapsedRealtime() + 60_000L
                        )
                    }
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun cancelGoogleLink() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(pendingGoogleAccount = null, error = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun continueAsGuest() {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                sessionManager.continueAsGuest()
            } catch (_: IOException) {
                notifyRequestError(R.string.auth_storage_error)
            } catch (_: GeneralSecurityException) {
                notifyRequestError(R.string.auth_storage_error)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun register(firstName: String, lastName: String, verificationCode: String, password: String, phone: String? = null) {
        val state = _uiState.value
        if (state.isBusy || state.isLogged || state.pendingGoogleAccount != null) return
        val email = state.pendingRegistrationEmail ?: return
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            var accountCreated = false

            val onError: (RequestStatus.Error) -> Unit = { error ->
                _uiState.update { it.copy(isRegistrationCompleted = accountCreated) }
                showError(authErrorMessage(error) { code ->
                    when (code) {
                        400 -> if (accountCreated) R.string.auth_invalid_credentials else R.string.auth_invalid_verification_code
                        401 -> R.string.auth_invalid_credentials
                        403 -> R.string.auth_verification_required
                        409 -> R.string.auth_email_exists
                        429 -> R.string.auth_rate_limit
                        else -> R.string.auth_error
                    }
                })
            }

            try {
                val result = request(onError = onError) {
                    authRepository.register(
                        firstName = firstName.trim(),
                        lastName = lastName.trim(),
                        email = email,
                        verificationCode = verificationCode,
                        password = password,
                        phone = phone
                    )
                }

                if (result !is RequestStatus.Success) return@launch

                accountCreated = true
                _uiState.update { it.copy(pendingRegistrationEmail = null, verificationResendAvailableAt = 0L) }

                val response = request(onError = onError) {
                    authRepository.login(email, password)
                }.dataOrNull() ?: return@launch

                sessionManager.saveSession(response)
            } catch (_: IOException) {
                _uiState.update { it.copy(isRegistrationCompleted = accountCreated) }
                showError(R.string.auth_storage_error)
            } catch (_: GeneralSecurityException) {
                _uiState.update { it.copy(isRegistrationCompleted = accountCreated) }
                showError(R.string.auth_storage_error)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun resendEmailVerification() {
        val email = _uiState.value.pendingRegistrationEmail ?: return
        requestEmailVerification(email)
    }

    fun resetRegistration() {
        if (_uiState.value.isBusy) return
        _uiState.update {
            it.copy(
                pendingRegistrationEmail = null,
                isRegistrationCompleted = false,
                verificationResendAvailableAt = 0L,
                error = null
            )
        }
    }

    fun logout() {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                sessionManager.logout()
            } catch (_: HttpException) {
                notifyRequestError(R.string.auth_error)
            } catch (_: IOException) {
                notifyRequestError(R.string.auth_network_error)
            } catch (_: GeneralSecurityException) {
                notifyRequestError(R.string.auth_storage_error)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun refreshUserAccount() {
        userAccountManager.refresh()
    }
}