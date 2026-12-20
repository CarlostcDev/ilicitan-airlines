package com.carlostcdev.ilicitanairlines.ui.screens.auth.registration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun RegistrationScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.white)
    ) {
        Text(text = "Registro")
    }
}