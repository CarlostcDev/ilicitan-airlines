package com.carlostcdev.ilicitanairlines.ui.components.others

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun Separator(
    modifier: Modifier = Modifier,
    style: SeparatorStyle = SeparatorStyle.SOLID,
    thickness: Dp = AppDimensions.bw1,
    color: Color = Palette.silverGray,
    backgroundColor: Color = Palette.white,
    dashLength: Dp = AppSpacing.p8,
    gap: Dp = AppSpacing.p4,
    content: (@Composable RowScope.() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .padding(vertical = AppSpacing.p8),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(thickness)
        ) {
            val strokeWidth = thickness.toPx()
            val centerY = size.height / 2f
            val radius = strokeWidth / 2f
            val spacing = strokeWidth + gap.toPx()

            when (style) {
                SeparatorStyle.SOLID -> drawLine(
                    color = color,
                    start = Offset(0f, centerY),
                    end = Offset(size.width, centerY),
                    strokeWidth = strokeWidth
                )
                SeparatorStyle.DOTTED -> {
                    var x = radius
                    while (x <= size.width - radius) {
                        drawCircle(
                            color = color,
                            radius = radius,
                            center = Offset(x, centerY)
                        )
                        x += spacing
                    }
                }
                SeparatorStyle.DASHED -> drawLine(
                    color = color,
                    start = Offset(0f, centerY),
                    end = Offset(size.width, centerY),
                    strokeWidth = strokeWidth,
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(dashLength.toPx(), gap.toPx())
                    )
                )
            }
        }
        content?.let {
            Row(
                modifier = Modifier
                    .background(backgroundColor)
                    .padding(horizontal = AppSpacing.p12),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                verticalAlignment = Alignment.CenterVertically,
                content = it
            )
        }
    }
}

enum class SeparatorStyle {
    SOLID,
    DOTTED,
    DASHED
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
                Text("Solid")
                Separator()
                Text("Dotted")
                Separator(style = SeparatorStyle.DOTTED)
                Text("Dashed")
                Separator(style = SeparatorStyle.DASHED)
                Separator(style = SeparatorStyle.DOTTED) {
                    Text("O continúa con")
                }
                Separator(style = SeparatorStyle.DASHED) {
                    Icon(
                        painter = painterResource(R.drawable.ic_aircraft),
                        contentDescription = null,
                        tint = Palette.primary,
                        modifier = Modifier.size(AppDimensions.ic18)
                    )
                    Text("Información del vuelo")
                }
            }
        }
    }
}