package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.BaggageType
import com.carlostcdev.ilicitanairlines.util.serializers.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class BookedBaggageResponse(
    val baggageOptionId: Long,
    val name: String,
    val type: BaggageType,
    val quantity: Int,
    @Serializable(with = BigDecimalSerializer::class)
    val weight: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val unitPrice: BigDecimal
)
