package com.carlostcdev.ilicitanairlines.ui.enums

import androidx.compose.ui.graphics.Color
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

enum class StatusSnackbarType(val color: Color) {
    SUCCESS(Palette.success),
    WARN(Palette.warn),
    ERROR(Palette.error)
}