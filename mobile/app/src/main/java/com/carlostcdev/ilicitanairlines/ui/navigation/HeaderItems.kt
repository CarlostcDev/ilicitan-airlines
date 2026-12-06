package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.HeaderBar

@Composable
fun ScreenHeaderBar(currentKey: NavKey?, onBack: () -> Unit) = when (currentKey) {
    is Reservations -> HeaderBar(onBack = onBack, title = stringResource(R.string.reservations), icon = R.drawable.ic_aircraft)
    is Search -> HeaderBar(onBack = onBack, title = stringResource(R.string.search), icon = R.drawable.ic_search)
    is Profile -> HeaderBar(onBack = onBack, title = stringResource(R.string.profile), icon = R.drawable.ic_user)
    is Flights -> {
        val origin = if (currentKey.isReturn) currentKey.destinationAirport else currentKey.originAirport
        val destination = if (currentKey.isReturn) currentKey.originAirport else currentKey.destinationAirport
        HeaderBar(
            onBack = onBack,
            title = stringResource(R.string.section_title, origin.iataCode, destination.iataCode),
            icon = if (currentKey.isReturn) R.drawable.ic_flight_land else R.drawable.ic_flight_takeoff
        )
    }
    is Baggages -> HeaderBar(onBack = onBack, title = stringResource(R.string.baggage_title), icon = R.drawable.ic_baggage)
    else -> {}
}