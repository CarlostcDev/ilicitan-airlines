package com.carlostcdev.ilicitanairlines.model

import com.carlostcdev.ilicitanairlines.ui.enums.CabinClassType

data class CabinClass(
    val name: String,
    val type: CabinClassType,
    val price: Double
)
