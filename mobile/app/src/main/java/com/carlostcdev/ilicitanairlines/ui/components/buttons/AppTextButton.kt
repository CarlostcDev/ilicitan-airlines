package com.carlostcdev.ilicitanairlines.ui.components.buttons

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Palette.black,
    pressedColor: Color = Palette.primary,
    fontSize: TextUnit = AppTextSizes.t12,
    textDecoration: TextDecoration = TextDecoration.Underline
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Text(
        text = text,
        color = if (isPressed) pressedColor else color,
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = onClick
        ),
        textDecoration = textDecoration,
        fontSize = fontSize
    )
}

@Preview(showBackground = true)
@Composable
private fun AppTextButtonPreview() {
    IlicitanAirlinesTheme {
        AppTextButton(
            text = "¿Has olvidado tu contraseña?",
            onClick = {}
        )
    }
}