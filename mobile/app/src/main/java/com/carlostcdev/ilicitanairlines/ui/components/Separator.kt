package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun Separator(
    modifier: Modifier = Modifier.padding(vertical = AppSpacing.p8),
    width: Dp = AppDimensions.secondaryBorderWidth,
    color: Color = Palette.silverGray
) {
    HorizontalDivider(
        thickness = width,
        color = color,
        modifier = modifier
    )
}