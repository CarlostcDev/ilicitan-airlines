package com.carlostcdev.ilicitanairlines.ui.screens.booking.payment

import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.PaymentStatusResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCheckoutResponse
import com.carlostcdev.ilicitanairlines.model.enums.PaymentStatus
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

data class PaymentUiState(
    val email: TextFieldState = TextFieldState(),
    val phone: TextFieldState = TextFieldState(),
    @StringRes val emailError: Int? = null,
    @StringRes val phoneError: Int? = null,
    @StringRes val error: Int? = null,
    val reservationStatus: RequestStatus<ReservationCheckoutResponse> = RequestStatus.Idle,
    val paymentStatus: RequestStatus<PaymentStatusResponse> = RequestStatus.Idle,
    val lastPayment: PaymentStatusResponse? = null,
    val hasAttempt: Boolean = false,
    val hasCheckoutStarted: Boolean = false,
    val isPersisted: Boolean = false,
    val isRecovering: Boolean = false,
    val recoveryFailed: Boolean = false,
    val isSaving: Boolean = false,
    val isConfirming: Boolean = false,
    val awaitingConfirmation: Boolean = false,
    val isCheckingPayment: Boolean = false,
    val isFinishing: Boolean = false
) {
    val reservation get() = reservationStatus.dataOrNull()
    val payment get() = paymentStatus.dataOrNull() ?: lastPayment

    val isLoading: Boolean get() = isRecovering || isSaving ||
            reservationStatus == RequestStatus.Loading ||
            isConfirming || isCheckingPayment || isFinishing

    val isPaymentConfirmed: Boolean get() = payment?.paymentStatus == PaymentStatus.COMPLETED &&
            payment?.reservationStatus in setOf(ReservationStatus.CONFIRMED, ReservationStatus.COMPLETED)

    val isPaymentFinished: Boolean get() = isPaymentConfirmed || payment?.paymentStatus in setOf(
        PaymentStatus.FAILED,
        PaymentStatus.CANCELLED,
        PaymentStatus.REFUNDED
    )

    val canPay: Boolean get() = reservation != null && isPersisted && !isLoading &&
            !isPaymentFinished && !awaitingConfirmation &&
            (payment == null || payment?.paymentStatus == PaymentStatus.PENDING)

    val isPending: Boolean get() = hasAttempt || isRecovering || recoveryFailed
}
