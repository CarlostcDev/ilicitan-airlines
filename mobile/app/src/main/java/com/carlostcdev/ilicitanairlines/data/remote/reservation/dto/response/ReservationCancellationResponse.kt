package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.RefundResponse
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import kotlinx.serialization.Serializable

@Serializable
data class ReservationCancellationResponse(
    val reservationId: Long,
    val status: ReservationStatus,
    val refund: RefundResponse? = null
)
