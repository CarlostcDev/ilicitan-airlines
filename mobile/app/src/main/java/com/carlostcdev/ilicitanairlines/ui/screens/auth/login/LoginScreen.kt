package com.carlostcdev.ilicitanairlines.ui.screens.auth.login

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.ui.components.GoogleButton
import com.carlostcdev.ilicitanairlines.ui.components.GoogleLinkBottomSheet
import com.carlostcdev.ilicitanairlines.ui.screens.auth.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onRegister: () -> Unit,
    onBack: () -> Unit,
    onForgotPassword: (() -> Unit)?,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel
) {
    val state by authViewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current ?: return
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
    ) {
        GoogleButton(
            onClick = {
                scope.launch {
                    authViewModel.loginWithGoogle(activity)
                }
            },
            enabled = !state.isLoading
        )

        if (state.pendingGoogleAccount == null) {
            state.error?.let {
                Text(text = stringResource(it))
            }
        }
    }

    state.pendingGoogleAccount?.let { email ->
        GoogleLinkBottomSheet(
            email = email,
            isLoading = state.isLoading,
            error = state.error,
            onConfirm = { password ->
                scope.launch {
                    authViewModel.linkGoogleAccount(activity, password)
                }
            },
            onDismiss = authViewModel::cancelGoogleLink,
            onForgotPassword = onForgotPassword,
            onClearError = authViewModel::clearError
        )
    }
}