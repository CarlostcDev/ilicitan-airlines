package com.carlostcdev.ilicitanairlines.ui.components.others

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    width: Dp = AppDimensions.bw1,
    color: Color = Palette.silverGray,
    backgroundColor: Color = Palette.white,
    content: (@Composable RowScope.() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.p8),
        contentAlignment = Alignment.Center
    ) {
        HorizontalDivider(
            thickness = width,
            color = color
        )
        if (content != null) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .wrapContentSize(unbounded = true)
                    .background(backgroundColor)
                    .padding(horizontal = AppSpacing.p12),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                verticalAlignment = Alignment.CenterVertically,
                content = content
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
                Separator {
                    Text(text = "O continúa con")
                }
                Separator {
                    Icon(
                        painter = painterResource(R.drawable.ic_aircraft),
                        contentDescription = null,
                        tint = Palette.primary,
                        modifier = Modifier.size(AppDimensions.ic18)
                    )
                    Text(text = "Información del vuelo")
                }
                Text(text = "Text 3")
            }
        }
    }
}