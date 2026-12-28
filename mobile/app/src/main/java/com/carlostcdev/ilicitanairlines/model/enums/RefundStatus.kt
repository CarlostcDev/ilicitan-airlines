package com.carlostcdev.ilicitanairlines.model.enums

import kotlinx.serialization.Serializable

@Serializable
enum class RefundStatus {
    PENDING,
    SUCCEEDED,
    FAILED,
    SIMULATED
}
