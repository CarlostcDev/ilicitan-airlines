package com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.PaymentMethod
import com.carlostcdev.ilicitanairlines.model.enums.PaymentStatus
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.util.serializers.BigDecimalSerializer
import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateTimeSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.time.LocalDateTime

@Serializable
data class PaymentStatusResponse(
    val paymentId: Long,
    val reservationId: Long,
    val bookingReference: String,
    val reservationStatus: ReservationStatus,
    val paymentStatus: PaymentStatus,
    val method: PaymentMethod? = null,
    @Serializable(with = BigDecimalSerializer::class)
    val amount: BigDecimal,
    @Serializable(with = LocalDateTimeSerializer::class)
    val checkoutExpiresAtUtc: LocalDateTime,
    @Serializable(with = LocalDateTimeSerializer::class)
    val paidAtUtc: LocalDateTime? = null
)