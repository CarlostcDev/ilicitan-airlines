package com.carlostcdev.ilicitanairlines.data.remote.dto.response

import com.carlostcdev.ilicitanairlines.model.Airport
import kotlinx.serialization.Serializable

@Serializable
data class GlobalFlightDestinationResponse(
    val airport: Airport,
    val cheapestPrice: Double
)
