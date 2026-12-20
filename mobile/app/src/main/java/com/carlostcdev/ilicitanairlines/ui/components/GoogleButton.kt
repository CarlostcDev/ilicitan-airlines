package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.enums.GoogleButtonShape
import com.carlostcdev.ilicitanairlines.ui.enums.GoogleButtonTheme
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme

@Composable
fun GoogleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: GoogleButtonShape = GoogleButtonShape.SQUARE,
    theme: GoogleButtonTheme = GoogleButtonTheme.DARK
) {
    val imageRes: Int = when (shape) {
        GoogleButtonShape.SQUARE if theme == GoogleButtonTheme.DARK -> R.drawable.btn_google_signin_black_square
        GoogleButtonShape.SQUARE if theme == GoogleButtonTheme.LIGHT -> R.drawable.btn_google_signin_white_square
        GoogleButtonShape.ROUNDED if theme == GoogleButtonTheme.DARK -> R.drawable.btn_google_signin_black_rounded
        GoogleButtonShape.ROUNDED if theme == GoogleButtonTheme.LIGHT -> R.drawable.btn_google_signin_white_rounded
        else -> R.drawable.btn_google_signin_black_square
    }

    Image(
        painter = painterResource(imageRes),
        contentDescription = stringResource(R.string.login_google),
        modifier = modifier.clickable(
            enabled = enabled,
            role = Role.Button,
            onClick = onClick
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun GoogleButtonPreview() {
    IlicitanAirlinesTheme {
        GoogleButton(
            onClick = {}
        )
    }
}