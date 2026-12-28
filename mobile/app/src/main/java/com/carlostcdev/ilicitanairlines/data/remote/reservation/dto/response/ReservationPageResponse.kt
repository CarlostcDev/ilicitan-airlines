package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class ReservationPageResponse(
    val reservations: List<ReservationSummaryResponse>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)
