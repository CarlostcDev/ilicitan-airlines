package com.carlostcdev.ilicitanairlines.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    title: String = "",
    errorMsg: String = "",
    @DrawableRes icon: Int? = null,
    writable: Boolean = true,
    autoFocus: Boolean = false,
    action: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next
    )
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val showBorder = isFocused || value.isNotBlank() || errorMsg.isNotBlank()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    val titleColor = when {
        errorMsg.isNotBlank() -> Palette.error
        value.isNotBlank() -> Palette.primary
        else -> Palette.dark
    }

    val iconColor = when {
        errorMsg.isNotBlank() -> Palette.error
        isFocused || value.isNotBlank() -> Palette.primary
        else -> Palette.darkGray
    }

    val borderColor = when {
        errorMsg.isNotBlank() -> Palette.error
        isFocused || value.isNotBlank() -> Palette.primary
        else -> Color.Transparent
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        if (title.isNotBlank()) {
            Text(
                text = title,
                color = titleColor
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (showBorder) Modifier.border(AppDimensions.bw2, borderColor, AppShapes.b5) else Modifier)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                interactionSource = interactionSource,
                placeholder = { Text(placeholder) },
                trailingIcon = if (icon != null) { {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(AppDimensions.ic24)
                    )
                } } else null,
                readOnly = !writable,
                singleLine = true,
                isError = errorMsg.isNotBlank(),
                shape = AppShapes.b5,
                keyboardOptions = action,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Palette.lightGray,
                    unfocusedContainerColor = Palette.lightGray,
                    disabledContainerColor = Palette.lightGray,
                    errorContainerColor = Palette.lightGray,
                    focusedTextColor = Palette.black,
                    unfocusedTextColor = Palette.black,
                    errorTextColor = Palette.black,
                    focusedPlaceholderColor = Palette.darkGray,
                    unfocusedPlaceholderColor = Palette.darkGray,
                    errorPlaceholderColor = Palette.darkGray,
                    focusedBorderColor = Palette.transparent,
                    unfocusedBorderColor = Palette.transparent,
                    disabledBorderColor = Palette.transparent,
                    errorBorderColor = Palette.transparent,
                    cursorColor = Palette.primary,
                    errorCursorColor = Palette.error
                )
            )
        }

        if (errorMsg.isNotBlank()) {
            Text(
                text = errorMsg,
                color = Palette.error
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TextFieldPreview() {
    IlicitanAirlinesTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p20),
            modifier = Modifier.padding(AppSpacing.p16)
        ) {
            TextField(
                title = "Nombre",
                value = "",
                onValueChange = {},
                placeholder = "Indica tu nombre"
            )

            TextField(
                title = "Nombre",
                value = "Ilicitan",
                onValueChange = {},
                placeholder = "Indica tu nombre"
            )

            TextField(
                title = "Nombre",
                value = "",
                onValueChange = {},
                placeholder = "Introduce tu nombre",
                errorMsg = "Indica un nombre válido"
            )

            TextField(
                value = "",
                onValueChange = {},
                placeholder = "Indica una búsqueda",
                icon = R.drawable.ic_search
            )
        }
    }
}