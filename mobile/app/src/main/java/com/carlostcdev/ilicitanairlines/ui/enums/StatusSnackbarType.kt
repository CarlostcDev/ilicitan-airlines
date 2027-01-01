package com.carlostcdev.ilicitanairlines.ui.enums

import androidx.compose.ui.graphics.Color
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

enum class StatusSnackbarType(
    val backgroundColor: Color,
    val contentColor: Color
) {
    SUCCESS(Palette.success, Palette.white),
    WARN(Palette.warn, Palette.white),
    ERROR(Palette.error, Palette.white)
}