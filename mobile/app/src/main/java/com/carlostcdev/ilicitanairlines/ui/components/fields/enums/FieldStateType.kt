package com.carlostcdev.ilicitanairlines.ui.components.fields.enums

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

enum class FieldStateType(
    val containerColor: Color,
    val textColor: Color,
    val placeholderColor: Color,
    val labelColor: Color,
    val borderColor: Color,
    val iconColor: Color,
    val supportingTextColor: Color = labelColor,
    val cursorColor: Color = labelColor
) {
    DEFAULT(
        containerColor = Palette.lightGray,
        textColor = Palette.lightBlack,
        placeholderColor = Palette.darkGray,
        labelColor = Palette.darkGray,
        borderColor = Palette.transparent,
        iconColor = Palette.darkGray
    ),
    INACTIVE(
        containerColor = Palette.white,
        textColor = Palette.silverGray,
        placeholderColor = Palette.silverGray,
        labelColor = Palette.silverGray,
        borderColor = Palette.lightGray,
        iconColor = Palette.silverGray
    ),
    INACTIVE_WITH_VALUE(
        containerColor = Palette.lightGray,
        textColor = Palette.transparentPrimary,
        placeholderColor = Palette.transparentPrimary,
        labelColor = Palette.transparentPrimary,
        borderColor = Palette.transparentPrimary,
        iconColor = Palette.transparentPrimary
    ),
    ACTIVE(
        containerColor = Palette.white,
        textColor = Palette.lightBlack,
        placeholderColor = Palette.lightBlack,
        labelColor = Palette.primary,
        borderColor = Palette.primary,
        iconColor = Palette.primary
    ),
    ERROR(
        containerColor = Palette.white,
        textColor = Palette.lightBlack,
        placeholderColor = Palette.darkGray,
        labelColor = Palette.error,
        borderColor = Palette.error,
        iconColor = Palette.error,
        supportingTextColor = Palette.error,
        cursorColor = Palette.error
    );

    val isError: Boolean get() = this == ERROR
    val isActive: Boolean get() = this == ACTIVE
    val isDefault: Boolean get() = this == DEFAULT
    val isInactive: Boolean get() = this == INACTIVE || this == INACTIVE_WITH_VALUE

    @Composable
    fun toOutlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = containerColor,
        unfocusedContainerColor = containerColor,
        disabledContainerColor = containerColor,
        errorContainerColor = containerColor,
        focusedTextColor = textColor,
        unfocusedTextColor = textColor,
        disabledTextColor = textColor,
        errorTextColor = textColor,
        focusedPlaceholderColor = placeholderColor,
        unfocusedPlaceholderColor = placeholderColor,
        disabledPlaceholderColor = placeholderColor,
        errorPlaceholderColor = placeholderColor,
        focusedLabelColor = labelColor,
        unfocusedLabelColor = labelColor,
        disabledLabelColor = labelColor,
        errorLabelColor = labelColor,
        focusedSupportingTextColor = supportingTextColor,
        unfocusedSupportingTextColor = supportingTextColor,
        disabledSupportingTextColor = supportingTextColor,
        errorSupportingTextColor = supportingTextColor,
        focusedBorderColor = borderColor,
        unfocusedBorderColor = borderColor,
        disabledBorderColor = borderColor,
        errorBorderColor = borderColor,
        cursorColor = cursorColor,
        errorCursorColor = cursorColor
    )
}