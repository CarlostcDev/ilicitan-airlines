package com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class SeatResponse(
    val flightSeatId: Long,
    val number: Int,
    val letter: Char,
    val cabinClass: String
) {
    val value get(): String = "$number$letter"
}