package com.carlostcdev.ilicitanairlines.ui.components.fields.enums

import androidx.compose.ui.graphics.Color
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

enum class FieldStateType(val textColor: Color, val iconColor: Color = textColor) {
    DEFAULT(Palette.lightGray, Palette.darkGray),
    ACTIVE(Palette.primary),
    ERROR(Palette.error);

    val isError: Boolean get() = this == ERROR
    val isActive: Boolean get() = this == ACTIVE
    val isDefault: Boolean get() = this == DEFAULT
}