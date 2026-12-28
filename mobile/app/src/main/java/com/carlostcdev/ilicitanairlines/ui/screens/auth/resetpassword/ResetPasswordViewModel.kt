package com.carlostcdev.ilicitanairlines.ui.screens.auth.resetpassword

import android.app.Activity
import android.os.SystemClock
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
                403 -> if (mode == ResetPasswordMode.CHANGE) R.string.auth_incorrect_current_password else R.string.auth_google_password_verification_failed
                409 -> if (mode == ResetPasswordMode.CHANGE) R.string.auth_password_not_set else R.string.auth_password_already_set
                else -> error.messageRes
            }
        )
    }

    fun submit(mode: ResetPasswordMode, activity: Activity? = null) {
        val state = _uiState.value
        if (state.isLoading || state.completedMode != null || state.pendingResetEmail != null || !validate(mode)) return

        when (mode) {
            ResetPasswordMode.REQUEST -> requestPasswordReset(state.email.text.toString().trim())
            ResetPasswordMode.CHANGE, ResetPasswordMode.SET -> updatePassword(mode, activity)
        }
    }

    private fun updatePassword(mode: ResetPasswordMode, activity: Activity?) {
        val state = _uiState.value
        val currentPassword = state.currentPassword.text.toString()
        val newPassword = state.newPassword.text.toString()
        val sessionId = (sessionManager.session.value as? StoredSession.Authenticated)?.sessionId

        if (sessionId == null) {
            notifyRequestError(R.string.error_request_unauthorized)
            return
        }

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val onError: (RequestStatus.Error) -> Unit = { notifyPasswordError(mode, it) }

            try {
                val result = if (mode == ResetPasswordMode.CHANGE) {
                    request(onError = onError) {
                        userAccountRepository.changePassword(currentPassword, newPassword, sessionId)
                    }
                } else {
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
                        userAccountRepository.setPassword(credential.idToken, newPassword, sessionId)
                    }
                }

                if (result is RequestStatus.Success) {
                    completePassword(mode)
                    sessionManager.clearSession(sessionId)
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

    private fun requestPasswordReset(email: String) {
        val state = _uiState.value
        if (state.isLoading || state.completedMode != null) return
        if (state.pendingResetEmail == email && SystemClock.elapsedRealtime() < state.verificationResendAvailableAt) return

        _uiState.update { it.copy(isLoading = true, verificationError = null) }

        viewModelScope.launch {
            try {
                val result = request(
                    onError = { error ->
                        if (state.pendingResetEmail != null) {
                            _uiState.update { it.copy(verificationError = error.messageRes) }
                        } else {
                            notifyRequestError(error)
                        }
                    }
                ) {
                    authRepository.requestPasswordReset(email)
                }

                if (result is RequestStatus.Success) {
                    clearVerificationCode()
                    _uiState.update {
                        it.copy(
                            pendingResetEmail = email,
                            verificationResendAvailableAt = SystemClock.elapsedRealtime() + 60_000L,
                            verificationCodeError = null,
                            verificationError = null
                        )
                    }
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun confirmPasswordReset() {
        val state = _uiState.value
        val email = state.pendingResetEmail ?: return
        if (state.isLoading || state.completedMode != null) return

        val verificationCode = state.verificationCode.text.toString()
        val verificationCodeError = AuthValidator.validateVerificationCode(verificationCode)

        _uiState.update {
            it.copy(
                verificationCodeError = verificationCodeError,
                verificationError = null
            )
        }

        if (verificationCodeError != null) return

        val newPassword = state.newPassword.text.toString()
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                val result = request(
                    onError = { error ->
                        _uiState.update {
                            if (error.httpCode == 400) {
                                it.copy(verificationCodeError = R.string.auth_invalid_verification_code)
                            } else {
                                it.copy(verificationError = error.messageRes)
                            }
                        }
                    }
                ) {
                    authRepository.confirmPasswordReset(email, verificationCode, newPassword)
                }

                if (result is RequestStatus.Success) {
                    completePassword(ResetPasswordMode.REQUEST)
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun resendPasswordReset() {
        val email = _uiState.value.pendingResetEmail ?: return
        requestPasswordReset(email)
    }

    fun cancelPasswordReset() {
        if (_uiState.value.isLoading) return
        clearVerificationCode()

        _uiState.update {
            it.copy(
                pendingResetEmail = null,
                verificationResendAvailableAt = 0L,
                verificationCodeError = null,
                verificationError = null
            )
        }
    }

    private fun clearVerificationCode() {
        _uiState.value.verificationCode.edit { replace(0, length, "") }
    }

    private fun completePassword(mode: ResetPasswordMode) {
        _uiState.value.currentPassword.edit { replace(0, length, "") }
        _uiState.value.newPassword.edit { replace(0, length, "") }
        clearVerificationCode()

        _uiState.update {
            it.copy(
                pendingResetEmail = null,
                verificationResendAvailableAt = 0L,
                verificationCodeError = null,
                verificationError = null,
                completedMode = mode
            )
        }

        notifySnackbar(
            messageRes = R.string.auth_password_updated,
            type = StatusSnackbarType.SUCCESS
        )
    }
}