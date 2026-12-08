package com.carlostcdev.ilicitanairlines.ui.screens.seats

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.ui.sections.SelectSeatCard

@Composable
fun SeatsScreen(
    viewModel: SeatsViewModel = SeatsViewModel(),
    outboundFlight: Flight,
    returnFlight: Flight?
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(

    ) {
        SelectSeatCard(
            icon = R.drawable.ic_flight_takeoff,
            originCity = outboundFlight.originCity,
            destinationCity = outboundFlight.destinationCity,
            description = "",
            onSelectSeat = {},
            onSelectRandomSeat = {},
            onDeleteSeat = viewModel::onDeleteSeat,
            seatSelected = state.selectedSeatOutbound,
            isRandomSeat = state.selectedRandomOutbound
        )
        if (returnFlight != null) {
            SelectSeatCard(
                icon = R.drawable.ic_flight_takeoff,
                originCity = returnFlight.originCity,
                destinationCity = returnFlight.destinationCity,
                description = "",
                onSelectSeat = {},
                onSelectRandomSeat = {},
                onDeleteSeat = viewModel::onDeleteSeat,
                seatSelected = state.selectedSeatOutbound,
                isRandomSeat = state.selectedRandomOutbound
            )
        }
    }
}