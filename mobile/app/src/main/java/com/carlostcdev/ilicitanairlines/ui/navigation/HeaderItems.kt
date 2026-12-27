package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.ui.components.layouts.BookingHeaderBar
import com.carlostcdev.ilicitanairlines.ui.components.layouts.HeaderBar
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.ui.screens.home.components.HeaderHome

@Composable
fun ScreenHeaderBar(
    currentKey: NavKey?,
    booking: BookingUiState,
    onBack: () -> Unit,
    user: UserAccountResponse?,
    isLogged: Boolean,
    onNavigateToLogin: () -> Unit,
    onProfile: () -> Unit,
    onLogout: () -> Unit,
) = when (currentKey) {
    is Home -> HeaderHome(user = user, isLogged = isLogged, onNavigateToLogin = onNavigateToLogin, onProfile = onProfile, onLogout = onLogout)
    is Reservations -> HeaderBar(onBack = null, title = stringResource(R.string.reservations), icon = R.drawable.ic_aircraft)
    is Profile -> HeaderBar(onBack = null, title = stringResource(R.string.profile), icon = R.drawable.ic_user)
    is Flights -> {
        val origin = if (currentKey.isReturn) booking.destinationAirport else booking.originAirport
        val destination = if (currentKey.isReturn) booking.originAirport else booking.destinationAirport
        BookingHeaderBar(
            onBack = onBack,
            title = stringResource(R.string.section_title, origin?.iataCode.orEmpty(), destination?.iataCode.orEmpty()),
            icon = if (currentKey.isReturn) R.drawable.ic_flight_land else R.drawable.ic_flight_takeoff,
            currentKey = currentKey
        )
    }
    is Baggages -> BookingHeaderBar(onBack = onBack, title = stringResource(R.string.baggage_title), icon = R.drawable.ic_baggage, currentKey = currentKey)
    is Seats -> BookingHeaderBar(onBack = onBack, title = stringResource(R.string.seats), icon = R.drawable.ic_seat, currentKey = currentKey)
    is SeatMap -> BookingHeaderBar(onBack = onBack, title = stringResource(R.string.seat_select), icon = R.drawable.ic_seat, currentKey = currentKey)
    is TravelResume -> BookingHeaderBar(onBack = onBack, title = stringResource(R.string.travel_resume), icon = R.drawable.ic_resume, currentKey = currentKey)
    is Passengers -> BookingHeaderBar(onBack = onBack, title = stringResource(R.string.passengers), icon = R.drawable.ic_id_card, currentKey = currentKey)
    is Payment -> BookingHeaderBar(onBack = onBack, title = stringResource(R.string.payment_title), icon = R.drawable.ic_credit_card, currentKey = currentKey)
    else -> {}
}
