package com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class SeatMapResponse(
    val cabinClass: CabinClassResponse,
    val seats: List<SeatResponse>
)
