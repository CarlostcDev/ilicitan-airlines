package com.carlostcdev.ilicitanairlines.model.enums

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R
import kotlinx.serialization.Serializable

@Serializable
enum class CommercialFareType(@param:StringRes val title: Int) {
    BASIC(R.string.fare_basic),
    FLEX(R.string.fare_flex),
    PLUS(R.string.fare_plus)
}
