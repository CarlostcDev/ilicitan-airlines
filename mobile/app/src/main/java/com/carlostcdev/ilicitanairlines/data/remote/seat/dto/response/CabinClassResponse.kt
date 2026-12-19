package com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response

import com.carlostcdev.ilicitanairlines.ui.enums.CabinClassType
import kotlinx.serialization.Serializable

@Serializable
data class CabinClassResponse(
    val name: String,
    val type: CabinClassType,
    val price: Double
)
