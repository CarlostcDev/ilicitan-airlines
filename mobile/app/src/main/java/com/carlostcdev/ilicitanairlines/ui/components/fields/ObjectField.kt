package com.carlostcdev.ilicitanairlines.ui.components.fields

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.fields.enums.FieldStateType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun <T : Any> ObjectField(
    title: String,
    items: List<T>,
    selectedItem: T?,
    itemText: (T) -> String,
    onItemSelected: (T?) -> Unit,
    modifier: Modifier = Modifier,
    errorMsg: String = "",
    @DrawableRes leftIcon: Int? = null,
    @DrawableRes rightIcon: Int? = null,
    clickable: Boolean = true,
    isLoading: Boolean = false,
    content: @Composable (items: List<T>, isLoading: Boolean, onSelect: (T) -> Unit, onDismiss: () -> Unit) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focusManager = LocalFocusManager.current
    val value = selectedItem?.let(itemText).orEmpty()
    val state = rememberTextFieldState(initialText = value)
    val isFocused by interactionSource.collectIsFocusedAsState()
    var showOptions by remember { mutableStateOf(false) }
    val hasSelection = selectedItem != null
    val canOpenOptions = clickable && !hasSelection
    val fieldState = when {
        errorMsg.isNotBlank() -> FieldStateType.ERROR
        !clickable -> FieldStateType.INACTIVE
        isFocused || showOptions || hasSelection -> FieldStateType.ACTIVE
        else -> FieldStateType.DEFAULT
    }
    val inactiveColor = if (hasSelection) Palette.transparentPrimary else Palette.silverGray
    val iconColor = if (clickable || fieldState.isError) fieldState.iconColor else inactiveColor

    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }

    LaunchedEffect(canOpenOptions) {
        if (!canOpenOptions) showOptions = false
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                state = state,
                modifier = Modifier.fillMaxWidth(),
                interactionSource = interactionSource,
                labelPosition = TextFieldLabelPosition.Inside(),
                label = {
                    Text(
                        text = title,
                        fontSize = AppTextSizes.t14,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = if (leftIcon != null) { {
                    Icon(
                        painter = painterResource(leftIcon),
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(AppDimensions.ic24)
                    )
                } } else null,
                trailingIcon = if (hasSelection || rightIcon != null) { {
                    if (hasSelection) {
                        IconButton(
                            onClick = {
                                showOptions = false
                                onItemSelected(null)
                            },
                            enabled = clickable,
                            modifier = Modifier.size(AppDimensions.ic18),
                            shape = CircleShape,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = fieldState.iconColor,
                                contentColor = Palette.white,
                                disabledContainerColor = fieldState.iconColor,
                                disabledContentColor = Palette.white
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = stringResource(R.string.delete)
                            )
                        }
                    } else if (rightIcon != null) {
                        Icon(
                            painter = painterResource(rightIcon),
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(AppDimensions.ic24)
                        )
                    }
                } } else null,
                enabled = clickable,
                readOnly = true,
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = fieldState.isError,
                shape = AppShapes.b5,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Palette.white,
                    unfocusedContainerColor = if (fieldState.isActive) Palette.white else Palette.lightGray,
                    disabledContainerColor = if (hasSelection) Palette.lightGray else Palette.white,
                    errorContainerColor = Palette.white,
                    focusedTextColor = Palette.black,
                    unfocusedTextColor = Palette.black,
                    disabledTextColor = if (fieldState.isError) Palette.black else inactiveColor,
                    errorTextColor = Palette.black,
                    focusedLabelColor = Palette.primary,
                    unfocusedLabelColor = if (fieldState.isActive) Palette.primary else Palette.darkGray,
                    disabledLabelColor = if (fieldState.isError) Palette.error else inactiveColor,
                    errorLabelColor = Palette.error,
                    focusedBorderColor = Palette.primary,
                    unfocusedBorderColor = if (fieldState.isActive) Palette.primary else Palette.transparent,
                    disabledBorderColor = if (fieldState.isError) Palette.error else inactiveColor,
                    errorBorderColor = Palette.error,
                    cursorColor = Palette.primary,
                    errorCursorColor = Palette.error
                ),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = AppTextSizes.t16,
                    fontWeight = FontWeight.Normal
                )
            )

            if (canOpenOptions) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(AppShapes.b5)
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            role = Role.Button
                        ) {
                            focusManager.clearFocus()
                            showOptions = true
                        }
                )
            }
        }

        if (fieldState.isError) {
            Text(
                text = errorMsg,
                color = fieldState.stateColor,
                fontSize = AppTextSizes.t12
            )
        }
    }

    if (showOptions && canOpenOptions) {
        content(items, isLoading, { showOptions = false; onItemSelected(it) }, { showOptions = false })
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL)
@Composable
private fun ObjectSelectorFieldPreview() {
    val items = listOf("Madrid", "Alicante", "Barcelona")

    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p16),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p20)
        ) {
            ObjectField(
                title = "Origen",
                items = items,
                selectedItem = null,
                itemText = { it },
                onItemSelected = {},
                rightIcon = R.drawable.ic_search,
                content = { _, _, _, _ -> }
            )

            ObjectField(
                title = "Destino",
                items = items,
                selectedItem = "Alicante",
                itemText = { it },
                onItemSelected = {},
                leftIcon = R.drawable.ic_search,
                content = { _, _, _, _ -> }
            )

            ObjectField(
                title = "Destino",
                items = items,
                selectedItem = null,
                itemText = { it },
                onItemSelected = {},
                errorMsg = "Selecciona un destino",
                content = { _, _, _, _ -> }
            )

            ObjectField(
                title = "Origen",
                items = items,
                selectedItem = "Madrid",
                itemText = { it },
                onItemSelected = {},
                clickable = false,
                content = { _, _, _, _ -> },
                leftIcon = R.drawable.ic_search
            )
        }
    }
}