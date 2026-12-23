package com.carlostcdev.ilicitanairlines.model.enums

import kotlinx.serialization.Serializable

@Serializable
enum class BaggageType {
    PERSONAL_ITEM,
    CABIN,
    CHECKED
}