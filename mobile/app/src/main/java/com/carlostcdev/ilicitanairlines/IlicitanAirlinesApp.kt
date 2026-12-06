package com.carlostcdev.ilicitanairlines

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.carlostcdev.ilicitanairlines.ui.components.FooterBar
import com.carlostcdev.ilicitanairlines.ui.navigation.Baggages
import com.carlostcdev.ilicitanairlines.ui.navigation.Configuration
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.navigation.Home
import com.carlostcdev.ilicitanairlines.ui.navigation.Profile
import com.carlostcdev.ilicitanairlines.ui.navigation.Reservations
import com.carlostcdev.ilicitanairlines.ui.navigation.ScreenHeaderBar
import com.carlostcdev.ilicitanairlines.ui.navigation.Search
import com.carlostcdev.ilicitanairlines.ui.navigation.footerItemList
import com.carlostcdev.ilicitanairlines.ui.screens.baggages.BaggagesScreen
import com.carlostcdev.ilicitanairlines.ui.screens.flights.FlightsScreen
import com.carlostcdev.ilicitanairlines.ui.screens.flights.FlightsViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.home.HomeScreen
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun IlicitanAirlinesApp() {
    val backStack = rememberNavBackStack(Home)
    val currentKey = backStack.lastOrNull()
    val flightsViewModel: FlightsViewModel = hiltViewModel()
    val layoutDirection = LocalLayoutDirection.current

    IlicitanAirlinesTheme {
        Scaffold(
            bottomBar = {
                FooterBar(
                    items = footerItemList(),
                    selectedKey = currentKey,
                    onSelect = { key ->
                        if (currentKey != key) {
                            backStack.clear()
                            backStack.add(Home)
                            if (key != Home) backStack.add(key)
                        }
                    },
                    onHome = currentKey is Home
                )
            },
            topBar = { ScreenHeaderBar(currentKey) { if (backStack.size > 1) backStack.removeLastOrNull() } },
            contentWindowInsets = if (currentKey is Home) {
                ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            } else {
                ScaffoldDefaults.contentWindowInsets
            },
            containerColor = if (currentKey is Home) Palette.darkBlack else Palette.white,
        ) { innerPadding ->
            NavDisplay(
                backStack = backStack,
                onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                modifier = Modifier.padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = if (currentKey is Flights) 0.dp else innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                    bottom = innerPadding.calculateBottomPadding()
                ),
                transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                popTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                predictivePopTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator()
                ),
                entryProvider = entryProvider {
                    entry<Home> {
                        HomeScreen(
                            onSearchFlights = {
                                flightsViewModel.searchFlights(it)
                                backStack.add(it)
                            }
                        )
                    }
                    entry<Flights> { search ->
                        FlightsScreen(
                            search = search,
                            viewModel = flightsViewModel,
                            headerHeight = innerPadding.calculateTopPadding(),
                            onNavigateToReturn = { if (backStack.lastOrNull() == search) backStack.add(it) },
                            onNavigateToBaggages = { if (backStack.lastOrNull() == search) backStack.add(it) }
                        )
                    }
                    entry<Baggages> { baggages ->
                        BaggagesScreen(
                            baggages = baggages
                        )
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