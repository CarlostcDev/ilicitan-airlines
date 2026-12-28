package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class ReservationPassengerResponse(
    val id: Long,
    val passengerNumber: Int,
    val firstName: String,
    val lastName: String
)
