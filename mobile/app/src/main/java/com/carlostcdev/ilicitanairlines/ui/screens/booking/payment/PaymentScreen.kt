package com.carlostcdev.ilicitanairlines.ui.screens.booking.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.model.enums.PaymentStatus
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.StatusText
import com.carlostcdev.ilicitanairlines.ui.components.TextField
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.enums.StatusTextType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.notifyRequestError
import com.stripe.android.paymentelement.EmbeddedPaymentElement
import com.stripe.android.paymentelement.rememberEmbeddedPaymentElement
import com.stripe.android.paymentsheet.CreateIntentResult
import com.stripe.android.paymentsheet.PaymentSheet
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun PaymentScreen(
    booking: BookingUiState,
    user: UserAccountResponse?,
    viewModel: PaymentViewModel,
    onExit: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val reservation = state.reservation
    val isBookingUnavailable = reservation == null && !state.hasAttempt && !state.isRecovering && !state.recoveryFailed && !booking.isBookingCompleted

    LaunchedEffect(user?.id, state.hasAttempt, state.isRecovering) {
        if (!state.isRecovering) viewModel.initializeContact(user)
    }

    LaunchedEffect(state.error, state.recoveryFailed, state.isConfirming) {
        if (!state.isConfirming) {
            val error = state.error ?: if (state.recoveryFailed) R.string.payment_storage_error else null
            error?.let { notifyRequestError(it) }
        }
    }

    LaunchedEffect(state.reservationStatus) {
        val error = state.reservationStatus as? RequestStatus.Error
        if (error != null && error.messageRes != state.error) notifyRequestError(error)
    }

    LaunchedEffect(state.paymentStatus, state.isCheckingPayment) {
        val error = state.paymentStatus as? RequestStatus.Error
        if (!state.isCheckingPayment && error != null && error.messageRes != state.error) {
            notifyRequestError(error)
        }
    }

    LaunchedEffect(isBookingUnavailable) {
        if (isBookingUnavailable) notifyRequestError(R.string.payment_booking_unavailable)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (state.hasCheckoutStarted && !state.isPaymentFinished && !state.isConfirming) {
            viewModel.refreshPaymentStatus()
        }
    }

    if (state.isRecovering) {
        LoadingOverlay(message = stringResource(R.string.payment_recovering))
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(AppSpacing.p16),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
    ) {
        when {
            state.recoveryFailed -> {
                AppButton(
                    label = stringResource(R.string.retry),
                    onClick = viewModel::recoverCheckout
                )
            }

            isBookingUnavailable -> {
                AppButton(
                    label = stringResource(R.string.payment_back_home),
                    onClick = onExit
                )
            }

            reservation == null -> {
                Text(
                    text = stringResource(R.string.payment_contact),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.Bold,
                    color = Palette.black
                )
                TextField(
                    state = state.email,
                    title = stringResource(R.string.email_adress),
                    placeholder = stringResource(R.string.enter_email_adress),
                    errorMsg = state.emailError?.let { stringResource(it) }.orEmpty(),
                    writable = !state.hasAttempt && !state.isLoading,
                    action = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )
                TextField(
                    state = state.phone,
                    title = stringResource(R.string.payment_phone),
                    placeholder = stringResource(R.string.payment_phone_placeholder),
                    errorMsg = state.phoneError?.let { stringResource(it) }.orEmpty(),
                    writable = !state.hasAttempt && !state.isLoading,
                    action = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    )
                )
                AppButton(
                    label = stringResource(if (state.hasAttempt) R.string.retry else R.string.next),
                    enabled = !state.isLoading,
                    onClick = {
                        if (state.hasAttempt) viewModel.retryReservation()
                        else viewModel.createReservation(booking)
                    }
                )

                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = Palette.primary
                    )
                }
            }

            else -> {
                val expiration = reservation.checkoutExpiresAtUtc.atOffset(ZoneOffset.UTC)
                    .atZoneSameInstant(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))

                Column(
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    Text(
                        text = stringResource(R.string.payment_booking_reference, reservation.bookingReference),
                        fontSize = AppTextSizes.t16,
                        fontWeight = FontWeight.Bold,
                        color = Palette.black
                    )
                    Text(
                        text = stringResource(R.string.payment_expires_at, expiration),
                        fontSize = AppTextSizes.t14,
                        color = Palette.blackGray
                    )

                    val status = when {
                        state.isPaymentConfirmed -> R.string.payment_confirmed to StatusTextType.SUCCESS
                        state.isPaymentFinished -> R.string.payment_not_completed to StatusTextType.ALERT
                        state.awaitingConfirmation || state.payment?.paymentStatus == PaymentStatus.PROCESSING ->
                            R.string.payment_processing to StatusTextType.WARN
                        else -> R.string.payment_pending to StatusTextType.WARN
                    }

                    StatusText(
                        text = stringResource(status.first),
                        status = status.second
                    )
                }

                Separator()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.payment_total),
                        fontSize = AppTextSizes.t18,
                        fontWeight = FontWeight.Bold,
                        color = Palette.black
                    )
                    Text(
                        text = stringResource(R.string.price, reservation.totalAmount),
                        fontSize = AppTextSizes.t24,
                        fontWeight = FontWeight.Bold,
                        color = Palette.primary
                    )
                }

                Separator()

                when {
                    state.isPaymentFinished -> {
                        Text(
                            text = stringResource(
                                if (state.isPaymentConfirmed) R.string.payment_confirmed_description
                                else R.string.payment_not_completed_description
                            ),
                            fontSize = AppTextSizes.t16,
                            color = Palette.black
                        )
                        AppButton(
                            label = stringResource(R.string.payment_back_home),
                            enabled = !state.isLoading,
                            onClick = { viewModel.finishCheckout(onExit) }
                        )
                    }

                    !state.isPersisted -> {
                        AppButton(
                            label = stringResource(R.string.retry),
                            enabled = !state.isLoading,
                            onClick = viewModel::retrySaveCheckout
                        )
                    }

                    else -> {
                        if (state.payment?.paymentStatus != PaymentStatus.PROCESSING) {
                            Text(
                                text = stringResource(R.string.payment_methods),
                                fontSize = AppTextSizes.t20,
                                fontWeight = FontWeight.Bold,
                                color = Palette.black
                            )

                            val publishableKey = stringResource(R.string.stripe_publishable_key)

                            if (!publishableKey.startsWith("pk_test_") || publishableKey == "pk_test_REEMPLAZAR") {
                                LaunchedEffect(publishableKey) {
                                    notifyRequestError(R.string.payment_configuration_error)
                                }
                            } else {
                                key(reservation.reservationId) {
                                    val fallback = stringResource(R.string.payment_confirmation_error)
                                    val builder = remember(viewModel, fallback) {
                                        EmbeddedPaymentElement.Builder(
                                            createIntentCallback = { _ ->
                                                when (val result = viewModel.createPaymentIntent()) {
                                                    is RequestStatus.Success -> CreateIntentResult.Success(
                                                        clientSecret = result.data.clientSecret
                                                    )
                                                    else -> CreateIntentResult.Failure(
                                                        cause = IllegalStateException(fallback),
                                                        displayMessage = fallback
                                                    )
                                                }
                                            },
                                            resultCallback = { result ->
                                                when (result) {
                                                    is EmbeddedPaymentElement.Result.Completed -> viewModel.onPaymentCompleted()
                                                    is EmbeddedPaymentElement.Result.Failed -> viewModel.onPaymentFailed()
                                                    is EmbeddedPaymentElement.Result.Canceled -> viewModel.onPaymentCanceled()
                                                }
                                            }
                                        )
                                    }

                                    val element = rememberEmbeddedPaymentElement(builder)
                                    val selected by element.paymentOption.collectAsStateWithLifecycle()
                                    var configuration by remember(element) {
                                        mutableStateOf<EmbeddedPaymentElement.ConfigureResult?>(null)
                                    }
                                    var retry by remember(element) { mutableIntStateOf(0) }

                                    LaunchedEffect(element, retry) {
                                        configuration = null

                                        configuration = element.configure(
                                            intentConfiguration = PaymentSheet.IntentConfiguration(
                                                mode = PaymentSheet.IntentConfiguration.Mode.Payment(
                                                    amount = reservation.totalAmount.movePointRight(2).longValueExact(),
                                                    currency = "EUR",
                                                    captureMethod = PaymentSheet.IntentConfiguration.CaptureMethod.Automatic
                                                )
                                            ),
                                            configuration = EmbeddedPaymentElement.Configuration.Builder(
                                                "Ilicitan Airlines"
                                            )
                                                .googlePay(
                                                    PaymentSheet.GooglePayConfiguration(
                                                        environment = PaymentSheet.GooglePayConfiguration.Environment.Test,
                                                        countryCode = "ES",
                                                        currencyCode = "EUR"
                                                    )
                                                )
                                                .allowsDelayedPaymentMethods(true)
                                                .appearance(
                                                    PaymentSheet.Appearance.Builder()
                                                        .themeMode(PaymentSheet.ThemeMode.AlwaysLight)
                                                        .colorsLight(
                                                            PaymentSheet.Colors.Builder.light()
                                                                .primary(Palette.primary)
                                                                .build()
                                                        )
                                                        .shapes(
                                                            PaymentSheet.Shapes(
                                                                cornerRadiusDp = 5f,
                                                                borderStrokeWidthDp = 1f
                                                            )
                                                        )
                                                        .build()
                                                )
                                                .defaultBillingDetails(
                                                    PaymentSheet.BillingDetails(
                                                        email = state.email.text.toString().trim().ifBlank { null },
                                                        phone = state.phone.text.toString().trim().ifBlank { null }
                                                    )
                                                )
                                                .build()
                                        )

                                        if (configuration is EmbeddedPaymentElement.ConfigureResult.Failed) {
                                            notifyRequestError(R.string.payment_element_error)
                                        }
                                    }

                                    when (configuration) {
                                        is EmbeddedPaymentElement.ConfigureResult.Succeeded -> {
                                            element.Content()

                                            AppButton(
                                                label = stringResource(
                                                    R.string.payment_pay,
                                                    stringResource(R.string.price, reservation.totalAmount)
                                                ),
                                                enabled = selected != null && state.canPay,
                                                onClick = {
                                                    if (viewModel.beginConfirmation()) {
                                                        try {
                                                            element.confirm()
                                                        } catch (_: IllegalStateException) {
                                                            viewModel.onPaymentFailed()
                                                        }
                                                    }
                                                }
                                            )
                                        }

                                        is EmbeddedPaymentElement.ConfigureResult.Failed -> {
                                            AppButton(
                                                label = stringResource(R.string.retry),
                                                enabled = !state.isLoading,
                                                onClick = { retry++ }
                                            )
                                        }

                                        null -> {
                                            CircularProgressIndicator(
                                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                                color = Palette.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = stringResource(R.string.payment_test_description),
                            fontSize = AppTextSizes.t14,
                            color = Palette.blackGray
                        )

                        AppButton(
                            label = stringResource(R.string.payment_check_status),
                            onClick = { viewModel.refreshPaymentStatus() },
                            enabled = !state.isLoading,
                            buttonType = AppButtonType.SECONDARY
                        )

                        TextButton(
                            onClick = onExit,
                            enabled = !state.isLoading,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(text = stringResource(R.string.payment_back_home))
                        }

                        if (!state.hasCheckoutStarted) {
                            TextButton(
                                onClick = { viewModel.discardCheckout(onExit) },
                                enabled = !state.isLoading,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = stringResource(R.string.payment_discard),
                                    color = Palette.error
                                )
                            }
                        }
                    }
                }

                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = Palette.primary
                    )
                }
            }
        }
    }
}