package com.carlostcdev.ilicitanairlines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import com.carlostcdev.ilicitanairlines.data.local.useraccount.UserAccountState
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.FooterBar
import com.carlostcdev.ilicitanairlines.ui.enums.AccountType
import com.carlostcdev.ilicitanairlines.ui.navigation.Baggages
import com.carlostcdev.ilicitanairlines.ui.navigation.Configuration
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.navigation.Home
import com.carlostcdev.ilicitanairlines.ui.navigation.Login
import com.carlostcdev.ilicitanairlines.ui.navigation.Profile
import com.carlostcdev.ilicitanairlines.ui.navigation.Register
import com.carlostcdev.ilicitanairlines.ui.navigation.Reservations
import com.carlostcdev.ilicitanairlines.ui.navigation.ScreenHeaderBar
import com.carlostcdev.ilicitanairlines.ui.navigation.Search
import com.carlostcdev.ilicitanairlines.ui.navigation.SeatMap
import com.carlostcdev.ilicitanairlines.ui.navigation.Seats
import com.carlostcdev.ilicitanairlines.ui.navigation.TravelResume
import com.carlostcdev.ilicitanairlines.ui.navigation.Welcome
import com.carlostcdev.ilicitanairlines.ui.navigation.footerItemList
import com.carlostcdev.ilicitanairlines.ui.screens.auth.AuthViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.auth.login.LoginScreen
import com.carlostcdev.ilicitanairlines.ui.screens.auth.registration.RegistrationScreen
import com.carlostcdev.ilicitanairlines.ui.screens.auth.welcome.WelcomeScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages.BaggagesScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.flights.FlightsScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.flights.FlightsViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.SearchScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.SeatsScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.SeatsViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.seatmap.SeatMapScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.travelresume.TravelResumeScreen
import com.carlostcdev.ilicitanairlines.ui.screens.home.HomeScreen
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun IlicitanAirlinesApp(
    bookingViewModel: BookingViewModel = viewModel(),
    flightsViewModel: FlightsViewModel = hiltViewModel(),
    seatsViewModel: SeatsViewModel = viewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val userState by authViewModel.userAccountState.collectAsStateWithLifecycle()

    val user = (userState as? UserAccountState.Success)?.user
    val backStack = rememberNavBackStack(if(authState.isUnauthenticated) Welcome else Home)

    val isScreenWithoutHeader = backStack.lastOrNull()?.let { it::class in setOf(Home::class, Flights::class) } == true
    val isScreenWithoutFooter = backStack.lastOrNull()?.let { it::class in setOf(Login::class, Register::class, Welcome::class) } == true

    fun navigateBack() { if (backStack.size > 1) backStack.removeLastOrNull() }
    fun navigateFrom(from: NavKey, destination: NavKey) { if (backStack.lastOrNull() == from) backStack.add(destination) }
    fun navigateToSection(key: NavKey) {
        if (backStack.lastOrNull() == key) return
        bookingViewModel.reset()
        flightsViewModel.reset()
        backStack.clear()
        backStack.add(Home)
        if (key != Home) backStack.add(key)
    }

    LaunchedEffect(authState.accountType) {
        when (authState.accountType) {
            AccountType.INITIALIZING -> Unit
            AccountType.UNAUTHENTICATED -> {
                if (backStack.lastOrNull() !in setOf(Welcome, Login, Register)) {
                    backStack.clear()
                    backStack.add(Welcome)
                }
            }
            AccountType.GUEST, AccountType.LOGGED -> {
                if (backStack.lastOrNull() in setOf(Welcome, Login, Register)) {
                    backStack.clear()
                    backStack.add(Home)
                }
            }
        }
    }

    IlicitanAirlinesTheme {
        if (authState.isInitializing) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                authState.error?.let {
                    Text(text = stringResource(it))
                    AppButton(
                        label = stringResource(R.string.retry),
                        onClick = authViewModel::restoreSession
                    )
                } ?: CircularProgressIndicator(color = Palette.primary)
            }
            return@IlicitanAirlinesTheme
        }
        Scaffold(
            topBar = {
                ScreenHeaderBar(
                    currentKey = backStack.lastOrNull(),
                    bookingViewModel = bookingViewModel,
                    onBack = ::navigateBack
                )
            },
            bottomBar = {
                if (!isScreenWithoutFooter) {
                    FooterBar(
                        items = footerItemList(authState.isLogged),
                        selectedKey = backStack.lastOrNull(),
                        onSelect = ::navigateToSection,
                        onScreen = isScreenWithoutHeader
                    )
                }
            },
            contentWindowInsets = if (isScreenWithoutHeader) {
                ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            } else {
                ScaffoldDefaults.contentWindowInsets
            },
            containerColor = if (isScreenWithoutHeader) Palette.darkBlack else Palette.white
        ) { innerPadding ->
            NavDisplay(
                backStack = backStack,
                onBack = ::navigateBack,
                modifier = Modifier.padding(
                    start = innerPadding.calculateStartPadding(LocalLayoutDirection.current),
                    top = if (backStack.lastOrNull() is Flights) AppSpacing.p0 else innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(LocalLayoutDirection.current),
                    bottom = innerPadding.calculateBottomPadding()
                ),
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator()
                ),
                entryProvider = entryProvider {
                    entry<Welcome> {
                        WelcomeScreen(
                            onLogin = { navigateFrom(Welcome, Login) },
                            onRegister = { navigateFrom(Welcome, Register) },
                            onContinueAsGuest = authViewModel::continueAsGuest
                        )
                    }
                    entry<Login> {
                        LoginScreen(
                            onRegister = { navigateFrom(Login, Register) },
                            onClose = ::navigateBack,
                            onForgotPassword = { navigateToSection(Home) },
                            authViewModel = authViewModel
                        )
                    }
                    entry<Register> {
                        RegistrationScreen(
                            onLogin = { navigateFrom(Register, Login) },
                            onClose = ::navigateBack,
                            authViewModel = authViewModel
                        )
                    }
                    entry<Home> {
                        HomeScreen(
                            user = user,
                            isLogged = authState.isLogged,
                            onNavigateToLogin = { navigateFrom(Home, Login) },
                            onProfile = {},
                            onLogout = {}
                        )
                    }
                    entry<Search> {
                        SearchScreen(
                            bookingViewModel = bookingViewModel,
                            onSearchFlights = {
                                flightsViewModel.reset()
                                navigateFrom(Search, Flights())
                            }
                        )
                    }
                    entry<Reservations> {
                        ComingSoonScreen()
                    }
                    entry<Profile> {
                        ComingSoonScreen()
                    }
                    entry<Configuration> {
                        ComingSoonScreen()
                    }
                    entry<Flights> { key ->
                        FlightsScreen(
                            search = key,
                            bookingViewModel = bookingViewModel,
                            viewModel = flightsViewModel,
                            headerHeight = innerPadding.calculateTopPadding(),
                            onNavigateToReturn = { navigateFrom(key, Flights(isReturn = true)) },
                            onNavigateToBaggages = { navigateFrom(key, Baggages) }
                        )
                    }
                    entry<Baggages> {
                        BaggagesScreen(
                            bookingViewModel = bookingViewModel,
                            onNavigateToSeats = {
                                seatsViewModel.restoreSelection(bookingViewModel.uiState.value)
                                navigateFrom(Baggages, Seats)
                            }
                        )
                    }
                    entry<Seats> {
                        SeatsScreen(
                            bookingViewModel = bookingViewModel,
                            viewModel = seatsViewModel,
                            onSelectSeat = { navigateFrom(Seats, SeatMap(it)) },
                            onConfirm = {
                                navigateFrom(Seats, TravelResume)
                            }
                        )
                    }
                    entry<SeatMap> { key ->
                        SeatMapScreen(
                            bookingViewModel = bookingViewModel,
                            seatsViewModel = seatsViewModel,
                            flightType = key.flightType,
                            onConfirm = { seat ->
                                seatsViewModel.onSelectSeat(seat, key.flightType)
                                navigateBack()
                            }
                        )
                    }
                    entry<TravelResume> {
                        TravelResumeScreen(
                            bookingViewModel = bookingViewModel,
                            onConfirm = {}
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun ComingSoonScreen() {
    Text(
        text = stringResource(R.string.coming_soon),
        color = Palette.black,
        fontSize = AppTextSizes.t24
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun IlicitanAirlinesAppPreview() = IlicitanAirlinesApp()