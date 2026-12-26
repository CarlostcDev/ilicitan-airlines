package com.carlostcdev.ilicitanairlines.ui.screens.auth.resetpassword

import android.app.Activity
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.auth.GoogleAuthManager
import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.local.session.StoredSession
import com.carlostcdev.ilicitanairlines.data.remote.auth.repository.AuthRepository
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository.UserAccountRepository
import com.carlostcdev.ilicitanairlines.ui.enums.ResetPasswordMode
import com.carlostcdev.ilicitanairlines.ui.enums.StatusSnackbarType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.notifyRequestError
import com.carlostcdev.ilicitanairlines.util.state.notifySnackbar
import com.carlostcdev.ilicitanairlines.util.state.request
import com.carlostcdev.ilicitanairlines.util.validation.AuthValidator
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.security.GeneralSecurityException
import javax.inject.Inject

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userAccountRepository: UserAccountRepository,
    private val googleAuthManager: GoogleAuthManager,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ResetPasswordUiState())
    val uiState = _uiState.asStateFlow()

    private fun validate(mode: ResetPasswordMode): Boolean {
        val state = _uiState.value
        val email = state.email.text.toString()
        val currentPassword = state.currentPassword.text.toString()
        val newPassword = state.newPassword.text.toString()

        val emailError = if (mode == ResetPasswordMode.REQUEST) AuthValidator.validateEmail(email) else null
        val currentPasswordError = if (mode == ResetPasswordMode.CHANGE) AuthValidator.validatePassword(currentPassword) else null
        val newPasswordError = when {
            mode == ResetPasswordMode.REQUEST -> null
            mode == ResetPasswordMode.CHANGE && currentPassword == newPassword && newPassword.isNotEmpty() -> R.string.error_password_same
            else -> AuthValidator.validateRegistrationPassword(newPassword)
        }

        _uiState.update {
            it.copy(
                emailError = emailError,
                currentPasswordError = currentPasswordError,
                newPasswordError = newPasswordError
            )
        }

        return emailError == null && currentPasswordError == null && newPasswordError == null
    }

    private fun notifyPasswordError(mode: ResetPasswordMode, error: RequestStatus.Error) {
        notifyRequestError(
            when (error.httpCode) {
                403 -> when (mode) {
                    ResetPasswordMode.CHANGE -> R.string.auth_incorrect_current_password
                    ResetPasswordMode.SET -> R.string.auth_google_password_verification_failed
                    else -> error.messageRes
                }
                409 -> when (mode) {
                    ResetPasswordMode.CHANGE -> R.string.auth_password_not_set
                    ResetPasswordMode.SET -> R.string.auth_password_already_set
                    else -> error.messageRes
                }
                400 -> if (mode == ResetPasswordMode.CONFIRM) R.string.auth_invalid_password_reset_token else error.messageRes
                else -> error.messageRes
            }
        )
    }

    fun submit(mode: ResetPasswordMode, activity: Activity? = null, token: String? = null) {
        if (_uiState.value.isLoading || _uiState.value.completedMode != null || !validate(mode)) return

        val state = _uiState.value
        val email = state.email.text.toString().trim()
        val currentPassword = state.currentPassword.text.toString()
        val newPassword = state.newPassword.text.toString()
        val sessionId = (sessionManager.session.value as? StoredSession.Authenticated)?.sessionId
        val requiresSession = mode == ResetPasswordMode.CHANGE || mode == ResetPasswordMode.SET

        if (requiresSession && sessionId == null) {
            notifyRequestError(R.string.error_request_unauthorized)
            return
        }

        if (mode == ResetPasswordMode.CONFIRM && (token == null || !token.matches(Regex("^[A-Za-z0-9_-]{43}$")))) {
            notifyRequestError(R.string.auth_invalid_password_reset_token)
            return
        }

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val onError: (RequestStatus.Error) -> Unit = { notifyPasswordError(mode, it) }

            try {
                val result = when (mode) {
                    ResetPasswordMode.CHANGE -> request(onError = onError) {
                        userAccountRepository.changePassword(currentPassword, newPassword)
                    }

                    ResetPasswordMode.SET -> {
                        if (activity == null) {
                            notifyRequestError(R.string.auth_google_error)
                            return@launch
                        }

                        val challenge = request {
                            authRepository.requestGoogleChallenge()
                        }.dataOrNull() ?: return@launch

                        val credential = googleAuthManager.getCredential(activity, challenge.nonce)

                        if ((sessionManager.session.value as? StoredSession.Authenticated)?.sessionId != sessionId) {
                            notifyRequestError(R.string.error_request_unauthorized)
                            return@launch
                        }

                        request(onError = onError) {
                            userAccountRepository.setPassword(credential.idToken, newPassword)
                        }
                    }

                    ResetPasswordMode.REQUEST -> request(onError = onError) {
                        authRepository.requestPasswordReset(email)
                    }

                    ResetPasswordMode.CONFIRM -> request(onError = onError) {
                        authRepository.confirmPasswordReset(requireNotNull(token), newPassword)
                    }
                }

                if (result is RequestStatus.Success) {
                    _uiState.value.currentPassword.edit { replace(0, length, "") }
                    _uiState.value.newPassword.edit { replace(0, length, "") }
                    _uiState.update { it.copy(completedMode = mode) }

                    notifySnackbar(
                        messageRes = if (mode == ResetPasswordMode.REQUEST) R.string.auth_password_reset_requested else R.string.auth_password_updated,
                        type = StatusSnackbarType.SUCCESS
                    )

                    if (requiresSession && sessionId != null) {
                        sessionManager.clearSession(sessionId)
                    }
                }
            } catch (_: GetCredentialCancellationException) {
                return@launch
            } catch (e: CancellationException) {
                throw e
            } catch (_: GetCredentialException) {
                notifyRequestError(R.string.auth_google_error)
            } catch (_: GoogleIdTokenParsingException) {
                notifyRequestError(R.string.auth_google_error)
            } catch (_: IllegalStateException) {
                notifyRequestError(R.string.auth_error)
            } catch (_: IOException) {
                notifyRequestError(
                    if (_uiState.value.completedMode != null) R.string.auth_storage_error else R.string.auth_network_error
                )
            } catch (_: GeneralSecurityException) {
                notifyRequestError(R.string.auth_storage_error)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}