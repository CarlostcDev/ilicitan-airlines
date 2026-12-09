package com.carlostcdev.ilicitanairlines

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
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
import com.carlostcdev.ilicitanairlines.ui.navigation.Seats
import com.carlostcdev.ilicitanairlines.ui.navigation.footerItemList
import com.carlostcdev.ilicitanairlines.ui.screens.baggages.BaggagesScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.SearchScreen
import com.carlostcdev.ilicitanairlines.ui.screens.flights.FlightsScreen
import com.carlostcdev.ilicitanairlines.ui.screens.flights.FlightsViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.home.HomeScreen
import com.carlostcdev.ilicitanairlines.ui.screens.seats.SeatsScreen
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun IlicitanAirlinesApp() {
    val backStack = rememberNavBackStack(Home)
    val currentKey = backStack.lastOrNull()
    val bookingViewModel: BookingViewModel = viewModel()
    val flightsViewModel: FlightsViewModel = hiltViewModel()
    val layoutDirection = LocalLayoutDirection.current
    val onNotScreens = setOf<NavKey>(Home)
    val notScreen = onNotScreens.contains(currentKey)

    IlicitanAirlinesTheme {
        Scaffold(
            bottomBar = {
                FooterBar(
                    items = footerItemList(),
                    selectedKey = currentKey,
                    onSelect = { key ->
                        if (currentKey != key) {
                            bookingViewModel.reset()
                            backStack.clear()
                            backStack.add(Home)
                            if (key != Home) backStack.add(key)
                        }
                    },
                    onScreen = notScreen
                )
            },
            topBar = { ScreenHeaderBar(currentKey) { if (backStack.size > 1) backStack.removeLastOrNull() } },
            contentWindowInsets = if (notScreen) {
                ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            } else {
                ScaffoldDefaults.contentWindowInsets
            },
            containerColor = if (notScreen) Palette.darkBlack else Palette.white,
        ) { innerPadding ->
            NavDisplay(
                backStack = backStack,
                onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                modifier = Modifier.padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = if (currentKey is Flights) AppSpacing.p0 else innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                    bottom = innerPadding.calculateBottomPadding()
                ),
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator()
                ),
                entryProvider = entryProvider {
                    entry<Home> {
                        HomeScreen()
                    }
                    entry<Search> {
                        SearchScreen(
                            booking = bookingViewModel,
                            onSearchFlights = { backStack.add(it) }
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
                            baggages = baggages,
                            onNavigateToSeats = {
                                if (backStack.lastOrNull() == baggages) {
                                    backStack.add(
                                        Seats(
                                            originCity = baggages.originCity,
                                            destinationCity = baggages.destinationCity,
                                            isRoundTrip = baggages.isRoundTrip
                                        )
                                    )
                                }
                            }
                        )
                    }
                    entry<Seats> {
                        val state by flightsViewModel.uiState.collectAsStateWithLifecycle()
                        val outbound = state.selectedOutbound ?: return@entry

                        SeatsScreen(
                            outboundFlight = outbound,
                            returnFlight = state.selectedReturn
                        )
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