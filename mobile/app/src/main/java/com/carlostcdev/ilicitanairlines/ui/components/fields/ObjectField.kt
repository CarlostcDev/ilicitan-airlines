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
import androidx.compose.ui.text.font.FontWeight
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
fun <T : Any> ObjectSelectorField(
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
    content: @Composable (
        items: List<T>,
        isLoading: Boolean,
        onSelect: (T) -> Unit,
        onDismiss: () -> Unit
    ) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focusManager = LocalFocusManager.current
    val value = selectedItem?.let(itemText).orEmpty()
    val state = rememberTextFieldState(initialText = value)
    val isFocused by interactionSource.collectIsFocusedAsState()
    var showOptions by remember { mutableStateOf(false) }

    val fieldState = when {
        errorMsg.isNotBlank() -> FieldStateType.ERROR
        isFocused || showOptions || selectedItem != null -> FieldStateType.ACTIVE
        else -> FieldStateType.DEFAULT
    }

    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }

    LaunchedEffect(clickable, selectedItem) {
        if (!clickable || selectedItem != null) showOptions = false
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
                        fontSize = AppTextSizes.t14
                    )
                },
                leadingIcon = if (leftIcon != null) { {
                    Icon(
                        painter = painterResource(leftIcon),
                        contentDescription = null,
                        tint = fieldState.iconColor,
                        modifier = Modifier.size(AppDimensions.ic24)
                    )
                } } else null,
                trailingIcon = if (selectedItem != null || rightIcon != null) { {
                    if (selectedItem != null) {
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
                                contentColor = Palette.white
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
                            tint = fieldState.iconColor,
                            modifier = Modifier.size(AppDimensions.ic24)
                        )
                    }
                } } else null,
                enabled = clickable,
                readOnly = true,
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = fieldState.isError,
                shape = AppShapes.b5,
                textStyle = LocalTextStyle.current.copy(
                    fontSize = AppTextSizes.t16,
                    fontWeight = FontWeight.Normal
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Palette.white,
                    unfocusedContainerColor = if (fieldState.isActive) Palette.white else Palette.lightGray,
                    disabledContainerColor = Palette.lightGray,
                    errorContainerColor = Palette.white,
                    focusedTextColor = Palette.black,
                    unfocusedTextColor = Palette.black,
                    errorTextColor = Palette.black,
                    focusedLabelColor = Palette.primary,
                    unfocusedLabelColor = if (fieldState.isActive) Palette.primary else Palette.darkGray,
                    errorLabelColor = Palette.error,
                    focusedBorderColor = Palette.primary,
                    unfocusedBorderColor = if (fieldState.isActive) Palette.primary else Palette.transparent,
                    disabledBorderColor = Palette.transparent,
                    errorBorderColor = Palette.error,
                    cursorColor = Palette.primary,
                    errorCursorColor = Palette.error
                )
            )

            if (clickable && selectedItem == null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(AppShapes.b5)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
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
                color = fieldState.textColor,
                fontSize = AppTextSizes.t12
            )
        }
    }

    if (showOptions && clickable && selectedItem == null) {
        content(
            items,
            isLoading,
            {
                showOptions = false
                onItemSelected(it)
            },
            { showOptions = false }
        )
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
            ObjectSelectorField(
                title = "Origen",
                items = items,
                selectedItem = null,
                itemText = { it },
                onItemSelected = {},
                rightIcon = R.drawable.ic_search,
                content = { _, _, _, _ -> }
            )

            ObjectSelectorField(
                title = "Destino",
                items = items,
                selectedItem = "Alicante",
                itemText = { it },
                onItemSelected = {},
                leftIcon = R.drawable.ic_search,
                content = { _, _, _, _ -> }
            )

            ObjectSelectorField(
                title = "Destino",
                items = items,
                selectedItem = null,
                itemText = { it },
                onItemSelected = {},
                errorMsg = "Selecciona un destino",
                content = { _, _, _, _ -> }
            )

            ObjectSelectorField(
                title = "Origen",
                items = items,
                selectedItem = "Madrid",
                itemText = { it },
                onItemSelected = {},
                clickable = false,
                content = { _, _, _, _ -> }
            )
        }
    }
}