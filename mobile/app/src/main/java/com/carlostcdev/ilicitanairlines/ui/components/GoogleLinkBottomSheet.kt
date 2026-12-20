package com.carlostcdev.ilicitanairlines.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleLinkBottomSheet(
    email: String,
    isLoading: Boolean,
    @StringRes error: Int?,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    onForgotPassword: (() -> Unit)?,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var password by remember(email) { mutableStateOf("") }
    var passwordVisible by remember(email) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = {
            if (!isLoading) onDismiss()
        },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    if (error != null) onClearError()
                },
                label = { Text(text = stringResource(R.string.password)) },
                singleLine = true,
                enabled = !isLoading,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (password.isNotBlank() && !isLoading) onConfirm(password)
                    }
                ),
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
                onClick = { onConfirm(password) },
                enabled = password.isNotBlank() && !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            onForgotPassword?.let {
                TextButton(
                    onClick = it,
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
}