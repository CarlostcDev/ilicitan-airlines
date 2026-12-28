package com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class FlightFareOptionResponse(
    val id: Long,
    val cabinClassCode: String,
    val cabinClassName: String,
    val availableSeats: Int,
    val basePrice: Double,
    val totalBasePrice: Double,
    val baggageAllowance: Double,
    val commercialFares: List<CommercialFareOptionResponse>
)