package com.carlostcdev.ilicitanairlines.ui.screens.auth.login

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.GoogleButton
import com.carlostcdev.ilicitanairlines.ui.components.GoogleLinkBottomSheet
import com.carlostcdev.ilicitanairlines.ui.components.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.TextField
import com.carlostcdev.ilicitanairlines.ui.screens.auth.AuthViewModel
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onRegister: () -> Unit,
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    viewModel: LoginViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current ?: return
    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    if (authState.isLoading && authState.pendingGoogleAccount == null) {
        LoadingOverlay(message = stringResource(R.string.logging_in))
        return
    }

    Column(
        modifier = modifier
            .padding(AppSpacing.p20)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12),
        ) {
            Image(
                painter = painterResource(R.drawable.logo_ilicitan_airlines_banner_color),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .padding(bottom = AppSpacing.p96)
            )
            Text(
                text = stringResource(R.string.login),
                fontSize = AppTextSizes.t28,
                fontWeight = FontWeight.SemiBold
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                TextField(
                    state = state.email,
                    title = stringResource(R.string.email_adress),
                    placeholder = stringResource(R.string.enter_email_adress),
                    errorMsg = state.emailError?.let { stringResource(it) }.orEmpty(),
                    writable = !authState.isLoading,
                    action = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )
                TextField(
                    password = state.password,
                    title = stringResource(R.string.password),
                    placeholder = stringResource(R.string.enter_password),
                    errorMsg = state.passwordError?.let { stringResource(it) }.orEmpty(),
                    writable = !authState.isLoading
                )
                Text(
                    text = stringResource(R.string.forgot_password),
                    color = if (isPressed) Palette.primary else Palette.black,
                    modifier = Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onForgotPassword
                    ),
                    textDecoration = TextDecoration.Underline,
                    fontSize = AppTextSizes.t12
                )
            }
            AppButton(
                label = stringResource(R.string.login),
                onClick = {
                    if (viewModel.validate()) {
                        authViewModel.login(
                            email = state.email.text.toString(),
                            password = state.password.text.toString()
                        )
                    }
                },
                enabled = !authState.isLoading
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                modifier = Modifier.padding(top = AppSpacing.p12)
            ) {
                Text(
                    text = "¿No tienes una cuenta?",
                    fontSize = AppTextSizes.t12

                )
                Text(
                    text = stringResource(R.string.register),
                    color = if (isPressed) Palette.primary else Palette.black,
                    modifier = Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onForgotPassword
                    ),
                    textDecoration = TextDecoration.Underline,
                    fontSize = AppTextSizes.t12
                )
            }
            Separator {
                Text(
                    text = stringResource(R.string.or_continue_with),
                    color = Palette.darkGray
                )
            }
            GoogleButton(
                onClick = {
                    scope.launch {
                        authViewModel.loginWithGoogle(activity)
                    }
                },
                enabled = !authState.isLoading
            )
            if (authState.pendingGoogleAccount == null) {
                authState.error?.let {
                    Text(text = stringResource(it))
                }
            }
        }
    }

    authState.pendingGoogleAccount?.let { email ->
        GoogleLinkBottomSheet(
            email = email,
            isLoading = authState.isLoading,
            error = authState.error,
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