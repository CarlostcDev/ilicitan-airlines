package com.carlostcdev.ilicitanairlines.ui.components.fields

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun NumberField(
    label: String,
    value: Int,
    minValue: Int,
    maxValue: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = AppTextSizes.t20
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_minus),
                contentDescription = stringResource(R.string.remove_item, label),
                modifier = Modifier
                    .size(AppDimensions.ic24)
                    .clip(CircleShape)
                    .background(if (value > minValue) Palette.primary else Palette.lightGray)
                    .clickable(
                        enabled = value > minValue,
                        onClick = onDecrement
                    )
                    .padding(AppSpacing.p2),
                tint = if (value > minValue) Palette.white else Palette.gray
            )
            Text(
                text = value.toString(),
                modifier = Modifier.width(AppDimensions.s8),
                textAlign = TextAlign.Center
            )
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = stringResource(R.string.add_item, label),
                modifier = Modifier
                    .size(AppDimensions.ic24)
                    .clip(CircleShape)
                    .background(if (value < maxValue) Palette.primary else Palette.lightGray)
                    .clickable(
                        enabled = value < maxValue,
                        onClick = onIncrement
                    )
                    .padding(AppSpacing.p2),
                tint = if (value < maxValue) Palette.white else Palette.gray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NumberFieldPreview() {
    IlicitanAirlinesTheme {
        NumberField(
            label = "Adulto",
            value = 3,
            minValue = 1,
            maxValue = 8,
            onIncrement = {},
            onDecrement = {},
            modifier = Modifier.padding(AppSpacing.p20)
        )
    }
}