package com.carlostcdev.ilicitanairlines.ui.components.fields

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedSecureTextField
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.fields.enums.FieldStateType
import com.carlostcdev.ilicitanairlines.ui.components.fields.enums.IconPosition
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun PasswordTextField(
    password: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    title: String = "",
    errorMsg: String = "",
    iconPosition: IconPosition = IconPosition.RIGHT,
    writable: Boolean = true,
    autoFocus: Boolean = false,
    imeAction: ImeAction = ImeAction.Done
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var passwordVisible by remember(password) { mutableStateOf(false) }

    val fieldState = when {
        errorMsg.isNotBlank() -> FieldStateType.ERROR
        interactionSource.collectIsFocusedAsState().value || password.text.isNotEmpty() -> FieldStateType.ACTIVE
        else -> FieldStateType.DEFAULT
    }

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
                tint = fieldState.iconColor,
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
                    text = if (fieldState.isActive) title else placeholder,
                    fontSize = AppTextSizes.t14
                )
            } } else null,
            placeholder = { Text(text = placeholder) },
            leadingIcon = if (iconPosition.isLeft) fieldIcon else null,
            trailingIcon = if (iconPosition.isRight) fieldIcon else null,
            enabled = writable,
            isError = fieldState.isError,
            shape = AppShapes.b5,
            textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = imeAction,
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                showKeyboardOnFocus = true
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Palette.white,
                unfocusedContainerColor = if (fieldState.isActive) Palette.white else Palette.lightGray,
                disabledContainerColor = Palette.lightGray,
                errorContainerColor = Palette.white,
                focusedTextColor = Palette.black,
                unfocusedTextColor = Palette.black,
                errorTextColor = Palette.black,
                focusedPlaceholderColor = Palette.black,
                unfocusedPlaceholderColor = Palette.darkGray,
                errorPlaceholderColor = Palette.darkGray,
                focusedLabelColor = Palette.primary,
                unfocusedLabelColor = if (fieldState.isActive) Palette.primary else Palette.darkGray,
                errorLabelColor = Palette.error,
                focusedBorderColor = Palette.primary,
                unfocusedBorderColor = if (fieldState.isActive) Palette.primary else Palette.transparent,
                disabledBorderColor = Palette.transparent,
                errorBorderColor = Palette.error,
                cursorColor = Palette.primary,
                errorCursorColor = Palette.error
            ),
            textStyle = LocalTextStyle.current.copy(
                fontSize = AppTextSizes.t16,
                fontWeight = FontWeight.Normal
            ),
        )

        if (fieldState.isError) {
            Text(
                text = errorMsg,
                color = Palette.error,
                fontSize = AppTextSizes.t12
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL)
@Composable
private fun PasswordTextFieldPreview() {
    IlicitanAirlinesTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p20),
            modifier = Modifier.padding(AppSpacing.p16)
        ) {
            PasswordTextField(
                password = remember { TextFieldState() },
                title = "Contraseña",
                placeholder = "Introduce tu contraseña"
            )

            PasswordTextField(
                password = remember { TextFieldState("Password123") },
                title = "Contraseña",
                placeholder = "Introduce tu contraseña"
            )

            PasswordTextField(
                password = remember { TextFieldState("Password123") },
                title = "Contraseña",
                placeholder = "Introduce tu contraseña",
                errorMsg = "La contraseña es incorrecta"
            )

            PasswordTextField(
                password = remember { TextFieldState() },
                placeholder = "Introduce tu contraseña",
                iconPosition = IconPosition.NONE
            )

            PasswordTextField(
                password = remember { TextFieldState("Password123") },
                title = "Contraseña",
                placeholder = "Introduce tu contraseña",
                writable = false
            )
        }
    }
}