package com.carlostcdev.ilicitanairlines.ui.components.layouts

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.ui.navigation.FooterItems
import com.carlostcdev.ilicitanairlines.ui.navigation.Home
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.getTransparent

@Composable
fun FooterBar(
    items: List<FooterItems.FooterItem>,
    selectedKey: NavKey?,
    onSelect: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
    onScreen: Boolean = false
) {
    NavigationBar(
        modifier = if (onScreen) modifier else modifier.shadow(AppDimensions.shadow),
        containerColor = if (onScreen) Palette.transparent else Palette.white
    ) {
        items.forEach { item ->
            val selected = item.key == selectedKey
            val label = stringResource(item.label)

            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(item.key) },
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = label,
                        modifier = Modifier.size(AppDimensions.ic24)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = AppTextSizes.t12,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Palette.primary,
                    selectedTextColor = Palette.primary,
                    indicatorColor = Palette.secondary.getTransparent(),
                    unselectedIconColor = if (onScreen) Palette.white else Palette.lightBlack,
                    unselectedTextColor = if (onScreen) Palette.white else Palette.lightBlack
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
            items = FooterItems.get(true),
            selectedKey = Home,
            onSelect = {}
        )
    }
}