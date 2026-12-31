package com.carlostcdev.ilicitanairlines.ui.screens.auth.resetpassword

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.local.useraccount.UserAccountState
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.others.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.components.fields.PasswordTextField
import com.carlostcdev.ilicitanairlines.ui.enums.ResetPasswordMode
import com.carlostcdev.ilicitanairlines.ui.screens.auth.AuthViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.auth.components.EmailVerificationDialog
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun ResetPasswordScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    viewModel: ResetPasswordViewModel = hiltViewModel()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val userState by authViewModel.userAccountState.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val user = (userState as? UserAccountState.Success)?.user
    val writable = !state.isLoading && state.pendingResetEmail == null

    val mode = state.completedMode ?: when {
        state.pendingResetEmail != null || !authState.isLogged -> ResetPasswordMode.REQUEST
        user == null -> null
        user.hasPassword -> ResetPasswordMode.CHANGE
        else -> ResetPasswordMode.SET
    }

    BackHandler(enabled = state.isLoading && state.pendingResetEmail == null) {}

    if (state.isLoading && state.pendingResetEmail == null) {
        LoadingOverlay(message = stringResource(R.string.processing_password))
        return
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.p20)
                .padding(top = AppSpacing.p96, bottom = AppSpacing.p20),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_ilicitan_airlines_banner_color),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .padding(bottom = AppSpacing.p48)
                )

                if (mode == null) {
                    when (userState) {
                        UserAccountState.Error, UserAccountState.NetworkError -> {
                            Text(
                                text = stringResource(
                                    if (userState == UserAccountState.NetworkError) R.string.auth_network_error
                                    else R.string.auth_error
                                ),
                                textAlign = TextAlign.Center
                            )
                            AppButton(
                                label = stringResource(R.string.retry),
                                onClick = authViewModel::refreshUserAccount
                            )
                        }

                        else -> CircularProgressIndicator(color = Palette.primary)
                    }
                } else {
                    val title = stringResource(
                        when (mode) {
                            ResetPasswordMode.CHANGE -> R.string.change_password
                            ResetPasswordMode.SET -> R.string.set_password
                            ResetPasswordMode.REQUEST -> R.string.reset_password
                        }
                    )

                    val onSubmit: () -> Unit = {
                        viewModel.submit(mode, activity)
                    }

                    Text(
                        text = title,
                        fontSize = AppTextSizes.t28,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    if (state.completedMode != null) {
                        Text(
                            text = stringResource(R.string.auth_password_updated),
                            fontSize = AppTextSizes.t14,
                            textAlign = TextAlign.Center,
                            color = Palette.darkGray
                        )
                        AppButton(
                            label = stringResource(R.string.reset_password_done),
                            onClick = onClose
                        )
                    } else {
                        Text(
                            text = stringResource(
                                when (mode) {
                                    ResetPasswordMode.CHANGE -> R.string.change_password_description
                                    ResetPasswordMode.SET -> R.string.set_password_description
                                    ResetPasswordMode.REQUEST -> R.string.reset_password_description
                                }
                            ),
                            fontSize = AppTextSizes.t14,
                            textAlign = TextAlign.Center,
                            color = Palette.darkGray
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                        ) {
                            if (mode == ResetPasswordMode.REQUEST) {
                                AppTextField(
                                    state = state.email,
                                    title = stringResource(R.string.email_adress),
                                    placeholder = stringResource(R.string.enter_email_adress),
                                    errorMsg = state.emailError?.let { stringResource(it) }.orEmpty(),
                                    writable = writable,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        autoCorrectEnabled = false,
                                        imeAction = ImeAction.Next
                                    )
                                )
                            }

                            if (mode == ResetPasswordMode.CHANGE) {
                                PasswordTextField(
                                    password = state.currentPassword,
                                    title = stringResource(R.string.current_password),
                                    placeholder = stringResource(R.string.enter_current_password),
                                    errorMsg = state.currentPasswordError?.let { stringResource(it) }.orEmpty(),
                                    writable = true,
                                    imeAction = ImeAction.Next
                                )
                            }

                            PasswordTextField(
                                password = state.newPassword,
                                title = stringResource(R.string.new_password),
                                placeholder = stringResource(R.string.enter_new_password),
                                errorMsg = state.newPasswordError?.let { stringResource(it) }.orEmpty(),
                                writable = writable,
                                imeAction = ImeAction.Done
                            )
                        }

                        AppButton(
                            label = if (mode == ResetPasswordMode.REQUEST) stringResource(R.string.send_reset_code) else title,
                            onClick = onSubmit,
                            enabled = writable
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = onClose,
            enabled = writable,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p48)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.reset_password_done),
                modifier = Modifier.size(AppDimensions.ic30),
                tint = Palette.lightBlack
            )
        }
    }

    state.pendingResetEmail?.let { email ->
        EmailVerificationDialog(
            email = email,
            code = state.verificationCode,
            resendAvailableAt = state.verificationResendAvailableAt,
            isLoading = state.isLoading,
            errorMsg = (state.verificationCodeError ?: state.verificationError)?.let { stringResource(it) }.orEmpty(),
            onConfirm = viewModel::confirmPasswordReset,
            onResend = viewModel::resendPasswordReset,
            onDismiss = viewModel::cancelPasswordReset
        )
    }
}