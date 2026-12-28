package com.carlostcdev.ilicitanairlines.ui.enums

import androidx.compose.ui.graphics.Color
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

enum class StatusTextType(val color: Color) {
    SUCCESS(Palette.success),
    WARN(Palette.warn),
    ALERT(Palette.error);

    companion object {
        fun fromStatus(status: String): StatusTextType = when (status) {
            "SCHEDULED" -> SUCCESS
            "DELAYED" -> WARN
            "CANCELLED" -> ALERT
            else -> WARN
        }
    }
}