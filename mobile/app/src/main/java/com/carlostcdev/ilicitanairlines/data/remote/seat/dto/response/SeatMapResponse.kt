package com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class SeatMapResponse(
    val price: Double,
    val minRow: Int,
    val maxRow: Int,
    val maxColumn: Char,
    val seats: List<SeatResponse>
)