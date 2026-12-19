package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.HeaderBar
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel

@Composable
fun ScreenHeaderBar(currentKey: NavKey?, bookingViewModel: BookingViewModel, onBack: () -> Unit) = when (currentKey) {
    is Reservations -> HeaderBar(onBack = onBack, title = stringResource(R.string.reservations), icon = R.drawable.ic_aircraft)
    is Profile -> HeaderBar(onBack = onBack, title = stringResource(R.string.profile), icon = R.drawable.ic_user)
    is Flights -> {
        val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()
        val origin = if (currentKey.isReturn) booking.destinationAirport else booking.originAirport
        val destination = if (currentKey.isReturn) booking.originAirport else booking.destinationAirport
        HeaderBar(
            onBack = onBack,
            title = stringResource(R.string.section_title, origin?.iataCode.orEmpty(), destination?.iataCode.orEmpty()),
            icon = if (currentKey.isReturn) R.drawable.ic_flight_land else R.drawable.ic_flight_takeoff
        )
    }
    is Baggages -> HeaderBar(onBack = onBack, title = stringResource(R.string.baggage_title), icon = R.drawable.ic_baggage)
    is Seats -> HeaderBar(onBack = onBack, title = stringResource(R.string.seats), icon = R.drawable.ic_seat)
    is SeatMap -> HeaderBar(onBack = onBack, title = stringResource(R.string.seat_select), icon = R.drawable.ic_seat)
    is TravelResume -> HeaderBar(onBack = onBack, title = stringResource(R.string.travel_resume), icon = R.drawable.ic_resume)
    else -> {}
}