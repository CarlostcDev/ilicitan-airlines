package com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages.components.BaggageListCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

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

    LaunchedEffect(booking.baggages, booking.outboundFlight?.id, booking.inboundFlight?.id, booking.totalPassengers) {
        viewModel.restoreSelection(booking)
    }

    when (val status = state.baggageOptionsStatus) {
        RequestStatus.Idle, RequestStatus.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Palette.primary)
            }
        }

        is RequestStatus.Error -> {
            Box(
                modifier = modifier.fillMaxSize().padding(AppSpacing.p12),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    Text(stringResource(status.messageRes))
                    if (status.isRetryable) {
                        AppButton(
                            label = stringResource(R.string.retry),
                            onClick = viewModel::getBaggageOptions
                        )
                    }
                }
            }
        }

        is RequestStatus.Success -> {
            val assignments = state.toAssignments(booking.totalPassengers, booking.isRoundTrip)

            Column(
                modifier = modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = AppSpacing.p8, end = AppSpacing.p8, bottom = AppSpacing.p8),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    for (passengerNumber in 1..booking.totalPassengers) {
                        Text(stringResource(R.string.passenger_number, passengerNumber))

                        BaggageListCard(
                            icon = R.drawable.ic_flight_takeoff,
                            originCity = origin.cityName,
                            destinationCity = destination.cityName,
                            description = stringResource(R.string.baggage_description),
                            baggages = state.baggages,
                            selectedBaggageIds = state.selectedOutboundBaggageIds[passengerNumber].orEmpty(),
                            onBaggageToggle = { baggage, checked ->
                                viewModel.onBaggageToggle(baggage.id, checked, FlightType.OUTBOUND, passengerNumber)
                            }
                        )
                        if (booking.isRoundTrip) {
                            BaggageListCard(
                                icon = R.drawable.ic_flight_land,
                                originCity = destination.cityName,
                                destinationCity = origin.cityName,
                                description = stringResource(R.string.baggage_description),
                                baggages = state.baggages,
                                selectedBaggageIds = state.selectedReturnBaggageIds[passengerNumber].orEmpty(),
                                onBaggageToggle = { baggage, checked ->
                                    viewModel.onBaggageToggle(baggage.id, checked, FlightType.INBOUND, passengerNumber)
                                }
                            )
                        }
                        if (passengerNumber < booking.totalPassengers) {
                            Separator()
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = AppDimensions.shadow)
                        .background(Palette.white)
                        .padding(AppSpacing.p8),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    AppButton(
                        label = stringResource(R.string.next),
                        onClick = {
                            bookingViewModel.setBaggages(assignments)
                            onNavigateToSeats()
                        },
                        enabled = assignments.isComplete(booking.totalPassengers, booking.isRoundTrip)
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
}