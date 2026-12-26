package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.util.serializers.BigDecimalSerializer
import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateTimeSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.time.LocalDateTime

@Serializable
data class ReservationCheckoutResponse(
    val reservationId: Long,
    val bookingReference: String,
    val status: ReservationStatus,
    @Serializable(with = BigDecimalSerializer::class)
    val totalAmount: BigDecimal,
    @Serializable(with = LocalDateTimeSerializer::class)
    val checkoutExpiresAtUtc: LocalDateTime
)