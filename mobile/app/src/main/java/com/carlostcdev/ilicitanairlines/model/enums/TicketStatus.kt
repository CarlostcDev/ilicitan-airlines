package com.carlostcdev.ilicitanairlines.model.enums

import kotlinx.serialization.Serializable

@Serializable
enum class TicketStatus {
    PENDING,
    CONFIRMED,
    CHECKED_IN,
    BOARDED,
    CANCELLED
}
