package com.carlostcdev.ilicitanairlines

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.carlostcdev.ilicitanairlines.ui.components.FooterBar
import com.carlostcdev.ilicitanairlines.ui.navigation.Configuration
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.navigation.Home
import com.carlostcdev.ilicitanairlines.ui.navigation.Profile
import com.carlostcdev.ilicitanairlines.ui.navigation.Reservations
import com.carlostcdev.ilicitanairlines.ui.navigation.Search
import com.carlostcdev.ilicitanairlines.ui.navigation.footerItemList
import com.carlostcdev.ilicitanairlines.ui.screens.flights.FlightsScreen
import com.carlostcdev.ilicitanairlines.ui.screens.home.HomeScreen
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun IlicitanAirlinesApp() {
    val backStack = rememberNavBackStack(Home)
    val currentKey = backStack.lastOrNull()
    val footerItems = footerItemList()

    IlicitanAirlinesTheme {
        Scaffold(
            bottomBar = {
                FooterBar(
                    items = footerItems,
                    selectedKey = currentKey,
                    onSelect = { key -> if (currentKey != key) backStack.add(key) },
                    onHome = currentKey is Home
                )
            },
            contentWindowInsets = if (currentKey == Home) {
                ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            } else {
                ScaffoldDefaults.contentWindowInsets
            },
            containerColor = if (currentKey is Home) Palette.darkBlack else Palette.white,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                modifier = Modifier.padding(innerPadding),
                transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                popTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                predictivePopTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                entryProvider = entryProvider {
                    entry<Home> {
                        HomeScreen(
                            onSearchFlights = { backStack.add(it) }
                        )
                    }
                    entry<Flights> { search ->
                        FlightsScreen(search = search)
                    }
                    entry<Search> {
                        Column {
                            Text(
                                text = stringResource(R.string.coming_soon),
                                color = Palette.black,
                                fontSize = AppTextSizes.t24
                            )
                        }
                    }
                    entry<Reservations> {
                        Column {
                            Text(
                                text = stringResource(R.string.coming_soon),
                                color = Palette.black,
                                fontSize = AppTextSizes.t24
                            )
                        }
                    }
                    entry<Profile> {
                        Column {
                            Text(
                                text = stringResource(R.string.coming_soon),
                                color = Palette.black,
                                fontSize = AppTextSizes.t24
                            )
                        }
                    }
                    entry<Configuration> {
                        Column {
                            Text(
                                text = stringResource(R.string.coming_soon),
                                color = Palette.black,
                                fontSize = AppTextSizes.t24
                            )
                        }
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun IlicitanAirlinesAppPreview() = IlicitanAirlinesApp()