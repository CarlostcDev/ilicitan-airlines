package com.carlostcdev.ilicitanairlines.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun SelectionInputBox(
    title: String,
    text: String,
    placeholder: String,
    errorMsg: String,
    isActive: Boolean,
    onClick: () -> Unit,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val hasValue = text.isNotBlank()
    val isHighlighted = enabled && (isActive || isPressed || hasValue)
    val isError = errorMsg.isNotBlank()

    val contentColor = when {
        !enabled -> Palette.darkGray
        isError -> Palette.error
        isHighlighted -> Palette.primary
        else -> Palette.darkGray
    }

    val border = when {
        enabled && (isError || isHighlighted) -> BorderStroke(
            width = if (isActive || isPressed) AppDimensions.bw2 else AppDimensions.bw1,
            color = contentColor
        )
        else -> null
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            shape = AppShapes.b5,
            color = if (enabled && (isHighlighted || isError)) Palette.white else Palette.lightGray,
            border = border,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AppDimensions.s56)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p8),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title.ifBlank { placeholder },
                        color = contentColor,
                        fontSize = if (hasValue) AppTextSizes.t14 else AppTextSizes.t16,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hasValue) {
                        Text(
                            text = text,
                            color = if (enabled) Palette.black else Palette.darkGray,
                            fontSize = AppTextSizes.t16
                        )
                    }
                }
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(AppDimensions.ic24)
                )
            }
        }
        if (isError) {
            Text(
                text = errorMsg,
                color = Palette.error,
                fontSize = AppTextSizes.t12
            )
        }
    }
}

@Composable
fun SingleDateInputBox(
    title: String,
    text: String,
    placeholder: String,
    errorMsg: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SelectionInputBox(
        title = title,
        text = text,
        placeholder = placeholder,
        errorMsg = errorMsg,
        isActive = isActive,
        onClick = onClick,
        icon = R.drawable.ic_calendar,
        modifier = modifier
    )
}