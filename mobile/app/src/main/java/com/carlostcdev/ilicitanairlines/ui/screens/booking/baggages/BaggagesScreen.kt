package com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages.components.BaggageListCard
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun BaggagesScreen(
    bookingViewModel: BookingViewModel,
    modifier: Modifier = Modifier,
    viewModel: BaggagesViewModel = hiltViewModel(),
    onNavigateToSeats: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()
    val origin = booking.originAirport ?: return
    val destination = booking.destinationAirport ?: return

    when (state.baggageOptionsStatus) {
        RequestStatus.Idle, RequestStatus.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Palette.primary)
            }
        }

        RequestStatus.Error -> {
            Box(
                modifier = modifier.fillMaxSize().padding(AppSpacing.p12),
                contentAlignment = Alignment.Center
            ) {
                AppButton(
                    label = stringResource(R.string.retry),
                    onClick = viewModel::getBaggageOptions
                )
            }
        }

        is RequestStatus.Success -> {
            Column(
                modifier = modifier
                    .padding(start = AppSpacing.p8, end = AppSpacing.p8, bottom = AppSpacing.p12)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                BaggageListCard(
                    icon = R.drawable.ic_flight_takeoff,
                    originCity = origin.cityName,
                    destinationCity = destination.cityName,
                    description = stringResource(R.string.baggage_description),
                    baggages = state.baggages,
                    selectedBaggageIds = state.selectedOutboundBaggageIds,
                    onBaggageToggle = { baggage, checked -> viewModel.onBaggageToggle(baggage.id, checked, false) },
                    modifier = Modifier.padding(top = AppSpacing.p12)
                )
                if (booking.isRoundTrip) {
                    Separator()
                    BaggageListCard(
                        icon = R.drawable.ic_flight_land,
                        originCity = destination.cityName,
                        destinationCity = origin.cityName,
                        description = stringResource(R.string.baggage_description),
                        baggages = state.baggages,
                        selectedBaggageIds = state.selectedReturnBaggageIds,
                        onBaggageToggle = { baggage, checked -> viewModel.onBaggageToggle(baggage.id, checked, true) }
                    )
                }
                AppButton(
                    label = stringResource(R.string.next),
                    onClick = {
                        bookingViewModel.setBaggages(
                            outbound = state.selectedOutboundBaggages,
                            inbound = state.selectedReturnBaggages
                        )
                        onNavigateToSeats()
                    }
                )
                AppButton(
                    label = stringResource(R.string.reset),
                    onClick = viewModel::onResetSelectedBaggages,
                    enabled = state.hasSelectedExtras,
                    buttonType = AppButtonType.SECONDARY
                )
            }
        }
    }
}