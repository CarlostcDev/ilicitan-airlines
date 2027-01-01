package com.carlostcdev.ilicitanairlines.ui.components.fields

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun SelectorField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    style: SelectorFieldStyle = SelectorFieldStyle.PRIMARY,
    title: String = "",
    placeholder: String = title,
    errorMsg: String = "",
    enabled: Boolean = true,
    @DrawableRes leftIcon: Int? = null,
    content: @Composable (onDismiss: () -> Unit) -> Unit
) {
    when (style) {
        SelectorFieldStyle.PRIMARY -> {
            AppTextField(
                state = state,
                placeholder = placeholder,
                modifier = modifier,
                title = title,
                errorMsg = errorMsg,
                leftIcon = leftIcon,
                rightIcon = R.drawable.ic_arrow_down,
                writable = false,
                clickable = enabled,
                content = content
            )
        }

        SelectorFieldStyle.SECONDARY, SelectorFieldStyle.TERTIARY -> {
            val value = state.text.toString()
            var expanded by rememberSaveable(enabled) { mutableStateOf(false) }
            val interactionSource = remember { MutableInteractionSource() }
            val [focusManager, keyboard] = LocalFocusManager.current to LocalSoftwareKeyboardController.current
            val label = value.ifBlank { placeholder.ifBlank { title } }
            val onClick = {
                focusManager.clearFocus()
                keyboard?.hide()
                expanded = true
            }

            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
            ) {
                Row(
                    modifier = Modifier
                        .then(
                            if (style == SelectorFieldStyle.SECONDARY) {
                                Modifier
                                    .heightIn(min = AppDimensions.s48)
                                    .clip(AppShapes.b5)
                                    .fillMaxWidth()
                                    .background(Palette.primary)
                            } else {
                                Modifier
                                    .heightIn(min = AppDimensions.s48)
                                    .background(if (expanded) Palette.white else Palette.transparent)
                            }
                        )
                        .clickable(enabled = enabled, interactionSource = interactionSource, indication = null, role = Role.Button, onClick = onClick)
                        .padding(if (style == SelectorFieldStyle.SECONDARY) AppSpacing.p12 else AppSpacing.p0),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leftIcon != null) {
                        Icon(
                            painter = painterResource(leftIcon),
                            contentDescription = null,
                            tint = if (style == SelectorFieldStyle.SECONDARY) Palette.white else Palette.lightBlack,
                            modifier = Modifier.size(AppDimensions.ic24)
                        )
                    }

                    if (style == SelectorFieldStyle.SECONDARY) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = AppSpacing.p48),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                        ) {
                            if (title.isNotBlank() && title != label) {
                                Text(
                                    text = title,
                                    fontSize = AppTextSizes.t14,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Palette.white,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = label,
                                fontSize = AppTextSizes.t14,
                                fontWeight = if (value.isNotBlank()) FontWeight.Bold else FontWeight.Medium,
                                color = Palette.white,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = label,
                            fontSize = AppTextSizes.t12,
                            fontWeight = if (value.isNotBlank()) FontWeight.Bold else FontWeight.Medium,
                            color = Palette.lightBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_down),
                        contentDescription = null,
                        tint = if (style == SelectorFieldStyle.SECONDARY) Palette.white else Palette.lightBlack,
                        modifier = Modifier.size(AppDimensions.ic18)
                    )
                }

                if (errorMsg.isNotEmpty()) {
                    Text(
                        text = errorMsg,
                        color = Palette.error,
                        fontSize = AppTextSizes.t12,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (expanded && enabled) content { expanded = false }
        }
    }
}

enum class SelectorFieldStyle {
    PRIMARY,
    SECONDARY,
    TERTIARY
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL)
@Composable
private fun SelectorFieldPreview() {
    IlicitanAirlinesTheme {
        val roundTrip = stringResource(R.string.search_tab_round_trip)

        Column(
            modifier = Modifier.padding(AppSpacing.p20),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
        ) {
            SelectorFieldStyle.entries.forEach { style ->
                SelectorField(
                    state = remember(style, roundTrip) { TextFieldState(roundTrip) },
                    title = "Tipo de viaje",
                    style = style
                ) {}
            }

            SelectorField(
                state = remember { TextFieldState("Haruto Nakamura") },
                title = "Usar pasajero guardado",
                style = SelectorFieldStyle.SECONDARY,
                leftIcon = R.drawable.ic_user
            ) {}

            SelectorField(
                state = remember { TextFieldState() },
                title = "Pasajero",
                placeholder = "Seleccionar pasajero",
                style = SelectorFieldStyle.SECONDARY,
                leftIcon = R.drawable.ic_user,
                enabled = false
            ) {}

            SelectorField(
                state = remember { TextFieldState("1x Pasajero, Turista") },
                style = SelectorFieldStyle.TERTIARY,
                leftIcon = R.drawable.ic_user
            ) {}
        }
    }
}