package com.carlostcdev.ilicitanairlines.ui.screens.auth

import android.app.Activity
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModel
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.auth.GoogleAuthManager
import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.remote.auth.repository.AuthRepository
import com.carlostcdev.ilicitanairlines.ui.enums.AccountType
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val googleAuthManager: GoogleAuthManager,
    private val sessionManager: SessionManager
) : ViewModel() {
    val session = sessionManager.session
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    suspend fun loginWithGoogle(activity: Activity) {
        if (_uiState.value.pendingGoogleAccount != null) return
        authenticateWithGoogle(activity)
    }

    suspend fun linkGoogleAccount(activity: Activity, password: String) {
        if (_uiState.value.pendingGoogleAccount == null || password.isBlank()) return
        authenticateWithGoogle(activity, password)
    }

    private suspend fun authenticateWithGoogle(activity: Activity, password: String? = null) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }

        try {
            val challenge = authRepository.requestGoogleChallenge()
            val credential = googleAuthManager.getCredential(activity, challenge.nonce)
            val email = credential.email?.takeIf { it.isNotBlank() } ?: run {
                _uiState.update { it.copy(error = R.string.auth_invalid_profile) }
                return
            }

            val response = if (password == null) {
                try {
                    authRepository.loginWithGoogle(credential.idToken)
                } catch (e: HttpException) {
                    if (e.code() != 409) throw e
                    _uiState.update { it.copy(pendingGoogleAccount = email) }
                    return
                }
            } else {
                if (!email.equals(_uiState.value.pendingGoogleAccount, ignoreCase = true)) {
                    _uiState.update { it.copy(error = R.string.auth_google_account_mismatch) }
                    return
                }
                authRepository.linkGoogleAccount(credential.idToken, password)
            }

            sessionManager.saveSession(response)
            _uiState.update { it.copy(accountType = AccountType.LOGGED, pendingGoogleAccount = null) }
        } catch (_: GetCredentialCancellationException) {
            _uiState.update { it.copy(error = null) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            _uiState.update {
                it.copy(error = when (e.code()) {
                    400 -> R.string.auth_invalid_profile
                    401 -> R.string.auth_invalid_credentials
                    403 -> if (password != null) R.string.auth_google_link_denied else R.string.auth_verification_required
                    409 -> R.string.auth_google_link_conflict
                    429 -> R.string.auth_rate_limit
                    else -> R.string.auth_error
                })
            }
        } catch (_: IOException) {
            _uiState.update { it.copy(error = R.string.auth_network_error) }
        } catch (_: GetCredentialException) {
            _uiState.update { it.copy(error = R.string.auth_google_error) }
        } catch (_: GoogleIdTokenParsingException) {
            _uiState.update { it.copy(error = R.string.auth_google_error) }
        } catch (_: IllegalStateException) {
            _uiState.update { it.copy(error = R.string.auth_google_error) }
        } finally {
            _uiState.update { it.copy(isLoading = false) }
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
        _uiState.value = AuthUiState(accountType = AccountType.GUEST)
    }
}