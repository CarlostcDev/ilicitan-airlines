package com.carlostcdev.ilicitanairlines.ui.screens.auth.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleLinkBottomSheet(
    email: String,
    isLoading: Boolean,
    @StringRes error: Int?,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    onForgotPassword: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val password = remember(email) { TextFieldState() }
    var passwordVisible by remember(email) { mutableStateOf(false) }

    LaunchedEffect(password, error) {
        if (error != null) {
            snapshotFlow { password.text }.drop(1).first()
            onClearError()
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            if (!isLoading) onDismiss()
        },
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        containerColor = Palette.white,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.p24)
                .padding(bottom = AppSpacing.p24),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Text(
                text = stringResource(R.string.google_link_title),
                fontSize = AppTextSizes.t24,
                fontWeight = FontWeight.Bold,
                color = Palette.black
            )
            Text(
                text = email,
                fontSize = AppTextSizes.t14,
                fontWeight = FontWeight.SemiBold,
                color = Palette.primary
            )
            Text(
                text = stringResource(R.string.google_link_description),
                fontSize = AppTextSizes.t14,
                color = Palette.darkGray
            )
            OutlinedSecureTextField(
                state = password,
                label = { Text(text = stringResource(R.string.password)) },
                enabled = !isLoading,
                textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    autoCorrectEnabled = false
                ),
                onKeyboardAction = {
                    if (password.text.isNotBlank() && !isLoading) onConfirm(password.text.toString())
                },
                trailingIcon = {
                    IconButton(
                        onClick = { passwordVisible = !passwordVisible },
                        enabled = !isLoading
                    ) {
                        Icon(
                            painter = painterResource(if (passwordVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                            contentDescription = stringResource(if (passwordVisible) R.string.hide_password else R.string.show_password)
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            error?.let {
                Text(
                    text = stringResource(it),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = AppTextSizes.t14
                )
            }
            AppButton(
                label = stringResource(R.string.google_link_confirm),
                onClick = { onConfirm(password.text.toString()) },
                enabled = password.text.isNotBlank() && !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(
                onClick = onForgotPassword,
                enabled = !isLoading,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = stringResource(R.string.forgot_password),
                    color = Palette.primary
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun GoogleLinkBottomSheetPreview() {
    IlicitanAirlinesTheme {
        GoogleLinkBottomSheet(
            email = "user@mail.com",
            isLoading = false,
            error = null,
            onConfirm = {},
            onDismiss = {},
            onForgotPassword = {},
            onClearError = {}
        )
    }
}