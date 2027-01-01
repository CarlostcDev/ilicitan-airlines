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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.fields.enums.FieldStateType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme

@Composable
fun AppTextField(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    title: String = "",
    errorMsg: String = "",
    @DrawableRes leftIcon: Int? = null,
    @DrawableRes rightIcon: Int? = null,
    writable: Boolean = true,
    clickable: Boolean = true,
    autoFocus: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next,
        autoCorrectEnabled = true,
        showKeyboardOnFocus = true
    ),
    content: (@Composable (onDismiss: () -> Unit) -> Unit)? = null
) {
    val [interactionSource, focusRequester] = remember { MutableInteractionSource() to FocusRequester() }
    val [keyboardController, focusManager] = LocalSoftwareKeyboardController.current to LocalFocusManager.current
    val isFocused by interactionSource.collectIsFocusedAsState()
    var showContent by rememberSaveable(content != null && clickable) { mutableStateOf(false) }
    val readOnly = content != null || !writable
    val isInactive = if (content != null) !clickable else !writable
    val hasValue = state.text.isNotEmpty()

    val fieldState = when {
        errorMsg.isNotBlank() -> FieldStateType.ERROR
        isInactive && hasValue -> FieldStateType.INACTIVE_WITH_VALUE
        isInactive -> FieldStateType.INACTIVE
        isFocused || showContent || hasValue -> FieldStateType.ACTIVE
        else -> FieldStateType.DEFAULT
    }

    LaunchedEffect(autoFocus, readOnly) {
        if (autoFocus && !readOnly) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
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
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .then(
                        if (content != null) Modifier
                            .focusProperties { canFocus = false }
                            .clearAndSetSemantics { }
                        else Modifier
                    ),
                interactionSource = interactionSource,
                labelPosition = TextFieldLabelPosition.Inside(),
                label = if (title.isNotBlank()) { {
                    Text(
                        text = if (hasValue || fieldState.isActive) title else placeholder,
                        fontSize = AppTextSizes.t14,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } } else null,
                placeholder = {
                    Text(
                        text = placeholder,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = leftIcon?.let { {
                    Icon(
                        painter = painterResource(it),
                        contentDescription = null,
                        tint = fieldState.iconColor,
                        modifier = Modifier.size(AppDimensions.ic24)
                    )
                } },
                trailingIcon = rightIcon?.let { {
                    Icon(
                        painter = painterResource(it),
                        contentDescription = null,
                        tint = fieldState.iconColor,
                        modifier = Modifier.size(AppDimensions.ic24)
                    )
                } },
                enabled = !isInactive,
                readOnly = readOnly,
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = fieldState.isError,
                shape = AppShapes.b5,
                keyboardOptions = keyboardOptions,
                colors = fieldState.toOutlinedTextFieldColors(),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = AppTextSizes.t16,
                    fontWeight = FontWeight.Normal
                )
            )

            if (content != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(AppShapes.b5)
                        .semantics {
                            contentDescription = listOf(title, state.text.toString().ifBlank { placeholder })
                                .filter { it.isNotBlank() }
                                .distinct()
                                .joinToString(", ")
                        }
                        .clickable(
                            enabled = clickable,
                            role = Role.Button,
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            showContent = true
                        }
                )
            }
        }

        if (fieldState.isError) {
            Text(
                text = errorMsg,
                color = fieldState.supportingTextColor,
                fontSize = AppTextSizes.t12,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (showContent && content != null && clickable) {
        content { showContent = false }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL)
@Composable
private fun AppTextFieldPreview() {
    IlicitanAirlinesTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p20),
            modifier = Modifier.padding(AppSpacing.p16)
        ) {
            AppTextField(
                title = "Correo electrónico",
                state = remember { TextFieldState() },
                placeholder = "Introduce tu correo electrónico"
            )

            AppTextField(
                title = "Nombre",
                state = remember { TextFieldState("Ilicitan") },
                placeholder = "Introduce tu nombre",
                rightIcon = R.drawable.ic_user
            )

            AppTextField(
                title = "Nombre",
                state = remember { TextFieldState("123") },
                placeholder = "Introduce tu nombre",
                errorMsg = "Indica un nombre válido",
                rightIcon = R.drawable.ic_user
            )

            AppTextField(
                state = remember { TextFieldState() },
                placeholder = "Indica una búsqueda",
                leftIcon = R.drawable.ic_search
            )

            AppTextField(
                state = remember { TextFieldState() },
                placeholder = "Indica una búsqueda",
                rightIcon = R.drawable.ic_search
            )

            AppTextField(
                state = remember { TextFieldState() },
                placeholder = "Busca un usuario",
                leftIcon = R.drawable.ic_search,
                rightIcon = R.drawable.ic_user
            )

            AppTextField(
                title = "Nombre",
                state = remember { TextFieldState("Ilicitan") },
                placeholder = "Introduce tu nombre",
                writable = false
            )
        }
    }
}
