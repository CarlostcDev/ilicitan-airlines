package com.carlostcdev.ilicitanairlines.ui.screens.booking.payment

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.PaymentStatusResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCheckoutResponse
import com.carlostcdev.ilicitanairlines.model.enums.PaymentStatus
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

data class PaymentUiState(
    @param:StringRes val error: Int? = null,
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

    val isPaymentFailed: Boolean get() = payment?.paymentStatus == PaymentStatus.FAILED ||
            payment?.paymentStatus == PaymentStatus.CANCELLED

    val isPaymentRefunded: Boolean get() = payment?.paymentStatus == PaymentStatus.REFUNDED

    val isPaymentFinished: Boolean get() = isPaymentConfirmed || isPaymentFailed || isPaymentRefunded

    val isProcessing: Boolean get() = !isPaymentFinished && (
            awaitingConfirmation ||
                    payment?.paymentStatus == PaymentStatus.PROCESSING ||
                    payment?.paymentStatus == PaymentStatus.AUTHORIZED ||
                    payment?.paymentStatus == PaymentStatus.COMPLETED
            )

    val canPay: Boolean get() = reservation != null && isPersisted && !isLoading &&
            !isPaymentFinished && !isProcessing &&
            paymentStatus !is RequestStatus.Error &&
            (payment == null || payment?.paymentStatus == PaymentStatus.PENDING)

    val isPending: Boolean get() = hasAttempt || isRecovering || recoveryFailed

    val isFullScreen: Boolean get() = isConfirming || isCheckingPayment ||
            isPaymentFinished || isProcessing || isFinishing ||
            recoveryFailed || error != null ||
            reservationStatus is RequestStatus.Error ||
            paymentStatus is RequestStatus.Error
}