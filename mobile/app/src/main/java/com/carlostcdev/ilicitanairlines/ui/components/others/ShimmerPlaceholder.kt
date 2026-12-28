package com.carlostcdev.ilicitanairlines.ui.components.others

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun ShimmerPlaceholder(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "Shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing)
        ),
        label = "ShimmerProgress"
    )

    Box(
        modifier = modifier.drawBehind {
            val gradientWidth = size.width * 0.5f
            val startX = -gradientWidth + progress * (size.width + gradientWidth)

            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Palette.lightGray,
                        Palette.white,
                        Palette.lightGray
                    ),
                    start = Offset(startX, 0f),
                    end = Offset(startX + gradientWidth, size.height)
                )
            )
        }
    )
}