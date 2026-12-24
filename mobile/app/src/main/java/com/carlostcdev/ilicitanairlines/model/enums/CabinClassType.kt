package com.carlostcdev.ilicitanairlines.model.enums

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R

enum class CabinClassType(
    val index: Int,
    @StringRes val title: Int
) {
    ECONOMY(0, R.string.cabin_economy),
    PREMIUM(1, R.string.cabin_premium),
    BUSINESS(2, R.string.cabin_business),
    FIRST(3, R.string.cabin_first);

    companion object {
        fun fromCode(code: String): CabinClassType? = entries.firstOrNull { it.name.equals(code, ignoreCase = true) }
    }
}