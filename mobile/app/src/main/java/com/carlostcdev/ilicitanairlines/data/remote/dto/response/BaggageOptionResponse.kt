package com.carlostcdev.ilicitanairlines.data.remote.dto.response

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

@Serializable
enum class BaggageType {
    PERSONAL_ITEM,
    CABIN,
    CHECKED
}