package com.carlostcdev.ilicitanairlines.ui.screens.auth.login

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppTextButton
import com.carlostcdev.ilicitanairlines.ui.components.others.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.components.fields.PasswordTextField
import com.carlostcdev.ilicitanairlines.ui.screens.auth.AuthViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.auth.components.GoogleButton
import com.carlostcdev.ilicitanairlines.ui.screens.auth.components.GoogleLinkBottomSheet
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onRegister: () -> Unit,
    onClose: () -> Unit,
    onForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    viewModel: LoginViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current ?: return
    val scope = rememberCoroutineScope()

    if (authState.isLoading && authState.pendingGoogleAccount == null) {
        LoadingOverlay(message = stringResource(R.string.logging_in))
        return
    }

    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.p20, vertical = AppSpacing.p48),
        contentAlignment = Alignment.BottomStart
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = null,
            modifier = Modifier.clickable(
                enabled = !authState.isBusy,
                onClick = onClose
            ).size(AppDimensions.ic30),
            tint = Palette.lightBlack
        )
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
                AppTextField(
                    state = state.email,
                    title = stringResource(R.string.email_adress),
                    placeholder = stringResource(R.string.enter_email_adress),
                    errorMsg = state.emailError?.let { stringResource(it) }.orEmpty(),
                    writable = !authState.isBusy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )
                PasswordTextField(
                    password = state.password,
                    title = stringResource(R.string.password),
                    placeholder = stringResource(R.string.enter_password),
                    errorMsg = state.passwordError?.let { stringResource(it) }.orEmpty(),
                    writable = !authState.isBusy
                )
                AppTextButton(
                    text = stringResource(R.string.forgot_password),
                    onClick = onForgotPassword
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
                enabled = !authState.isBusy
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                modifier = Modifier.padding(top = AppSpacing.p12)
            ) {
                Text(
                    text = stringResource(R.string.dont_have_account),
                    fontSize = AppTextSizes.t12
                )
                AppTextButton(
                    text = stringResource(R.string.register),
                    onClick = onRegister
                )
            }
            Separator {
                Text(
                    text = stringResource(R.string.or),
                    color = Palette.darkGray
                )
            }
            GoogleButton(
                text = stringResource(R.string.continue_google),
                onClick = {
                    scope.launch {
                        authViewModel.loginWithGoogle(activity)
                    }
                },
                enabled = !authState.isBusy
            )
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