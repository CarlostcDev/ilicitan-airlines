package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun Separator(
    modifier: Modifier = Modifier,
    width: Dp = AppDimensions.bw1,
    color: Color = Palette.silverGray,
    label: String = ""
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.p8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            thickness = width,
            color = color,
            modifier = Modifier.weight(1f)
        )
        if (label.isNotBlank()) {
            Text(
                text = label,
                fontSize = AppTextSizes.t14,
                color = Palette.darkGray,
                modifier = Modifier.padding(horizontal = AppSpacing.p12)
            )
            HorizontalDivider(
                thickness = width,
                color = color,
                modifier = Modifier.weight(1f)
            )
        }
    }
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
                Text(text = "Text 1")
                Separator()
                Text(text = "Text 2")
                Separator(label = "O continúa con")
                Text(text = "Text 3")
            }
        }
    }
}