package com.carlostcdev.ilicitanairlines.ui.components.fields.enums

import androidx.compose.ui.graphics.Color
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

enum class FieldStateType(val stateColor: Color, val iconColor: Color = stateColor) {
    DEFAULT(Palette.lightGray, Palette.darkGray),
    INACTIVE(Palette.lightGray, Palette.transparentPrimary),
    ACTIVE(Palette.primary),
    ERROR(Palette.error);

    val isError: Boolean get() = this == ERROR
    val isActive: Boolean get() = this == ACTIVE
    val isDefault: Boolean get() = this == DEFAULT
}