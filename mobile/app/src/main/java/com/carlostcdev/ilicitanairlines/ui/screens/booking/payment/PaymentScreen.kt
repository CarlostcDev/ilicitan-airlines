package com.carlostcdev.ilicitanairlines.ui.screens.booking.payment

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.containers.IataFlight
import com.carlostcdev.ilicitanairlines.ui.components.others.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightTime
import com.carlostcdev.ilicitanairlines.util.extensions.formatWeight
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.stripe.android.paymentelement.EmbeddedPaymentElement
import com.stripe.android.paymentelement.rememberEmbeddedPaymentElement
import com.stripe.android.paymentsheet.CreateIntentResult
import com.stripe.android.paymentsheet.PaymentSheet
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.math.BigDecimal
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun PaymentScreen(
    booking: BookingUiState,
    viewModel: PaymentViewModel = hiltViewModel(),
    onPendingExit: () -> Unit,
    onExit: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val reservation = state.reservation
    val contactEmail = booking.confirmedPassengers.firstOrNull { it.passengerNumber == 1 }?.email
    val reservationError = state.reservationStatus as? RequestStatus.Error
    val paymentError = state.paymentStatus as? RequestStatus.Error

    val isBookingUnavailable = reservation == null && !state.hasAttempt &&
            !state.isRecovering && !state.recoveryFailed && !booking.isBookingCompleted

    var expanded by rememberSaveable { mutableStateOf(false) }
    var retry by remember { mutableIntStateOf(0) }

    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "PaymentSummaryRotation"
    )

    val flights = remember(booking.outboundFlight, booking.inboundFlight, booking.isRoundTrip) {
        listOfNotNull(
            booking.outboundFlight?.let { FlightType.OUTBOUND to it },
            booking.inboundFlight?.takeIf { booking.isRoundTrip }?.let { FlightType.INBOUND to it }
        )
    }

    val baggageTotal = remember(booking.baggages, flights) {
        flights.sumOf { entry ->
            booking.baggages[entry.first].values.sumOf { baggages ->
                baggages.sumOf {
                    if (it.isIncluded) BigDecimal.ZERO else BigDecimal.valueOf(it.price)
                }
            }
        }
    }

    val seatTotal = remember(booking.seats, flights) {
        flights.sumOf { entry ->
            booking.seats[entry.first].values.sumOf {
                BigDecimal.valueOf(it?.price ?: 0.0)
            }
        }
    }

    LaunchedEffect(booking.isBookingCompleted, state.isRecovering, state.recoveryFailed, state.reservationStatus) {
        if (booking.isBookingCompleted && !state.isLoading && !state.recoveryFailed &&
            !state.hasAttempt && state.reservationStatus == RequestStatus.Idle) {
            viewModel.createReservation(booking)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (state.hasCheckoutStarted && !state.isPaymentFinished && !state.isLoading) {
            viewModel.refreshPaymentStatus()
        }
    }

    LaunchedEffect(state.isProcessing, state.isCheckingPayment, paymentError, state.isPaymentFinished) {
        if (state.isProcessing && !state.isCheckingPayment && paymentError == null && !state.isPaymentFinished) {
            delay(10000.milliseconds)
            viewModel.refreshPaymentStatus()
        }
    }

    val element = if (reservation != null && state.isPersisted && !state.isPaymentFinished && !state.isProcessing) {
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
    val merchantName = stringResource(R.string.app_name)

    var configuration by remember(element) {
        mutableStateOf<EmbeddedPaymentElement.ConfigureResult?>(null)
    }

    LaunchedEffect(element, reservation?.reservationId, retry, merchantName) {
        if (element == null || reservation == null) return@LaunchedEffect

        configuration = null

        try {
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
                viewModel.onPaymentElementError()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            viewModel.onPaymentElementError()
        }
    }

    BackHandler(enabled = state.isFullScreen || state.isLoading) {
        when {
            state.isLoading -> Unit
            state.isPaymentFinished -> viewModel.finishCheckout(onExit)
            state.isProcessing || paymentError != null -> onPendingExit()
            else -> viewModel.retryPayment(booking)
        }
    }

    val isConfiguring = element != null && configuration == null && state.error == null
    val isWaitingReservation = reservation == null && reservationError == null &&
            !state.recoveryFailed && !isBookingUnavailable

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.white)
    ) {
        when {
            state.isLoading || isWaitingReservation -> {
                LoadingOverlay(
                    message = stringResource(
                        when {
                            state.isRecovering -> R.string.payment_recovering
                            state.isConfirming -> R.string.payment_loading_confirmation
                            state.isCheckingPayment -> R.string.payment_loading_verification
                            state.isFinishing -> R.string.payment_loading_finishing
                            else -> R.string.payment_loading_reservation
                        }
                    )
                )
            }

            state.isPaymentConfirmed || state.isPaymentRefunded || state.isPaymentFailed ||
                    state.recoveryFailed || state.error != null || reservationError != null ||
                    paymentError != null || state.isProcessing || isBookingUnavailable -> {

                val success = state.isPaymentConfirmed
                val processing = state.isProcessing && paymentError == null
                val refunded = state.isPaymentRefunded
                val canRetryReservation = state.isPaymentFailed && booking.isBookingCompleted &&
                        state.payment?.reservationStatus == ReservationStatus.CANCELLED

                val accent = when {
                    success -> Palette.primary
                    processing -> Palette.secondary
                    else -> Palette.error
                }

                val title = when {
                    success -> R.string.payment_success_title
                    refunded -> R.string.payment_refunded_title
                    processing -> R.string.payment_pending_title
                    isBookingUnavailable -> R.string.payment_unavailable_title
                    reservationError != null -> R.string.payment_reservation_error_title
                    paymentError != null -> R.string.payment_verification_error_title
                    else -> R.string.payment_failure_title
                }

                val description = when {
                    success -> R.string.payment_success_description
                    refunded -> R.string.payment_refunded_description
                    processing -> R.string.payment_pending_description
                    isBookingUnavailable -> R.string.payment_booking_unavailable
                    state.recoveryFailed -> R.string.payment_storage_error
                    paymentError != null -> R.string.payment_verification_error_description
                    state.isPaymentFailed -> R.string.payment_failure_description
                    state.error != null -> state.error
                    reservationError != null -> reservationError.messageRes
                    else -> R.string.payment_confirmation_error
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(AppSpacing.p16),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            AppSpacing.p16,
                            Alignment.CenterVertically
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .size(AppDimensions.ic100)
                                .background(
                                    if (success || processing) Palette.transparentSecondary else Palette.lightGray,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(
                                    when {
                                        success -> R.drawable.ic_check
                                        processing -> R.drawable.ic_credit_card
                                        else -> R.drawable.ic_close
                                    }
                                ),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(AppDimensions.ic48)
                            )
                        }

                        Text(
                            text = stringResource(title),
                            fontSize = AppTextSizes.t24,
                            fontWeight = FontWeight.Bold,
                            color = if (success) Palette.secondaryBlack else Palette.black,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = stringResource(description ?: R.string.payment_confirmation_error),
                            fontSize = AppTextSizes.t16,
                            color = Palette.lightBlack,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = AppSpacing.p12)
                        )

                        if ((success || processing) && reservation != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Palette.transparentSecondary, AppShapes.b15)
                                    .padding(AppSpacing.p16),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                            ) {
                                Text(
                                    text = stringResource(R.string.reservation_reference),
                                    fontSize = AppTextSizes.t14,
                                    color = Palette.secondary
                                )
                                Text(
                                    text = reservation.bookingReference,
                                    fontSize = AppTextSizes.t24,
                                    fontWeight = FontWeight.Bold,
                                    color = Palette.secondaryBlack
                                )
                            }
                        }

                        if (success && state.error == R.string.payment_storage_error) {
                            Text(
                                text = stringResource(R.string.payment_storage_error),
                                fontSize = AppTextSizes.t14,
                                color = Palette.error,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    AppButton(
                        label = stringResource(
                            when {
                                success || refunded || isBookingUnavailable -> R.string.payment_back_reservations
                                processing -> R.string.home
                                state.isPaymentFailed && !canRetryReservation -> R.string.payment_back_reservations
                                else -> R.string.retry
                            }
                        ),
                        onClick = {
                            when {
                                success || refunded -> viewModel.finishCheckout(onExit)
                                processing -> onPendingExit()
                                isBookingUnavailable -> onExit()
                                state.isPaymentFailed && !canRetryReservation -> viewModel.finishCheckout(onExit)
                                else -> {
                                    if (state.error == R.string.payment_element_error) {
                                        retry++
                                    }
                                    viewModel.retryPayment(booking)
                                }
                            }
                        }
                    )
                }
            }

            isConfiguring || reservation == null || !state.isPersisted -> {
                LoadingOverlay(message = stringResource(R.string.payment_loading_methods))
            }

            else -> {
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
                        if (flights.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Palette.silverGray, AppShapes.b15)
                                    .padding(AppSpacing.p12),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                            ) {
                                flights.forEachIndexed { index, [flightType, flight] ->
                                    val isReturn = flightType == FlightType.INBOUND

                                    if (index > 0) {
                                        HorizontalDivider(color = Palette.silverGray)
                                    }

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    if (isReturn) R.string.inbound else R.string.outbound
                                                ),
                                                modifier = Modifier
                                                    .background(Palette.transparentSecondary, AppShapes.b5)
                                                    .padding(horizontal = AppSpacing.p8, vertical = AppSpacing.p4),
                                                fontSize = AppTextSizes.t14,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Palette.secondary
                                            )
                                            Text(
                                                text = flight.departureDate,
                                                fontSize = AppTextSizes.t14,
                                                fontWeight = FontWeight.Medium,
                                                color = Palette.lightBlack,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IataFlight(iataCode = flight.iataCode)
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = flight.departureDateTime.formatFlightTime(),
                                                    fontSize = AppTextSizes.t24,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Palette.black
                                                )
                                                Text(
                                                    text = stringResource(
                                                        R.string.payment_airport_origin,
                                                        flight.originCode,
                                                        flight.originCity
                                                    ),
                                                    fontSize = AppTextSizes.t14,
                                                    color = Palette.lightBlack
                                                )
                                            }

                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                                            ) {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_aircraft),
                                                    contentDescription = null,
                                                    tint = Palette.primary,
                                                    modifier = Modifier
                                                        .size(AppDimensions.ic24)
                                                        .rotate(90f)
                                                )
                                                Text(
                                                    text = stringResource(
                                                        R.string.flight_time,
                                                        flight.timeHour,
                                                        flight.timeMinuts
                                                    ),
                                                    fontSize = AppTextSizes.t12,
                                                    color = Palette.lightBlack
                                                )
                                            }

                                            Column(
                                                modifier = Modifier.weight(1f),
                                                horizontalAlignment = Alignment.End
                                            ) {
                                                Text(
                                                    text = flight.arrivalDateTime.formatFlightTime(),
                                                    fontSize = AppTextSizes.t24,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Palette.black
                                                )
                                                Text(
                                                    text = stringResource(
                                                        R.string.payment_airport_destination,
                                                        flight.destinationCity,
                                                        flight.destinationCode
                                                    ),
                                                    fontSize = AppTextSizes.t14,
                                                    color = Palette.lightBlack,
                                                    textAlign = TextAlign.End
                                                )
                                                if (flight.departureDateTime.toLocalDate() !=
                                                    flight.arrivalDateTime.toLocalDate()) {
                                                    Text(
                                                        text = flight.arrivalDate,
                                                        fontSize = AppTextSizes.t12,
                                                        fontWeight = FontWeight.Medium,
                                                        color = Palette.secondary
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    R.string.payment_fare_name,
                                                    flight.cabinClass,
                                                    stringResource(flight.commercialFare.code.title)
                                                ),
                                                modifier = Modifier.weight(1f),
                                                fontSize = AppTextSizes.t14,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Palette.secondary
                                            )
                                            Text(
                                                text = flight.aircraftModel,
                                                fontSize = AppTextSizes.t12,
                                                color = Palette.lightBlack
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Palette.transparentSecondary, AppShapes.b10)
                                    .padding(AppSpacing.p12),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.reservation_reference),
                                    fontSize = AppTextSizes.t14,
                                    color = Palette.secondary
                                )
                                Text(
                                    text = reservation.bookingReference,
                                    fontSize = AppTextSizes.t18,
                                    fontWeight = FontWeight.Bold,
                                    color = Palette.secondaryBlack
                                )
                            }
                        }

                        if (booking.confirmedPassengers.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(AppShapes.b15)
                                    .border(1.dp, Palette.silverGray, AppShapes.b15)
                                    .padding(AppSpacing.p12),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(role = Role.Button) { expanded = !expanded },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_user),
                                        contentDescription = null,
                                        tint = Palette.primary,
                                        modifier = Modifier.size(AppDimensions.ic24)
                                    )
                                    Text(
                                        text = pluralStringResource(
                                            R.plurals.baggage_passengers,
                                            booking.totalPassengers,
                                            booking.totalPassengers
                                        ),
                                        modifier = Modifier.weight(1f),
                                        fontSize = AppTextSizes.t16,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Palette.black
                                    )
                                    Text(
                                        text = stringResource(
                                            if (expanded) R.string.payment_hide_details
                                            else R.string.payment_show_details
                                        ),
                                        fontSize = AppTextSizes.t14,
                                        fontWeight = FontWeight.Medium,
                                        color = Palette.primary
                                    )
                                    Icon(
                                        painter = painterResource(R.drawable.ic_arrow_down),
                                        contentDescription = null,
                                        tint = Palette.primary,
                                        modifier = Modifier
                                            .size(AppDimensions.ic18)
                                            .rotate(rotation)
                                    )
                                }

                                AnimatedVisibility(
                                    visible = expanded,
                                    enter = expandVertically(),
                                    exit = shrinkVertically()
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                                    ) {
                                        booking.confirmedPassengers.forEach { passenger ->
                                            HorizontalDivider(color = Palette.silverGray)

                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                            ) {
                                                Text(
                                                    text = "${passenger.firstName} ${passenger.lastName}",
                                                    fontSize = AppTextSizes.t16,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Palette.black
                                                )

                                                flights.forEach { [flightType, flight] ->
                                                    val number = passenger.passengerNumber
                                                    val seat = booking.seats[flightType][number]
                                                    val baggages = booking.baggages[flightType][number].orEmpty()

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.Top,
                                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                                    ) {
                                                        Text(
                                                            text = stringResource(
                                                                R.string.payment_route,
                                                                flight.originCode,
                                                                flight.destinationCode
                                                            ),
                                                            fontSize = AppTextSizes.t14,
                                                            fontWeight = FontWeight.Medium,
                                                            color = Palette.secondary
                                                        )

                                                        Column(
                                                            modifier = Modifier.weight(1f),
                                                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                                                            ) {
                                                                Icon(
                                                                    painter = painterResource(R.drawable.ic_seat),
                                                                    contentDescription = null,
                                                                    tint = Palette.secondary,
                                                                    modifier = Modifier.size(AppDimensions.ic18)
                                                                )
                                                                Text(
                                                                    text = seat?.value ?: stringResource(R.string.payment_auto_seat),
                                                                    fontSize = AppTextSizes.t14,
                                                                    color = Palette.black
                                                                )
                                                            }

                                                            baggages.sortedBy { it.type.ordinal }.forEach { baggage ->
                                                                Text(
                                                                    text = stringResource(
                                                                        R.string.measurement_description,
                                                                        stringResource(baggage.type.title),
                                                                        baggage.weight.formatWeight()
                                                                    ),
                                                                    fontSize = AppTextSizes.t12,
                                                                    color = Palette.lightBlack
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = Palette.silverGray)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_credit_card),
                                        contentDescription = null,
                                        tint = Palette.secondary,
                                        modifier = Modifier.size(AppDimensions.ic18)
                                    )
                                    Text(
                                        text = stringResource(R.string.payment_flights),
                                        modifier = Modifier.weight(1f),
                                        fontSize = AppTextSizes.t14,
                                        color = Palette.lightBlack
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.price,
                                            flights.sumOf { BigDecimal.valueOf(it.second.totalPrice) }
                                        ),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = AppTextSizes.t14,
                                        color = Palette.black
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_cabin_class),
                                        contentDescription = null,
                                        tint = Palette.secondary,
                                        modifier = Modifier.size(AppDimensions.ic18)
                                    )
                                    Text(
                                        text = stringResource(R.string.payment_extra_baggage),
                                        modifier = Modifier.weight(1f),
                                        fontSize = AppTextSizes.t14,
                                        color = Palette.lightBlack
                                    )
                                    Text(
                                        text = if (baggageTotal.signum() == 0) stringResource(R.string.free)
                                        else stringResource(R.string.price, baggageTotal),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = AppTextSizes.t14,
                                        color = Palette.black
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_seat),
                                        contentDescription = null,
                                        tint = Palette.secondary,
                                        modifier = Modifier.size(AppDimensions.ic18)
                                    )
                                    Text(
                                        text = stringResource(R.string.seats),
                                        modifier = Modifier.weight(1f),
                                        fontSize = AppTextSizes.t14,
                                        color = Palette.lightBlack
                                    )
                                    Text(
                                        text = if (seatTotal.signum() == 0) stringResource(R.string.free)
                                        else stringResource(R.string.price, seatTotal),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = AppTextSizes.t14,
                                        color = Palette.black
                                    )
                                }
                            }
                        }

                        Text(
                            text = stringResource(R.string.payment_methods),
                            fontSize = AppTextSizes.t18,
                            fontWeight = FontWeight.Bold,
                            color = Palette.black
                        )

                        if (configuration is EmbeddedPaymentElement.ConfigureResult.Succeeded) {
                            element?.Content()
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Palette.white),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                    ) {
                        HorizontalDivider(color = Palette.silverGray)

                        Column(
                            modifier = Modifier.padding(
                                start = AppSpacing.p16,
                                end = AppSpacing.p16,
                                bottom = AppSpacing.p12
                            ),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.payment_total),
                                    fontSize = AppTextSizes.t16,
                                    fontWeight = FontWeight.Medium,
                                    color = Palette.lightBlack
                                )
                                Text(
                                    text = stringResource(R.string.price, reservation.totalAmount),
                                    fontSize = AppTextSizes.t24,
                                    fontWeight = FontWeight.Bold,
                                    color = Palette.secondaryBlack
                                )
                            }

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
}