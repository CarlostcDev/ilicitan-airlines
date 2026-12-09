package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.sections.SelectSeatCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing

@Composable
fun SeatsScreen(
    bookingViewModel: BookingViewModel,
    modifier: Modifier = Modifier,
    viewModel: SeatsViewModel = viewModel(),
    onSelectSeat: (FlightType) -> Unit = {},
    onConfirm: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()
    val outboundFlight = booking.outboundFlight ?: return
    val returnFlight = booking.inboundFlight

    if (booking.isRoundTrip && returnFlight == null) return

    LaunchedEffect(outboundFlight, returnFlight) {
        viewModel.restoreSelection(booking)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12),
        modifier = modifier.padding(AppSpacing.p12)
    ) {
        SelectSeatCard(
            icon = R.drawable.ic_flight_takeoff,
            originCity = outboundFlight.originCity,
            destinationCity = outboundFlight.destinationCity,
            onSelectSeat = { onSelectSeat(FlightType.OUTBOUND) },
            flightType = FlightType.OUTBOUND,
            onSelectRandomSeat = viewModel::onRandomSeat,
            onDeleteSeat = viewModel::onDeleteSeat,
            seatSelected = state.selectedSeatOutbound,
            isRandomSeat = state.selectedRandomOutbound
        )
        if (returnFlight != null) {
            SelectSeatCard(
                icon = R.drawable.ic_flight_land,
                originCity = returnFlight.originCity,
                destinationCity = returnFlight.destinationCity,
                onSelectSeat = { onSelectSeat(FlightType.INBOUND) },
                flightType = FlightType.INBOUND,
                onSelectRandomSeat = viewModel::onRandomSeat,
                onDeleteSeat = viewModel::onDeleteSeat,
                seatSelected = state.selectedSeatInbound,
                isRandomSeat = state.selectedRandomInbound
            )
        }
        AppButton(
            label = stringResource(R.string.confirm),
            onClick = {
                bookingViewModel.setSeats(
                    outbound = state.selectedSeatOutbound,
                    inbound = state.selectedSeatInbound,
                    randomOutbound = state.selectedRandomOutbound,
                    randomInbound = state.selectedRandomInbound
                )
                onConfirm()
            },
            enabled = state.isAllSelected(booking.isRoundTrip)
        )
    }
}