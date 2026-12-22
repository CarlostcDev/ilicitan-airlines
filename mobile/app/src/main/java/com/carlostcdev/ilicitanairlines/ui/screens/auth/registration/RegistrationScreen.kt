package com.carlostcdev.ilicitanairlines.ui.screens.auth.registration

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.AppTextButton
import com.carlostcdev.ilicitanairlines.ui.components.GoogleButton
import com.carlostcdev.ilicitanairlines.ui.components.GoogleLinkBottomSheet
import com.carlostcdev.ilicitanairlines.ui.components.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.TextField
import com.carlostcdev.ilicitanairlines.ui.screens.auth.AuthViewModel
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.launch

@Composable
fun RegistrationScreen(
    onLogin: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    viewModel: RegistrationViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current ?: return
    val scope = rememberCoroutineScope()

    if (authState.isLoading && authState.pendingGoogleAccount == null) {
        LoadingOverlay(message = stringResource(R.string.sign_in))
        return
    }

    if(authState.pendingRegistrationEmail != null) {
        authState.pendingRegistrationEmail?.let { email ->
            Dialog(
                onDismissRequest = {
                    if (!authState.isBusy) authViewModel.resetRegistration()
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Palette.white, AppShapes.b20)
                        .padding(AppSpacing.p20),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_mail),
                        contentDescription = null,
                        tint = Palette.primary,
                        modifier = Modifier.size(AppDimensions.ic40)
                    )
                    Text(
                        text = "Verifica tu correo electrónico",
                        fontSize = AppTextSizes.t20,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Introduce el código de 6 dígitos que hemos enviado a $email",
                        textAlign = TextAlign.Center,
                        fontSize = AppTextSizes.t14
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = null,
            modifier = Modifier.clickable(
                enabled = !authState.isBusy,
                onClick = onClose
            )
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
                text = stringResource(R.string.register),
                fontSize = AppTextSizes.t28,
                fontWeight = FontWeight.SemiBold
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                TextField(
                    state = state.firstName,
                    title = stringResource(R.string.first_name),
                    placeholder = stringResource(R.string.enter_first_name),
                    errorMsg = state.firstNameError?.let { stringResource(it) }.orEmpty(),
                    writable = !authState.isBusy,
                    action = KeyboardOptions(
                        keyboardType = KeyboardType.PersonName,
                        imeAction = ImeAction.Next
                    )
                )
                TextField(
                    state = state.lastName,
                    title = stringResource(R.string.last_name),
                    placeholder = stringResource(R.string.enter_last_name),
                    errorMsg = state.lastNameError?.let { stringResource(it) }.orEmpty(),
                    writable = !authState.isBusy,
                    action = KeyboardOptions(
                        keyboardType = KeyboardType.PersonName,
                        capitalization = KeyboardCapitalization.Words,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Next
                    )
                )
                TextField(
                    state = state.email,
                    title = stringResource(R.string.email_adress),
                    placeholder = stringResource(R.string.enter_email_adress),
                    errorMsg = state.emailError?.let { stringResource(it) }.orEmpty(),
                    writable = !authState.isBusy,
                    action = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Next
                    )
                )
                TextField(
                    password = state.password,
                    title = stringResource(R.string.password),
                    placeholder = stringResource(R.string.enter_password),
                    errorMsg = state.passwordError?.let { stringResource(it) }.orEmpty(),
                    writable = !authState.isBusy,
                    imeAction = ImeAction.Done
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides AppSpacing.p0) {
                        Checkbox(
                            checked = state.accepted,
                            onCheckedChange = viewModel::onChangeAccepted,
                            colors = CheckboxDefaults.colors(
                                checkedColor = Palette.primary,
                                uncheckedColor = if (state.acceptError != null) Palette.error else Palette.primary,
                                checkmarkColor = Palette.white
                            )
                        )
                    }
                    Text(
                        text = AnnotatedString.fromHtml(
                            htmlString = stringResource(R.string.accept_terms),
                            linkStyles = TextLinkStyles(
                                style = SpanStyle(
                                    color = Palette.primary,
                                    textDecoration = TextDecoration.Underline
                                )
                            )
                        ),
                        fontSize = AppTextSizes.t12
                    )
                }
                state.acceptError?.let {
                    Text(
                        text = stringResource(it),
                        color = Palette.error
                    )
                }
            }
            AppButton(
                label = stringResource(R.string.register),
                onClick = {
                    if (viewModel.validate()) {
                        authViewModel.requestEmailVerification(
                            email = state.email.text.toString()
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
                    text = "¿Tienes una cuenta?",
                    fontSize = AppTextSizes.t12
                )
                AppTextButton(
                    text = stringResource(R.string.login),
                    onClick = onLogin
                )
            }
            Separator {
                Text(
                    text = stringResource(R.string.or),
                    color = Palette.darkGray
                )
            }
            GoogleButton(
                text = "Continuar con Google",
                onClick = {
                    scope.launch {
                        authViewModel.loginWithGoogle(activity)
                    }
                },
                enabled = !authState.isBusy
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
            onForgotPassword = {},
            onClearError = authViewModel::clearError
        )
    }
}