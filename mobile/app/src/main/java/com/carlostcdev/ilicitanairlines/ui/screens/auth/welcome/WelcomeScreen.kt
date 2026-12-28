package com.carlostcdev.ilicitanairlines.ui.screens.auth.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButtonType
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
            .fillMaxSize()
            .background(Palette.white)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            Image(
                painter = painterResource(R.drawable.welcome_wallpaper),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Image(
                painter = painterResource(R.drawable.ic_ilicitan_airlines_banner),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = AppSpacing.p48, start = AppSpacing.p20)
                    .fillMaxWidth(0.35f)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = AppSpacing.p20, end = AppSpacing.p20, bottom = AppSpacing.p20)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                ) {
                    Text(
                        text = stringResource(R.string.welcome),
                        fontWeight = FontWeight.Bold,
                        fontSize = AppTextSizes.t28,
                        color = Palette.dark
                    )
                    Text(
                        text = stringResource(R.string.discover_the_advantages),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = AppTextSizes.t20,
                        color = Palette.lightBlack
                    )
                }
                Column(
                    modifier = Modifier.padding(start = AppSpacing.p8),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    stringArrayResource(R.array.welcome_advantages).forEach { advantage ->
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
                                text = advantage,
                                color = Palette.lightBlack
                            )
                        }
                    }
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                modifier = Modifier.padding(top = AppSpacing.p24)
            ) {
                AppButton(
                    label = stringResource(R.string.register),
                    onClick = onRegister
                )
                AppButton(
                    label = stringResource(R.string.login),
                    onClick = onLogin,
                    buttonType = AppButtonType.SECONDARY
                )
                Separator()
                Text(
                    text = stringResource(R.string.continue_guest),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onContinueAsGuest),
                    textAlign = TextAlign.Center,
                    color = Palette.primary,
                    fontSize = AppTextSizes.t16
                )
            }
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