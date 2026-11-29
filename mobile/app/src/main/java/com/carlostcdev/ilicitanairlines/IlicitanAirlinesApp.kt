package com.carlostcdev.ilicitanairlines

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.model.FooterItem
import com.carlostcdev.ilicitanairlines.ui.components.FooterBar
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun IlicitanAirlinesApp() {
    IlicitanAirlinesTheme {
        Scaffold(
            bottomBar = {
                FooterBar(
                    items = listOf(
                        FooterItem("home", "Inicio", R.drawable.ic_home),
                        FooterItem("search", "Buscar", R.drawable.ic_search),
                        FooterItem("reservations", "Reservas", R.drawable.ic_aircraft),
                        FooterItem("profile", "Perfil", R.drawable.ic_user),
                        FooterItem("menu", "Más", R.drawable.ic_menu)
                    ),
                    selectedRoute = "home",
                    onSelect = {}
                )
            },
            containerColor = Color.White,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier.padding(innerPadding)
            ) {
                Text(
                    text = stringResource(R.string.coming_soon),
                    color = Palette.black,
                    fontSize = AppTextSizes.t24
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun IlicitanAirlinesAppPreview() = IlicitanAirlinesApp()