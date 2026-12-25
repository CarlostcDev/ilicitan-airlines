package com.carlostcdev.ilicitanairlines.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.enums.TextFieldIconPosition
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun TextField(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    title: String = "",
    errorMsg: String = "",
    @DrawableRes icon: Int? = null,
    iconPosition: TextFieldIconPosition = TextFieldIconPosition.RIGHT,
    writable: Boolean = true,
    autoFocus: Boolean = false,
    action: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next
    )
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val isError = errorMsg.isNotBlank()
    val isActive = isFocused || state.text.isNotEmpty()

    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    val fieldIcon: (@Composable () -> Unit)? = icon?.let { resource ->
        {
            Icon(
                painter = painterResource(resource),
                contentDescription = null,
                tint = when {
                    isError -> Palette.error
                    isActive -> Palette.primary
                    else -> Palette.darkGray
                },
                modifier = Modifier.size(AppDimensions.ic24)
            )
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        OutlinedTextField(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            interactionSource = interactionSource,
            labelPosition = TextFieldLabelPosition.Inside(),
            label = if (title.isNotBlank()) { {
                Text(
                    text = if (isActive) title else placeholder,
                    fontSize = AppTextSizes.t14
                )
            } } else null,
            placeholder = { Text(text = placeholder) },
            leadingIcon = if (iconPosition == TextFieldIconPosition.LEFT) fieldIcon else null,
            trailingIcon = if (iconPosition == TextFieldIconPosition.RIGHT) fieldIcon else null,
            readOnly = !writable,
            lineLimits = TextFieldLineLimits.SingleLine,
            isError = isError,
            shape = AppShapes.b5,
            keyboardOptions = action,
            colors = textFieldColors(isActive),
            textStyle = LocalTextStyle.current.copy(
                fontSize = AppTextSizes.t16,
                fontWeight = FontWeight.Normal
            ),
        )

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
fun TextField(
    password: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    title: String = "",
    errorMsg: String = "",
    iconPosition: TextFieldIconPosition = TextFieldIconPosition.RIGHT,
    writable: Boolean = true,
    autoFocus: Boolean = false,
    imeAction: ImeAction = ImeAction.Done,
    onDone: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val isError = errorMsg.isNotBlank()
    val isActive = isFocused || password.text.isNotEmpty()
    var passwordVisible by remember(password) { mutableStateOf(false) }

    LaunchedEffect(autoFocus) {
        if (autoFocus && writable) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    val fieldIcon: @Composable () -> Unit = {
        IconButton(
            onClick = { passwordVisible = !passwordVisible },
            enabled = writable
        ) {
            Icon(
                painter = painterResource(if (passwordVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                contentDescription = stringResource(if (passwordVisible) R.string.hide_password else R.string.show_password),
                tint = when {
                    isError -> Palette.error
                    isActive -> Palette.primary
                    else -> Palette.darkGray
                },
                modifier = Modifier.size(AppDimensions.ic24)
            )
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        OutlinedSecureTextField(
            state = password,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            interactionSource = interactionSource,
            labelPosition = TextFieldLabelPosition.Inside(),
            label = if (title.isNotBlank()) { {
                Text(
                    text = if (isActive) title else placeholder,
                    fontSize = AppTextSizes.t14
                )
            } } else null,
            placeholder = { Text(text = placeholder) },
            leadingIcon = if (iconPosition == TextFieldIconPosition.LEFT) fieldIcon else null,
            trailingIcon = if (iconPosition == TextFieldIconPosition.RIGHT) fieldIcon else null,
            enabled = writable,
            isError = isError,
            shape = AppShapes.b5,
            textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = imeAction,
                autoCorrectEnabled = false
            ),
            onKeyboardAction = { performDefaultAction ->
                if (imeAction == ImeAction.Done && onDone != null) onDone()
                else performDefaultAction()
            },
            colors = textFieldColors(isActive),
            textStyle = LocalTextStyle.current.copy(
                fontSize = AppTextSizes.t16,
                fontWeight = FontWeight.Normal
            ),
        )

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
private fun textFieldColors(isActive: Boolean): TextFieldColors {
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Palette.white,
        unfocusedContainerColor = if (isActive) Palette.white else Palette.lightGray,
        disabledContainerColor = Palette.lightGray,
        errorContainerColor = Palette.white,
        focusedTextColor = Palette.black,
        unfocusedTextColor = Palette.black,
        errorTextColor = Palette.black,
        focusedPlaceholderColor = Palette.black,
        unfocusedPlaceholderColor = Palette.darkGray,
        errorPlaceholderColor = Palette.darkGray,
        focusedLabelColor = Palette.primary,
        unfocusedLabelColor = if (isActive) Palette.primary else Palette.darkGray,
        errorLabelColor = Palette.error,
        focusedBorderColor = Palette.primary,
        unfocusedBorderColor = if (isActive) Palette.primary else Palette.transparent,
        disabledBorderColor = Palette.transparent,
        errorBorderColor = Palette.error,
        cursorColor = Palette.primary,
        errorCursorColor = Palette.error
    )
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
                title = "Correo electrónico",
                state = remember { TextFieldState() },
                placeholder = "Introduce tu correo electrónico"
            )

            TextField(
                title = "Nombre",
                state = remember { TextFieldState("Ilicitan") },
                placeholder = "Introduce tu nombre",
                icon = R.drawable.ic_user
            )

            TextField(
                title = "Nombre",
                state = remember { TextFieldState("123") },
                placeholder = "Introduce tu nombre",
                errorMsg = "Indica un nombre válido",
                icon = R.drawable.ic_user
            )

            TextField(
                state = remember { TextFieldState() },
                placeholder = "Indica una búsqueda",
                icon = R.drawable.ic_search,
                iconPosition = TextFieldIconPosition.LEFT
            )

            TextField(
                state = remember { TextFieldState() },
                placeholder = "Indica una búsqueda",
                icon = R.drawable.ic_search
            )

            TextField(
                password = remember { TextFieldState() },
                title = "Contraseña",
                placeholder = "Introduce tu contraseña"
            )

            TextField(
                password = remember { TextFieldState("Password123") },
                title = "Contraseña",
                placeholder = "Introduce tu contraseña"
            )

            TextField(
                password = remember { TextFieldState("Password123") },
                title = "Contraseña",
                placeholder = "Introduce tu contraseña",
                errorMsg = "La contraseña es incorrecta"
            )
        }
    }
}
