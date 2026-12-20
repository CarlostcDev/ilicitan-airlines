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
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.screens.auth.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onRegister: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel
) {
    val state by authViewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current ?: return
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
    ) {
        AppButton(
            label = stringResource(R.string.login_google),
            enabled = !state.isLoading,
            onClick = {
                scope.launch {
                    authViewModel.loginWithGoogle(activity)
                }
            }
        )

        state.error?.let {
            Text(text = stringResource(it))
        }
    }
}