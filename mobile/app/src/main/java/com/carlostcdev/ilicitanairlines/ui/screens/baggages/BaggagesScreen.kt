package com.carlostcdev.ilicitanairlines.ui.screens.baggages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.navigation.Baggages
import com.carlostcdev.ilicitanairlines.ui.sections.BaggageListCard
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing

@Composable
fun BaggagesScreen(
    baggages: Baggages,
    modifier: Modifier = Modifier,
    viewModel: BaggagesViewModel = hiltViewModel(),
    onNavigateToSeats: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val baggageOptions = (state.baggageOptionsStatus as? RequestStatus.Success)?.data.orEmpty()
    val includedIds = baggageOptions.filter { it.price == 0.0 }.map { it.id }.toSet()
    val baggageList = baggageOptions.map {
        Baggage(
            id = it.id, name = it.name, type = it.type, weight = it.weight, height = it.height,
            width = it.width, length = it.length, price = it.price, included = it.price == 0.0
        )
    }

    Column(
        modifier = modifier
            .padding(start = AppSpacing.p8, end = AppSpacing.p8, bottom = AppSpacing.p12)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        BaggageListCard(
            icon = R.drawable.ic_flight_takeoff,
            originCity = baggages.originCity,
            destinationCity = baggages.destinationCity,
            description = stringResource(R.string.baggage_description),
            baggages = baggageList,
            selectedBaggageIds = state.selectedOutboundBaggageIds,
            onBaggageToggle = { baggage, checked -> viewModel.onBaggageToggle(baggage.id, checked, false) },
            modifier = Modifier.padding(top = AppSpacing.p12)
        )
        if (baggages.isRoundTrip) {
            Separator()
            BaggageListCard(
                icon = R.drawable.ic_flight_land,
                originCity = baggages.destinationCity,
                destinationCity = baggages.originCity,
                description = stringResource(R.string.baggage_description),
                baggages = baggageList,
                selectedBaggageIds = state.selectedReturnBaggageIds,
                onBaggageToggle = { baggage, checked -> viewModel.onBaggageToggle(baggage.id, checked, true) }
            )
        }
        AppButton(
            label = stringResource(R.string.next),
            onClick = onNavigateToSeats,
        )
        AppButton(
            label = stringResource(R.string.reset),
            onClick = viewModel::onResetSelectedBaggages,
            enabled = state.selectedOutboundBaggageIds.any { it !in includedIds } ||
                    state.selectedReturnBaggageIds.any { it !in includedIds },
            buttonType = AppButtonType.SECONDARY
        )
    }
}