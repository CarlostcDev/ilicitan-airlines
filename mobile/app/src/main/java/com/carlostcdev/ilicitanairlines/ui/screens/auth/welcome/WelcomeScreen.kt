package com.carlostcdev.ilicitanairlines.ui.screens.auth.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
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
            .padding(AppSpacing.p20)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.logo_ilicitan_airlines_banner_color),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(bottom = AppSpacing.p48)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Descubre las ventajas de viajar con nosotros.",
                fontWeight = FontWeight.SemiBold,
                fontSize = AppTextSizes.t18
            )
            Column(
                modifier = Modifier.padding(start = AppSpacing.p8),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = Palette.primary
                    )
                    Text(
                        text = "Todos tus viajes en un solo lugar."
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = Palette.primary
                    )
                    Text(
                        text = "Tus tarjetas de embarque siempre disponibles."
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = Palette.primary
                    )
                    Text(
                        text = "Gestiona tus reservas fácilmente."
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = Palette.primary
                    )
                    Text(
                        text = "Reserva más rápido con tus datos guardados."
                    )
                }
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12),
            modifier = Modifier.padding(top = AppSpacing.p24)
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WelcomeScreenPreview() {
    IlicitanAirlinesTheme {
        WelcomeScreen(
            onLogin = {},
            onRegister = {},
            onContinueAsGuest = {}
        )
    }
}