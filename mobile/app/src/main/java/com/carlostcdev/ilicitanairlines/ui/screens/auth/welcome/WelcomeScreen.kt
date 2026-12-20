package com.carlostcdev.ilicitanairlines.ui.screens.auth.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun WelcomeScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onContinueAsGuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(AppSpacing.p12)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.logo_ilicitan_airlines_banner_color),
            contentDescription = null,
            modifier = Modifier
                .padding(bottom = AppSpacing.p48)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            AppButton(
                label = "Registrarse",
                onClick = onRegister
            )
            AppButton(
                label = "Iniciar sesión",
                onClick = onLogin,
                buttonBackground = Palette.dark
            )
            Separator()
            AppButton(
                label = "Continuar como invitado",
                onClick = onContinueAsGuest,
                buttonType = AppButtonType.SECONDARY
            )
        }
    }
}