package com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class SeatResponse(
    val id: Long,
    val number: Int,
    val letter: Char,
    val value: String
)