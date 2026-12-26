package com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response

import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateTimeSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class PaymentCheckoutResponse(
    val paymentId: Long,
    val checkoutUrl: String,
    @Serializable(with = LocalDateTimeSerializer::class)
    val checkoutExpiresAtUtc: LocalDateTime
)