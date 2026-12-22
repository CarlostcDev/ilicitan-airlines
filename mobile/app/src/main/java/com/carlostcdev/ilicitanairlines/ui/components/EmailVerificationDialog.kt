package com.carlostcdev.ilicitanairlines.ui.components

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun EmailVerificationDialog(
    email: String,
    code: TextFieldState,
    resendAvailableAt: Long,
    isLoading: Boolean,
    onConfirm: () -> Unit,
    onResend: () -> Unit,
    onDismiss: () -> Unit,
    errorMsg: String = ""
) {
    var remainingSeconds by remember(resendAvailableAt) {
        mutableLongStateOf(
            ((resendAvailableAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L) + 999L) / 1000L
        )
    }

    LaunchedEffect(resendAvailableAt) {
        while (remainingSeconds > 0) {
            delay(250L.milliseconds)
            remainingSeconds = ((resendAvailableAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L) + 999L) / 1000L
        }
    }

    Dialog(
        onDismissRequest = {
            if (!isLoading) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isLoading,
            dismissOnClickOutside = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Palette.white, AppShapes.b20)
                .verticalScroll(rememberScrollState())
                .padding(AppSpacing.p20),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Text(
                text = stringResource(R.string.email_verification_title),
                fontSize = AppTextSizes.t20,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.email_verification_description, email),
                fontSize = AppTextSizes.t14,
                textAlign = TextAlign.Center
            )
            OtpTextField(
                state = code,
                isError = errorMsg.isNotBlank(),
                enabled = !isLoading,
                autoFocus = true
            )
            if (errorMsg.isNotBlank()) {
                Text(
                    text = errorMsg,
                    color = Palette.error,
                    fontSize = AppTextSizes.t12,
                    textAlign = TextAlign.Center
                )
            }
            AppButton(
                label = stringResource(R.string.verify_email),
                onClick = onConfirm,
                enabled = !isLoading
            )
            if (remainingSeconds > 0) {
                Text(
                    text = stringResource(R.string.resend_verification_code_in, remainingSeconds),
                    fontSize = AppTextSizes.t12,
                    color = Palette.darkGray
                )
            } else if (!isLoading) {
                AppTextButton(
                    text = stringResource(R.string.resend_verification_code),
                    onClick = onResend
                )
            }
            if (!isLoading) {
                AppTextButton(
                    text = stringResource(R.string.cancel_verification),
                    onClick = onDismiss
                )
            }
        }
    }
}