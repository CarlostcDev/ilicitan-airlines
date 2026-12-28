package com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class SeatMapResponse(
    val minRow: Int,
    val maxRow: Int,
    val maxColumn: Char,
    val seats: List<SeatResponse>
) {
    val price: Double get() = seats.firstOrNull { it.available }?.price ?: seats.firstOrNull()?.price ?: 0.0
}