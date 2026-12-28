package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class ReservationAccessRequest(
    val bookingReference: String,
    val passengerName: String
)
