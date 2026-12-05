package com.carlostcdev.ilicitanairlines.ui.screens.baggages

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.ui.navigation.Baggages
import com.carlostcdev.ilicitanairlines.ui.sections.BaggageListCard
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus

@Composable
fun BaggagesScreen(
    baggages: Baggages,
    modifier: Modifier = Modifier,
    viewModel: BaggagesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val baggageOptions = (state.baggageOptionsStatus as? RequestStatus.Success)?.data.orEmpty()
    val baggageList = baggageOptions.map {
        Baggage(
            id = it.id, name = it.name, type = it.type, weight = it.weight, height = it.height,
            width = it.width, length = it.length, price = it.price, included = it.price == 0.0
        )
    }

    Column(
        modifier = modifier
    ) {
        BaggageListCard(
            icon = R.drawable.ic_flight_takeoff,
            originIataCode = baggages.originIataCode,
            destinationIataCode = baggages.destinationIataCode,
            description = stringResource(R.string.baggage_description),
            baggages = baggageList,
            selectedBaggageIds = state.selectedOutboundBaggageIds,
            onBaggageToggle = { baggage, checked -> viewModel.onBaggageToggle(baggage.id, checked, false) }
        )
        if (baggages.isRoundTrip) {
            BaggageListCard(
                icon = R.drawable.ic_flight_land,
                originIataCode = baggages.destinationIataCode,
                destinationIataCode = baggages.originIataCode,
                description = stringResource(R.string.baggage_description),
                baggages = baggageList,
                selectedBaggageIds = state.selectedReturnBaggageIds,
                onBaggageToggle = { baggage, checked -> viewModel.onBaggageToggle(baggage.id, checked, true) }
            )
        }
    }
}