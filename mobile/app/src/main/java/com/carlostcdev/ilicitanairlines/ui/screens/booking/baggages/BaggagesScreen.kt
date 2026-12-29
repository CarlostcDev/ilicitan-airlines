package com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.containers.BaggageCard
import com.carlostcdev.ilicitanairlines.ui.components.sheets.SheetTemplate
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages.components.BaggageSelectionContent
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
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
    val directSelection = booking.directBaggageSelection

    LaunchedEffect(viewModel) {
        if (state.baggageOptionsStatus == RequestStatus.Idle) viewModel.getBaggageOptions(booking)
    }

    val status = state.baggageOptionsStatus

    when {
        status == RequestStatus.Idle || status == RequestStatus.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Palette.primary)
            }
        }

        status is RequestStatus.Error || state.baggages.none { it.isIncluded } -> {
            val error = status as? RequestStatus.Error

            Column(
                modifier = modifier.fillMaxSize().padding(AppSpacing.p16),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12, Alignment.CenterVertically)
            ) {
                Text(stringResource(error?.messageRes ?: R.string.baggage_unavailable))
                if (error?.isRetryable != false) {
                    AppButton(
                        label = stringResource(R.string.retry),
                        onClick = { viewModel.getBaggageOptions(booking) }
                    )
                }
            }
        }

        else -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(Palette.secondaryBlack.copy(alpha = 0.035f).compositeOver(Palette.white))
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(AppSpacing.p12),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.p4, vertical = AppSpacing.p12),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.padding(end = AppSpacing.p8),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                        ) {
                            Text(
                                text = origin.cityName,
                                modifier = Modifier.weight(1f, fill = false),
                                fontSize = AppTextSizes.t18,
                                fontWeight = FontWeight.Bold,
                                color = Palette.secondaryBlack
                            )
                            Icon(
                                painter = painterResource(R.drawable.ic_aircraft),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier.size(AppDimensions.ic20).rotate(90f)
                            )
                            Text(
                                text = destination.cityName,
                                modifier = Modifier.weight(1f, fill = false),
                                fontSize = AppTextSizes.t18,
                                fontWeight = FontWeight.Bold,
                                color = Palette.secondaryBlack
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_user),
                                contentDescription = null,
                                tint = Palette.lightBlack,
                                modifier = Modifier.size(AppDimensions.ic18)
                            )
                            Text(
                                text = pluralStringResource(
                                    R.plurals.baggage_passengers,
                                    booking.totalPassengers,
                                    booking.totalPassengers
                                ),
                                fontSize = AppTextSizes.t14,
                                fontWeight = FontWeight.Medium,
                                color = Palette.lightBlack
                            )
                        }
                    }
                    state.baggages.forEach { baggage ->
                        val selection = state.selections[baggage.id]

                        BaggageCard(
                            baggage = baggage,
                            outboundCount = selection?.outbound.orEmpty().size,
                            inboundCount = if (booking.isRoundTrip) selection?.inbound.orEmpty().size else null,
                            directSelection = directSelection,
                            onClick = { viewModel.onBaggageClick(baggage, directSelection) }
                        )
                    }
                }
                HorizontalDivider(color = Palette.silverGray)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Palette.white)
                        .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p12),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.baggage_total),
                            modifier = Modifier.weight(1f),
                            fontSize = AppTextSizes.t14,
                            fontWeight = FontWeight.Medium,
                            color = Palette.lightBlack
                        )
                        Text(
                            text = stringResource(R.string.baggage_price, state.total),
                            fontSize = AppTextSizes.t20,
                            fontWeight = FontWeight.Bold,
                            color = Palette.secondaryBlack
                        )
                    }
                    AppButton(
                        label = stringResource(R.string.baggage_continue),
                        onClick = {
                            bookingViewModel.setBaggages(state.toAssignments(booking.totalPassengers, booking.isRoundTrip))
                            onNavigateToSeats()
                        }
                    )
                }
            }

            state.draft?.let { draft ->
                SheetTemplate(
                    onDismiss = viewModel::onDismissSelection
                ) { closeSheet ->
                    BaggageSelectionContent(
                        selection = draft,
                        totalPassengers = booking.totalPassengers,
                        isRoundTrip = booking.isRoundTrip,
                        onToggle = viewModel::onTogglePassengers,
                        onClose = closeSheet,
                        onSave = {
                            viewModel.onSaveSelection()
                            closeSheet()
                        }
                    )
                }
            }
        }
    }
}