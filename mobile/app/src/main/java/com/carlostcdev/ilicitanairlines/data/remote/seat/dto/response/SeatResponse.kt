package com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeatResponse(
    @SerialName("seatId")
    val id: Long,
    val number: Int,
    val letter: Char,
    val value: String,
    val price: Double,
    val available: Boolean
)