package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.components.SelectSeatCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing

@Composable
fun SeatsScreen(
    bookingViewModel: BookingViewModel,
    viewModel: SeatsViewModel,
    modifier: Modifier = Modifier,
    onSelectSeat: (FlightType, Int) -> Unit = { _, _ -> },
    onConfirm: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()
    val outboundFlight = booking.outboundFlight ?: return
    val returnFlight = booking.inboundFlight
    if (booking.isRoundTrip && returnFlight == null) return

    Column(
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12),
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(AppSpacing.p12)
    ) {
        for (passengerNumber in 1..booking.totalPassengers) {
            Text(stringResource(R.string.passenger_number, passengerNumber))

            SelectSeatCard(
                icon = R.drawable.ic_flight_takeoff,
                originCity = outboundFlight.originCity,
                destinationCity = outboundFlight.destinationCity,
                onSelectSeat = { onSelectSeat(FlightType.OUTBOUND, passengerNumber) },
                flightType = FlightType.OUTBOUND,
                onSelectRandomSeat = { viewModel.onRandomSeat(it, passengerNumber) },
                onDeleteSeat = { viewModel.onDeleteSeat(it, passengerNumber) },
                seatSelected = state.seats.outbound[passengerNumber],
                isRandomSeat = state.seats.outbound.containsKey(passengerNumber) && state.seats.outbound[passengerNumber] == null
            )
            if (returnFlight != null) {
                SelectSeatCard(
                    icon = R.drawable.ic_flight_land,
                    originCity = returnFlight.originCity,
                    destinationCity = returnFlight.destinationCity,
                    onSelectSeat = { onSelectSeat(FlightType.INBOUND, passengerNumber) },
                    flightType = FlightType.INBOUND,
                    onSelectRandomSeat = { viewModel.onRandomSeat(it, passengerNumber) },
                    onDeleteSeat = { viewModel.onDeleteSeat(it, passengerNumber) },
                    seatSelected = state.seats.inbound[passengerNumber],
                    isRandomSeat = state.seats.inbound.containsKey(passengerNumber) && state.seats.inbound[passengerNumber] == null
                )
            }
        }
        AppButton(
            label = stringResource(R.string.confirm),
            onClick = {
                bookingViewModel.setSeats(state.seats)
                onConfirm()
            },
            enabled = state.isAllSelected(booking.totalPassengers, booking.isRoundTrip)
        )
    }
}