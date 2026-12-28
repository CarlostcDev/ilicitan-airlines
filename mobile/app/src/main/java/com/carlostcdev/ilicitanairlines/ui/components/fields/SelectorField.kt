package com.carlostcdev.ilicitanairlines.ui.components.fields

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.fields.enums.FieldStateType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

enum class SelectorFieldStyle(
    val shape: Shape = AppShapes.b5,
    val padding: PaddingValues = PaddingValues(AppSpacing.p8),
    val iconSize: Dp = AppDimensions.ic24,
    val fontSize: TextUnit = AppTextSizes.t16,
    val fontWeight: FontWeight = FontWeight.Normal
) {
    PRIMARY,
    SECONDARY(
        padding = PaddingValues(horizontal = AppSpacing.p16, vertical = AppSpacing.p12),
        fontWeight = FontWeight.Bold
    ),
    TERTIARY(
        shape = RoundedCornerShape(8.dp),
        iconSize = AppDimensions.ic18,
        fontSize = AppTextSizes.t14,
        fontWeight = FontWeight.SemiBold
    )
}

private val PlanePath = PathParser().parsePathString(
    "M12 1 C13 1 13.5 2.5 13.5 4 L13.5 8.5 L22 14 L22 16 " +
            "L13.5 13.5 L13.5 19 L16.5 21 L16.5 22.5 L12 21.5 " +
            "L7.5 22.5 L7.5 21 L10.5 19 L10.5 13.5 L2 16 L2 14 " +
            "L10.5 8.5 L10.5 4 C10.5 2.5 11 1 12 1 Z"
).toPath()

@Composable
fun SelectorField(
    text: String,
    modifier: Modifier = Modifier,
    style: SelectorFieldStyle = SelectorFieldStyle.PRIMARY,
    title: String = "",
    placeholder: String = title,
    errorMsg: String = "",
    enabled: Boolean = true,
    @DrawableRes leftIcon: Int? = null,
    content: @Composable (onDismiss: () -> Unit) -> Unit
) {
    if (style == SelectorFieldStyle.PRIMARY) {
        AppTextField(
            state = remember(text) { TextFieldState(text) },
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
        return
    }

    var expanded by rememberSaveable(enabled) { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    val secondary = style == SelectorFieldStyle.SECONDARY
    val active = expanded || pressed
    val hasValue = text.isNotBlank()
    val label = text.ifBlank { placeholder.ifBlank { title } }

    val fieldState = when {
        errorMsg.isNotBlank() -> FieldStateType.ERROR
        active || hasValue -> FieldStateType.ACTIVE
        else -> FieldStateType.DEFAULT
    }

    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> Palette.darkGray
            secondary -> Palette.white
            fieldState.isDefault -> Palette.dark
            else -> fieldState.textColor
        },
        animationSpec = tween(160)
    )
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(180)
    )

    val background = when {
        secondary -> Modifier.fillMaxWidth().flightBackground(enabled, active, fieldState)
        active && fieldState.isActive -> Modifier.background(Palette.lightGray)
        else -> Modifier
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = AppDimensions.s48)
                .clickable(enabled = enabled, interactionSource = interactionSource, indication = null, role = Role.Button) {
                    focusManager.clearFocus()
                    keyboard?.hide()
                    expanded = true
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .clip(style.shape)
                    .then(background)
                    .padding(style.padding),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leftIcon != null) {
                    Icon(
                        painter = painterResource(leftIcon),
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(style.iconSize)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = secondary)
                        .padding(end = if (secondary) 64.dp else 0.dp),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    if (secondary && title.isNotBlank() && title != label) {
                        Text(
                            text = title,
                            fontSize = AppTextSizes.t14,
                            fontWeight = FontWeight.SemiBold,
                            color = if (enabled) Palette.lightGray else Palette.darkGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = label,
                        fontSize = style.fontSize,
                        fontWeight = if (hasValue) style.fontWeight else FontWeight.Medium,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    painter = painterResource(R.drawable.ic_arrow_down),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier
                        .size(AppDimensions.ic18)
                        .graphicsLayer { rotationZ = rotation }
                )
            }
        }
        if (fieldState.isError) {
            Text(
                text = errorMsg,
                color = fieldState.textColor,
                fontSize = AppTextSizes.t12
            )
        }
    }
    if (expanded && enabled) content { expanded = false }
}

@Composable
private fun Modifier.flightBackground(
    enabled: Boolean,
    active: Boolean,
    fieldState: FieldStateType
): Modifier {
    val background by animateColorAsState(
        targetValue = when {
            !enabled -> Palette.lightGray
            active -> Palette.darkBlack
            else -> Palette.primary
        },
        animationSpec = tween(160)
    )
    val accent by animateColorAsState(
        targetValue = when {
            !enabled -> Palette.silverGray
            fieldState.isError -> fieldState.iconColor
            else -> Palette.secondary
        },
        animationSpec = tween(160)
    )
    val progress by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(280)
    )

    return drawWithCache {
        val width = size.width
        val height = size.height
        val planeScale = 26.dp.toPx() / 24f
        val planeColor = if (enabled) Palette.tertiary else Palette.darkGray
        val planeX = width - 70.dp.toPx()
        val planeY = height / 2f
        val horizontalOffset = 6.dp.toPx()
        val verticalOffset = 4.dp.toPx()
        val curve = Path().apply {
            moveTo(width - 112.dp.toPx(), height)
            cubicTo(planeX, height * 0.8f, width - 68.dp.toPx(), height * 0.18f, width - 42.dp.toPx(), 0f)
            lineTo(width + horizontalOffset, 0f)
            lineTo(width + horizontalOffset, height)
            close()
        }
        onDrawBehind {
            val offset = horizontalOffset * progress
            drawRect(background)
            withTransform({ translate(-offset, 0f) }) { drawPath(curve, accent) }
            withTransform({
                translate(planeX + offset, planeY - verticalOffset * progress)
                rotate(38.0f, pivot = Offset.Zero)
                scale(planeScale, planeScale, pivot = Offset.Zero)
                translate(-13f, -12f)
            }) { drawPath(PlanePath, planeColor) }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL, widthDp = 390)
@Composable
private fun SelectorFieldPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p20),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
        ) {
            SelectorFieldStyle.entries.forEach { style ->
                SelectorField(
                    text = stringResource(R.string.search_tab_round_trip),
                    title = "Tipo de viaje",
                    style = style
                ) {}
            }

            SelectorField(
                text = "Carlos Tormo",
                title = "Usar pasajero guardado",
                style = SelectorFieldStyle.SECONDARY,
                leftIcon = R.drawable.ic_user
            ) {}

            SelectorField(
                text = "",
                title = "Pasajero",
                placeholder = "Seleccionar pasajero",
                style = SelectorFieldStyle.SECONDARY,
                leftIcon = R.drawable.ic_user,
                enabled = false
            ) {}

            SelectorField(
                text = "1x Pasajero, Turista",
                style = SelectorFieldStyle.TERTIARY,
                leftIcon = R.drawable.ic_user
            ) {}
        }
    }
}