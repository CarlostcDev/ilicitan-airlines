package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.ui.components.layouts.BookingHeaderBar
import com.carlostcdev.ilicitanairlines.ui.components.layouts.HeaderBar
import com.carlostcdev.ilicitanairlines.ui.components.layouts.HeaderHome
import com.carlostcdev.ilicitanairlines.ui.components.others.UserMenu
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun ScreenHeaderBar(
    currentKey: NavKey?,
    booking: BookingUiState,
    onBack: () -> Unit,
    user: UserAccountResponse?,
    isLogged: Boolean,
    onNavigateToLogin: () -> Unit,
    onProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val [title, icon] = when (currentKey) {
        is Home -> return HeaderHome(
            user = user,
            isLogged = isLogged,
            onNavigateToLogin = onNavigateToLogin,
            onProfile = onProfile,
            onLogout = onLogout
        )
        is Reservations -> return HeaderBar(
            onBack = null,
            title = stringResource(R.string.reservations),
            trailingContent = {
                UserMenu(
                    user = user,
                    isLogged = isLogged,
                    onNavigateToLogin = onNavigateToLogin,
                    onProfile = onProfile,
                    onLogout = onLogout,
                    borderColor = Palette.transparentSecondary
                )
            }
        )
        is Profile -> return HeaderBar(onBack = null, title = stringResource(R.string.profile), icon = R.drawable.ic_user)
        is Flights -> {
            val origin = if (currentKey.isReturn) booking.destinationAirport else booking.originAirport
            val destination = if (currentKey.isReturn) booking.originAirport else booking.destinationAirport

            stringResource(R.string.section_title, origin?.iataCode.orEmpty(), destination?.iataCode.orEmpty()) to
                    if (currentKey.isReturn) R.drawable.ic_flight_land else R.drawable.ic_flight_takeoff
        }
        is Baggages -> stringResource(R.string.baggage_title) to R.drawable.ic_baggage
        is Seats -> stringResource(R.string.seats) to R.drawable.ic_seat
        is SeatMap -> stringResource(R.string.seat_select) to R.drawable.ic_seat
        is TravelResume -> stringResource(R.string.travel_resume) to R.drawable.ic_resume
        is Passengers -> stringResource(R.string.passengers) to R.drawable.ic_id_card
        is Payment -> stringResource(R.string.payment_title) to R.drawable.ic_credit_card
        else -> return
    }

    BookingHeaderBar(
        onBack = onBack,
        title = title,
        icon = icon,
        currentKey = currentKey
    )
}