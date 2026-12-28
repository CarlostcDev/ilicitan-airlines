package com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.RefundStatus
import com.carlostcdev.ilicitanairlines.util.serializers.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class RefundResponse(
    val id: Long,
    @Serializable(with = BigDecimalSerializer::class)
    val amount: BigDecimal,
    val status: RefundStatus
)
