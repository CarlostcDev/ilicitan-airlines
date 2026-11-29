package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.FooterItem
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun FooterBar(
    items: List<FooterItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier.shadow(AppDimensions.shadow),
        containerColor = Palette.white
    ) {
        items.forEach { item ->
            val selected = item.route == selectedRoute
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(item.route) },
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = item.label,
                        modifier = Modifier.size(AppDimensions.ic24)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = AppTextSizes.t12,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Palette.white,
                    selectedTextColor = Palette.primary,
                    indicatorColor = Palette.primary,
                    unselectedIconColor = Palette.black,
                    unselectedTextColor = Palette.black
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FooterBarPreview() {
    IlicitanAirlinesTheme {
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
    }
}