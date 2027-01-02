package com.carlostcdev.ilicitanairlines.ui

import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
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
import com.carlostcdev.ilicitanairlines.ui.components.layouts.AppHeaderBar
import com.carlostcdev.ilicitanairlines.ui.components.layouts.AppSnackbar
import com.carlostcdev.ilicitanairlines.ui.components.layouts.FooterBar
import com.carlostcdev.ilicitanairlines.ui.components.others.SessionInitialization
import com.carlostcdev.ilicitanairlines.ui.enums.AccountType
import com.carlostcdev.ilicitanairlines.ui.navigation.Baggages
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.navigation.FooterItems
import com.carlostcdev.ilicitanairlines.ui.navigation.Home
import com.carlostcdev.ilicitanairlines.ui.navigation.Login
import com.carlostcdev.ilicitanairlines.ui.navigation.Passengers
import com.carlostcdev.ilicitanairlines.ui.navigation.Payment
import com.carlostcdev.ilicitanairlines.ui.navigation.Profile
import com.carlostcdev.ilicitanairlines.ui.navigation.Register
import com.carlostcdev.ilicitanairlines.ui.navigation.ReservationDetail
import com.carlostcdev.ilicitanairlines.ui.navigation.Reservations
import com.carlostcdev.ilicitanairlines.ui.navigation.ResetPassword
import com.carlostcdev.ilicitanairlines.ui.navigation.Search
import com.carlostcdev.ilicitanairlines.ui.navigation.Seats
import com.carlostcdev.ilicitanairlines.ui.navigation.Settings
import com.carlostcdev.ilicitanairlines.ui.navigation.StatusFlight
import com.carlostcdev.ilicitanairlines.ui.navigation.Welcome
import com.carlostcdev.ilicitanairlines.ui.screens.auth.AuthViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.auth.login.LoginScreen
import com.carlostcdev.ilicitanairlines.ui.screens.auth.registration.RegistrationScreen
import com.carlostcdev.ilicitanairlines.ui.screens.auth.resetpassword.ResetPasswordScreen
import com.carlostcdev.ilicitanairlines.ui.screens.auth.welcome.WelcomeScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages.BaggagesScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.flights.FlightsScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.flights.FlightsViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengersScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.payment.PaymentScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.payment.PaymentViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.SearchScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.SeatsScreen
import com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.SeatsViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.configuration.ConfigurationScreen
import com.carlostcdev.ilicitanairlines.ui.screens.configuration.ConfigurationViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.home.HomeScreen
import com.carlostcdev.ilicitanairlines.ui.screens.profile.ProfileScreen
import com.carlostcdev.ilicitanairlines.ui.screens.reservations.ReservationsScreen
import com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail.ReservationDetailScreen
import com.carlostcdev.ilicitanairlines.ui.screens.statusflight.StatusFlightScreen
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.LocalTravelConfiguration
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.state.StatusSnackbarVisuals
import com.carlostcdev.ilicitanairlines.util.state.snackbarEvents
import kotlinx.coroutines.flow.collectLatest

