package com.carlostcdev.ilicitanairlines.ui.screens.booking.flights

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.flights.components.FlightsContent
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing

@Composable
fun FlightsScreen(
    search: Flights,
    modifier: Modifier = Modifier,
    bookingViewModel: BookingViewModel,
    viewModel: FlightsViewModel,
    headerHeight: Dp = AppSpacing.p0,
    onNavigateToReturn: () -> Unit = {},
    onNavigateToBaggages: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(booking.originAirport, booking.destinationAirport, booking.outboundDate, booking.inboundDate, booking.travelType, booking.travelClass, booking.totalPassengers) {
        viewModel.ensureSearch(booking)
    }

    FlightsContent(
        state = state,
        booking = booking,
        isReturn = search.isReturn,
        headerHeight = headerHeight,
        onRetry = { viewModel.searchFlights(booking) },
        onFlightSelected = { flight ->
            if (search.isReturn) {
                bookingViewModel.uiState.value.outboundFlight?.let {
                    bookingViewModel.selectFlight(flight, flight.commercialFareId, isReturn = true)
                    onNavigateToBaggages()
                }
            } else {
                bookingViewModel.selectFlight(flight, flight.commercialFareId)
                if (booking.isRoundTrip) onNavigateToReturn()
                else onNavigateToBaggages()
            }
        },
        modifier = modifier
    )
}