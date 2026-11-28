package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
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

@Preview(showBackground = true)
@Composable
private fun SeparatorPreview() {
    IlicitanAirlinesTheme {
        Card(
            modifier = Modifier.padding(AppSpacing.p12),
            shape = AppShapes.b20,
            colors = CardDefaults.cardColors(containerColor = Palette.white),
            elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
        ) {
            Column(
                modifier = Modifier
                    .background(Palette.white)
                    .padding(AppSpacing.p12)
            ) {
                Text(
                    text = "Text 1"
                )
                Separator()
                Text(
                    text = "Text 2"
                )
            }
        }
    }
}