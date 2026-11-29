package com.carlostcdev.ilicitanairlines.model

import androidx.annotation.DrawableRes

data class FooterItem(
    val route: String,
    val label: String,
    @DrawableRes val icon: Int
)
