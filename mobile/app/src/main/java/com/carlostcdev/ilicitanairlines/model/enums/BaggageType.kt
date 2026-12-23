package com.carlostcdev.ilicitanairlines.model.enums

import androidx.annotation.DrawableRes
import com.carlostcdev.ilicitanairlines.R
import kotlinx.serialization.Serializable

@Serializable
enum class BaggageType(@param:DrawableRes val icon: Int) {
    PERSONAL_ITEM(R.drawable.ic_baggage_personal_item),
    CABIN(R.drawable.ic_baggage_cabin),
    CHECKED(R.drawable.ic_baggage_checked)
}