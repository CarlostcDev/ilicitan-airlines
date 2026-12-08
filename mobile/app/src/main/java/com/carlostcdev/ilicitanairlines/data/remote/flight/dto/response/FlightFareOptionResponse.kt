package com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class FlightFareOptionResponse(
    val id: Long,
    val fareCode: String,
    val cabinClassCode: String,
    val cabinClassName: String,
    val availableSeats: Int,
    val basePrice: Double,
    val totalBasePrice: Double,
    val currency: String,
    val baggageAllowance: Double,
    val refundable: Boolean,
    val changeable: Boolean
)