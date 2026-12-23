package com.carlostcdev.ilicitanairlines.data.remote.baggage.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.BaggageType
import kotlinx.serialization.Serializable

@Serializable
data class BaggageOptionResponse(
    val id: Long,
    val name: String,
    val type: BaggageType,
    val weight: Double,
    val length: Int,
    val width: Int,
    val height: Int,
    val price: Double
)