@Composable
fun IlicitanAirlinesApp(
    bookingViewModel: BookingViewModel = hiltViewModel(),
    flightsViewModel: FlightsViewModel = hiltViewModel(),
    seatsViewModel: SeatsViewModel = viewModel(),
    paymentViewModel: PaymentViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
    configurationViewModel: ConfigurationViewModel = hiltViewModel()
) {
    val bookingState by bookingViewModel.uiState.collectAsStateWithLifecycle()
    val paymentState by paymentViewModel.uiState.collectAsStateWithLifecycle()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val userState by authViewModel.userAccountState.collectAsStateWithLifecycle()
    val configurationState by configurationViewModel.uiState.collectAsStateWithLifecycle()

    val user = (userState as? UserAccountState.Success)?.user
    val backStack = rememberNavBackStack(if (authState.isUnauthenticated) Welcome else Home)
    val currentKey = backStack.lastOrNull()

    val isHome = currentKey is Home
    val isScreenWithoutFooter = when (currentKey) {
        is Login, is Register, is Welcome, is ResetPassword, is ReservationDetail, is StatusFlight -> true
        else -> false
    }
    val isScreenWithoutHeader = isScreenWithoutFooter || isHome

    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }

    fun navigateToSection(key: NavKey) {
        val isPending = paymentViewModel.uiState.value.isPending
        val destination = if (isPending && (key == Search || key == Reservations)) Payment else key
        if (backStack.lastOrNull() == destination) return

        if (!isPending) {
            bookingViewModel.reset()
            flightsViewModel.reset()
            paymentViewModel.reset()
        }

        backStack.clear()
        backStack.add(Home)
        if (destination != Home) backStack.add(destination)
    }

    fun navigateBack() {
        if (backStack.size > 1) {
            if (backStack.lastOrNull() == Payment) paymentViewModel.reset()
            backStack.removeLastOrNull()
        }
    }

    fun navigateFrom(from: NavKey, destination: NavKey) {
        if (backStack.lastOrNull() == from) backStack.add(destination)
    }

    fun navigateToLogin() {
        if (backStack.lastOrNull() != Login) backStack.add(Login)
    }

    LaunchedEffect(snackbarHostState, resources) {
        snackbarEvents.collectLatest { event ->
            snackbarHostState.showSnackbar(
                StatusSnackbarVisuals(
                    message = resources.getString(event.messageRes),
                    type = event.type
                )
            )
        }
    }

    LaunchedEffect(authState.accountType, paymentState.hasAttempt) {
        when (authState.accountType) {
            AccountType.INITIALIZING -> Unit
            AccountType.UNAUTHENTICATED -> {
                if (backStack.lastOrNull() !in setOf(Welcome, Login, Register)) {
                    bookingViewModel.reset()
                    flightsViewModel.reset()
                    paymentViewModel.reset()

                    backStack.clear()
                    backStack.add(Welcome)
                }
            }
            AccountType.GUEST, AccountType.LOGGED -> {
                if (paymentState.hasAttempt && backStack.lastOrNull() != Payment) {
                    navigateToSection(Payment)
                } else if (backStack.lastOrNull() in setOf(Welcome, Login, Register)) {
                    backStack.clear()
                    backStack.add(Home)
                }
            }
        }
    }

    IlicitanAirlinesTheme {
        if (authState.isInitializing) {
            SessionInitialization(error = authState.error, onRetry = authViewModel::restoreSession)
            return@IlicitanAirlinesTheme
        }

        CompositionLocalProvider(LocalTravelConfiguration provides configurationState.configuration) {
            Scaffold(
                topBar = {
                    AppHeaderBar(
                        user = user,
                        currentKey = currentKey,
                        onBack = ::navigateBack,
                        onLogout = authViewModel::logout,
                        onNavigateToSection = ::navigateToSection,
                        isLogged = authState.isLogged
                    )
                },
                bottomBar = {
                    if (!isScreenWithoutFooter) {
                        FooterBar(
                            items = FooterItems.get(authState.isLogged),
                            selectedKey = currentKey,
                            onSelect = ::navigateToSection,
                            onScreen = isHome
                        )
                    }
                },
                containerColor = if (isHome) Palette.darkBlack else Palette.white,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) {
                        AppSnackbar(data = it, type = (it.visuals as StatusSnackbarVisuals).type)
                    }
                }
            ) { innerPadding ->
                NavDisplay(
                    backStack = backStack,
                    onBack = ::navigateBack,
                    modifier = Modifier.padding(
                        start = innerPadding.calculateStartPadding(LocalLayoutDirection.current),
                        top = if (isScreenWithoutHeader) AppSpacing.p0 else innerPadding.calculateTopPadding(),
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
                                onForgotPassword = { navigateFrom(Login, ResetPassword) },
                                authViewModel = authViewModel
                            )
                        }
                        entry<Register> {
                            RegistrationScreen(
                                onLogin = { navigateFrom(Register, Login) },
                                onClose = ::navigateBack,
                                onForgotPassword = { navigateFrom(Register, ResetPassword) },
                                authViewModel = authViewModel
                            )
                        }
                        entry<ResetPassword> {
                            ResetPasswordScreen(
                                onClose = ::navigateBack,
                                authViewModel = authViewModel
                            )
                        }
                        entry<Home> {
                            HomeScreen(
                                user = user,
                                accountType = authState.accountType,
                                onRegister = {},
                                onAddFlight = {},
                                onSearch = { navigateToSection(Search) },
                                onReservations = { navigateToSection(Reservations) },
                                onCheckin = {},
                                onBoardingPasses = {},
                                onFlightStatus = { flightIata, departureDate ->
                                    navigateFrom(Home, StatusFlight(flightIata, departureDate.toString()))
                                },
                                onHelp = {}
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
                            ReservationsScreen(
                                onReservationClick = { navigateFrom(Reservations, ReservationDetail(it)) }
                            )
                        }
                        entry<ReservationDetail> { key ->
                            ReservationDetailScreen(
                                reservationId = key.reservationId,
                                onBack = ::navigateBack
                            )
                        }
                        entry<Profile> {
                            ProfileScreen(
                                user = user,
                                onChangePassword = { navigateFrom(Profile, ResetPassword) },
                                onSettings = { navigateToSection(Settings) }
                            )
                        }
                        entry<Settings> {
                            ConfigurationScreen(
                                viewModel = configurationViewModel,
                                isLogged = authState.isLogged,
                                isBusy = authState.isBusy,
                                onLogin = ::navigateToLogin,
                                onLogout = authViewModel::logout
                            )
                        }
                        entry<Flights> { key ->
                            FlightsScreen(
                                search = key,
                                bookingViewModel = bookingViewModel,
                                viewModel = flightsViewModel,
                                onNavigateToReturn = { navigateFrom(key, Flights(isReturn = true)) },
                                onNavigateToBaggages = { navigateFrom(key, Baggages) }
                            )
                        }
                        entry<Baggages> {
                            BaggagesScreen(
                                bookingViewModel = bookingViewModel,
                                onNavigateToSeats = {
                                    seatsViewModel.restoreSelection(bookingViewModel.uiState.value)
                                    navigateFrom(Baggages, Seats())
                                }
                            )
                        }
                        entry<Seats> { key ->
                            SeatsScreen(
                                search = key,
                                bookingViewModel = bookingViewModel,
                                viewModel = seatsViewModel,
                                onNavigateToReturn = { navigateFrom(key, Seats(isReturn = true)) },
                                onConfirm = { navigateFrom(key, Passengers) }
                            )
                        }
                        entry<Passengers> {
                            PassengersScreen(
                                user = user,
                                isLogged = authState.isLogged,
                                passengerTypes = bookingState.passengerTypes,
                                travelStartDate = bookingState.outboundDate,
                                travelEndDate = bookingState.travelEndDate,
                                confirmedPassengers = bookingState.confirmedPassengers,
                                onConfirm = {
                                    bookingViewModel.setPassengers(it)
                                    paymentViewModel.reset()
                                    navigateFrom(Passengers, Payment)
                                }
                            )
                        }
                        entry<Payment> {
                            PaymentScreen(
                                booking = bookingState,
                                viewModel = paymentViewModel,
                                onPendingExit = { navigateToSection(Home) },
                                onExit = { navigateToSection(Reservations) }
                            )
                        }
                        entry<StatusFlight> { key ->
                            StatusFlightScreen(
                                flightIata = key.flightIata,
                                departureDate = key.departureDate,
                                onBack = ::navigateBack
                            )
                        }
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun IlicitanAirlinesAppPreview() = IlicitanAirlinesApp()