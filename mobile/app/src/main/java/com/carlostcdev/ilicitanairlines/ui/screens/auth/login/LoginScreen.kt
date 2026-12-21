package com.carlostcdev.ilicitanairlines.ui.screens.auth.login

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.GoogleButton
import com.carlostcdev.ilicitanairlines.ui.components.GoogleLinkBottomSheet
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.TextField
import com.carlostcdev.ilicitanairlines.ui.screens.auth.AuthViewModel
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onRegister: () -> Unit,
    onBack: () -> Unit,
    onLogin: (String, String) -> Unit,
    onForgotPassword: (() -> Unit)?,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel
) {
    val state by authViewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current ?: return
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    val password = remember { TextFieldState() }

    Column(
        modifier = modifier
            .padding(AppSpacing.p20)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.logo_ilicitan_airlines_banner_color),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .padding(bottom = AppSpacing.p12)
        )
        Text(
            text = stringResource(R.string.login),
            fontSize = AppTextSizes.t32,
            fontWeight = FontWeight.SemiBold
        )
        TextField(
            value = email,
            onValueChange = { email = it },
            title = "Correo electrónico",
            placeholder = "Introduce tu correo electrónico",
            writable = !state.isLoading,
            action = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )

        TextField(
            password = password,
            title = "Contraseña",
            placeholder = "Introduce tu contraseña",
            writable = !state.isLoading
        )
        AppButton(
            label = "Iniciar sesión",
            onClick = { onLogin(email.trim(), password.text.toString()) },
            enabled = email.isNotBlank() && password.text.isNotEmpty() && !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        )
        Separator()
        GoogleButton(
            onClick = {
                scope.launch {
                    authViewModel.loginWithGoogle(activity)
                }
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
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