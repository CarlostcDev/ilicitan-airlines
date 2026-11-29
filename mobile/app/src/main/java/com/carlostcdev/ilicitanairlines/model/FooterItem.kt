package com.carlostcdev.ilicitanairlines.model

import androidx.annotation.DrawableRes
import androidx.navigation3.runtime.NavKey

data class FooterItem(
    val key: NavKey,
    val label: String,
    @DrawableRes val icon: Int
)