package com.carlostcdev.ilicitanairlines.ui.screens.seats

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.screens.flights.FlightsViewModel
import com.carlostcdev.ilicitanairlines.ui.sections.SelectSeatCard

@Composable
fun SeatsScreen(
    viewModel: SeatsViewModel = hiltViewModel<SeatsViewModel>(),
    flightsViewModel: FlightsViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val flightState by flightsViewModel.uiState.collectAsStateWithLifecycle()

    Column(

    ) {
        SelectSeatCard(
            icon = R.drawable.ic_flight_takeoff,
            originCity = flightState.selectedOutbound?.originCity ?: "",
            destinationCity = flightState.selectedOutbound?.destinationCity ?: "",
            description = "",
            onSelectSeat = {},
            onSelectRandomSeat = {},
            onDeleteSeat = viewModel::onDeleteSeat,
            seatSelected = state.selectedSeatOutbound,
            isRandomSeat = state.selectedRandomOutbound
        )
    }
}