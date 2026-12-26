package com.carlostcdev.ilicitanairlines.model.enums

import kotlinx.serialization.Serializable

@Serializable
enum class PaymentStatus {
    PENDING,
    PROCESSING,
    AUTHORIZED,
    COMPLETED,
    FAILED,
    CANCELLED,
    REFUNDED
}