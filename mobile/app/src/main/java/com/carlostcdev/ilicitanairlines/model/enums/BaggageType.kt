package com.carlostcdev.ilicitanairlines.model.enums

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R
import kotlinx.serialization.Serializable

@Serializable
enum class BaggageType(
    @param:DrawableRes val icon: Int,
    @param:StringRes val title: Int,
    @param:StringRes val location: Int
) {
    PERSONAL_ITEM(R.drawable.ic_baggage_personal_item, R.string.baggage_backpack, R.string.baggage_under_seat),
    CABIN(R.drawable.ic_baggage_cabin, R.string.baggage_cabin, R.string.baggage_overhead),
    CHECKED(R.drawable.ic_baggage_checked, R.string.baggage_checked, R.string.baggage_hold)
}
