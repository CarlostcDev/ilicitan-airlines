package com.carlostcdev.ilicitanairlines.ui.screens.booking.payment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.model.enums.PaymentStatus
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.containers.FareSummaryCard
import com.carlostcdev.ilicitanairlines.ui.components.containers.StatusText
import com.carlostcdev.ilicitanairlines.ui.components.others.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.enums.StatusTextType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.notifyRequestError
import com.stripe.android.paymentelement.EmbeddedPaymentElement
import com.stripe.android.paymentelement.rememberEmbeddedPaymentElement
import com.stripe.android.paymentsheet.CreateIntentResult
import com.stripe.android.paymentsheet.PaymentSheet

@Composable
fun PaymentScreen(
    booking: BookingUiState,
    viewModel: PaymentViewModel = hiltViewModel(),
    onExit: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val reservation = state.reservation
    val contactEmail = booking.confirmedPassengers.firstOrNull { it.passengerNumber == 1 }?.email
    val isBookingUnavailable = reservation == null && !state.hasAttempt &&
            !state.isRecovering && !state.recoveryFailed && !booking.isBookingCompleted
    val isProcessing = state.payment?.paymentStatus == PaymentStatus.PROCESSING

    LaunchedEffect(booking.isBookingCompleted, state.isRecovering, state.recoveryFailed, state.reservationStatus) {
        if (booking.isBookingCompleted && !state.isLoading && !state.recoveryFailed &&
            !state.hasAttempt && state.reservationStatus == RequestStatus.Idle) {
            viewModel.createReservation(booking)
        }
    }

    LaunchedEffect(state.error, state.recoveryFailed, state.isConfirming) {
        if (!state.isConfirming) {
            val error = state.error ?: if (state.recoveryFailed) R.string.payment_storage_error else null
            error?.let { notifyRequestError(it) }
        }
    }

    LaunchedEffect(state.reservationStatus) {
        val error = state.reservationStatus as? RequestStatus.Error
        if (error != null && state.error == null) notifyRequestError(error)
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

    val element = if (reservation != null && state.isPersisted && !state.isPaymentFinished && !isProcessing) {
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

            rememberEmbeddedPaymentElement(builder)
        }
    } else null

    val selectedPaymentOption = element?.paymentOption?.collectAsStateWithLifecycle()?.value

    var configuration by remember(element) {
        mutableStateOf<EmbeddedPaymentElement.ConfigureResult?>(null)
    }
    var retry by remember(element) { mutableIntStateOf(0) }

    val merchantName = stringResource(R.string.app_name)

    LaunchedEffect(element, reservation?.reservationId, retry, merchantName) {
        if (element == null || reservation == null) return@LaunchedEffect

        configuration = null

        configuration = element.configure(
            intentConfiguration = PaymentSheet.IntentConfiguration(
                mode = PaymentSheet.IntentConfiguration.Mode.Payment(
                    amount = reservation.totalAmount.movePointRight(2).longValueExact(),
                    currency = "EUR",
                    captureMethod = PaymentSheet.IntentConfiguration.CaptureMethod.Automatic
                )
            ),
            configuration = EmbeddedPaymentElement.Configuration.Builder(merchantName)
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
                    PaymentSheet.BillingDetails(email = contactEmail)
                )
                .build()
        )

        if (configuration is EmbeddedPaymentElement.ConfigureResult.Failed) {
            notifyRequestError(R.string.payment_element_error)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            val flights = listOfNotNull(
                booking.outboundFlight?.let { FlightType.OUTBOUND to it },
                booking.inboundFlight?.takeIf { booking.isRoundTrip }?.let { FlightType.INBOUND to it }
            )

            flights.forEach { [flightType, flight] ->
                val isReturn = flightType == FlightType.INBOUND
                val title = stringResource(if (isReturn) R.string.inbound else R.string.outbound)

                booking.confirmedPassengers.forEach { passenger ->
                    key(flightType, passenger.passengerNumber) {
                        val baggages = booking.baggages[flightType][passenger.passengerNumber].orEmpty().toList()
                        val seat = booking.seats[flightType][passenger.passengerNumber]

                        FareSummaryCard(
                            icon = if (isReturn) R.drawable.ic_flight_land else R.drawable.ic_flight_takeoff,
                            title = if (booking.totalPassengers > 1) "$title · ${passenger.firstName}" else title,
                            originIataCode = flight.originCode,
                            originCity = flight.originCity,
                            destinationIataCode = flight.destinationCode,
                            destinationCity = flight.destinationCity,
                            duration = stringResource(R.string.flight_time, flight.timeHour, flight.timeMinuts),
                            departureDate = flight.departureDate,
                            arrivalTimeOrigin = flight.departureTime,
                            arrivalTimeDestination = flight.arrivalTime,
                            baseFare = flight.price,
                            baggagesSelected = baggages,
                            seatSelected = seat,
                            seatPrice = seat?.price ?: 0.0
                        )
                    }
                }
            }

            when {
                state.recoveryFailed -> {
                    AppButton(
                        label = stringResource(R.string.retry),
                        onClick = viewModel::recoverCheckout
                    )
                }

                isBookingUnavailable -> {
                    AppButton(
                        label = stringResource(R.string.payment_back_reservations),
                        onClick = onExit
                    )
                }

                reservation == null -> {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = Palette.primary
                        )
                    } else {
                        AppButton(
                            label = stringResource(R.string.retry),
                            onClick = {
                                if (state.hasAttempt) viewModel.retryReservation()
                                else viewModel.createReservation(booking)
                            }
                        )
                    }
                }

                state.isPaymentFinished -> {
                    StatusText(
                        text = stringResource(
                            if (state.isPaymentConfirmed) R.string.payment_confirmed
                            else R.string.payment_not_completed
                        ),
                        status = if (state.isPaymentConfirmed) StatusTextType.SUCCESS else StatusTextType.ALERT
                    )
                    Text(
                        text = stringResource(
                            if (state.isPaymentConfirmed) R.string.payment_confirmed_description
                            else R.string.payment_not_completed_description
                        ),
                        fontSize = AppTextSizes.t16,
                        color = Palette.black
                    )
                }

                !state.isPersisted -> {
                    AppButton(
                        label = stringResource(R.string.retry),
                        enabled = !state.isLoading,
                        onClick = viewModel::retrySaveCheckout
                    )
                }

                isProcessing -> {
                    StatusText(
                        text = stringResource(R.string.payment_processing),
                        status = StatusTextType.WARN
                    )
                }

                else -> {
                    Text(
                        text = stringResource(R.string.payment_methods),
                        fontSize = AppTextSizes.t20,
                        fontWeight = FontWeight.Bold,
                        color = Palette.black
                    )

                    when (configuration) {
                        is EmbeddedPaymentElement.ConfigureResult.Succeeded -> {
                            element?.Content()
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

            if (reservation != null && state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Palette.primary
                )
            }
        }

        if (reservation != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(AppDimensions.shadow)
                    .background(Palette.white)
                    .padding(AppSpacing.p12),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.payment_total),
                        fontSize = AppTextSizes.t20,
                        fontWeight = FontWeight.Bold,
                        color = Palette.black
                    )
                    Text(
                        text = stringResource(R.string.price, reservation.totalAmount),
                        fontSize = AppTextSizes.t24,
                        fontWeight = FontWeight.Bold,
                        color = Palette.black
                    )
                }

                when {
                    state.isPaymentFinished -> {
                        AppButton(
                            label = stringResource(R.string.payment_back_reservations),
                            enabled = !state.isLoading,
                            onClick = { viewModel.finishCheckout(onExit) }
                        )
                    }

                    isProcessing -> {
                        AppButton(
                            label = stringResource(R.string.payment_check_status),
                            enabled = !state.isLoading,
                            onClick = { viewModel.refreshPaymentStatus() }
                        )
                    }

                    else -> {
                        AppButton(
                            label = stringResource(
                                R.string.payment_pay,
                                stringResource(R.string.price, reservation.totalAmount)
                            ),
                            enabled = element != null &&
                                    configuration is EmbeddedPaymentElement.ConfigureResult.Succeeded &&
                                    selectedPaymentOption != null &&
                                    state.canPay,
                            onClick = {
                                if (element != null && viewModel.beginConfirmation()) {
                                    try {
                                        element.confirm()
                                    } catch (_: IllegalStateException) {
                                        viewModel.onPaymentFailed()
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}