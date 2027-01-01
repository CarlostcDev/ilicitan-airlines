package com.carlostcdev.ilicitanairlines.ui.components.fields

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
            fontSize = AppTextSizes.t20,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
        ) {
            NumberIconButton(
                label = label,
                description = R.string.remove_item,
                icon = R.drawable.ic_minus,
                enabled = value > minValue,
                onClick = onDecrement
            )
            Text(
                text = value.toString(),
                modifier = Modifier.width(AppDimensions.s8 * maxValue.toString().length),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            NumberIconButton(
                label = label,
                description = R.string.add_item,
                icon = R.drawable.ic_plus,
                enabled = value < maxValue,
                onClick = onIncrement
            )
        }
    }
}

@Composable
private fun NumberIconButton(
    label: String,
    @StringRes description: Int,
    @DrawableRes icon: Int,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(
            painter = painterResource(icon),
            contentDescription = stringResource(description, label),
            modifier = Modifier
                .size(AppDimensions.ic28)
                .clip(CircleShape)
                .background(if (enabled) Palette.primary else Palette.lightGray)
                .padding(AppSpacing.p2),
            tint = if (enabled) Palette.white else Palette.gray
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL)
@Composable
private fun NumberFieldPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p20),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
        ) {
            NumberField("Adultos", 1, 1, 10, {}, {})
            NumberField("Niños", 10, 0, 100, {}, {})
            NumberField("Bebés", 100, 0, 1000, {}, {})
            NumberField("Pasajeros", 1000, 0, 10000, {}, {})
        }
    }
}