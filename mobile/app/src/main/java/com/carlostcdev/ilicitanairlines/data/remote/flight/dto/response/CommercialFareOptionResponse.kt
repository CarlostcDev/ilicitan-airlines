package com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.CommercialFareType
import kotlinx.serialization.Serializable

@Serializable
data class CommercialFareOptionResponse(
    val id: Long,
    val code: CommercialFareType,
    val surcharge: Double,
    val price: Double,
    val totalPrice: Double,
    val refundable: Boolean,
    val changeable: Boolean,
    val starlink: Boolean,
    val freeSeatSelection: Boolean,
    val freeMeal: Boolean
)
