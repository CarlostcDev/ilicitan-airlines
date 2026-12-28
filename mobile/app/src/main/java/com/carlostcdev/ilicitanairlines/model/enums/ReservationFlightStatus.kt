package com.carlostcdev.ilicitanairlines.model.enums

import kotlinx.serialization.Serializable

@Serializable
enum class ReservationFlightStatus {
    CONFIRMED,
    PENDING,
    CANCELLED,
    COMPLETED
}
