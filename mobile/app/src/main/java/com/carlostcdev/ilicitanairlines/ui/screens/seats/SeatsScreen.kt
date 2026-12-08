package com.carlostcdev.ilicitanairlines.ui.screens.seats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.sections.SelectSeatCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing

@Composable
fun SeatsScreen(
    outboundFlight: Flight,
    returnFlight: Flight?,
    modifier: Modifier = Modifier,
    viewModel: SeatsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12),
        modifier = modifier.padding(AppSpacing.p12)
    ) {
        SelectSeatCard(
            icon = R.drawable.ic_flight_takeoff,
            originCity = outboundFlight.originCity,
            destinationCity = outboundFlight.destinationCity,
            onSelectSeat = {},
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
                onSelectSeat = {},
                flightType = FlightType.INBOUND,
                onSelectRandomSeat = viewModel::onRandomSeat,
                onDeleteSeat = viewModel::onDeleteSeat,
                seatSelected = state.selectedSeatInbound,
                isRandomSeat = state.selectedRandomInbound
            )
        }
        AppButton(
            label = stringResource(R.string.confirm),
            onClick = {},
            enabled = state.isAllSelected(returnFlight != null)
        )
    }
}