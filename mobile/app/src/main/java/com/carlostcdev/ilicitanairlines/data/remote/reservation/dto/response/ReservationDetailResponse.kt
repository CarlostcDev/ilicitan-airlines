package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.RefundResponse
import com.carlostcdev.ilicitanairlines.model.enums.PaymentStatus
import kotlinx.serialization.Serializable

@Serializable
data class ReservationDetailResponse(
    val reservation: ReservationSummaryResponse,
    val paymentStatus: PaymentStatus? = null,
    val cancellable: Boolean,
    val passengers: List<ReservationPassengerResponse>,
    val tickets: List<TicketResponse>,
    val refund: RefundResponse? = null
)
