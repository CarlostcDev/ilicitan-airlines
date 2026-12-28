package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.seatmap

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.SeatsViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.components.SeatMapCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.mappers.toSeat
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import java.util.Locale

@Composable
fun SeatMapScreen(
    bookingViewModel: BookingViewModel,
    flightType: FlightType,
    passengerNumber: Int,
    onConfirm: (Seat) -> Unit,
    seatsViewModel: SeatsViewModel,
    modifier: Modifier = Modifier,
    viewModel: SeatMapViewModel = hiltViewModel()
) {
    val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()
    val seatsState by seatsViewModel.uiState.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val flight = when (flightType) {
        FlightType.OUTBOUND -> booking.outboundFlight
        FlightType.INBOUND -> booking.inboundFlight
    } ?: return
    val previousSeat = seatsState.seats[flightType][passengerNumber]
    val occupiedSeatIds = seatsState.seats[flightType].filterKeys { it != passengerNumber }.values.filterNotNull().map { it.flightSeatId }.toSet()
    val cabinClass = booking.travelClass
    val color = seatsState.getColor(cabinClass)

    LaunchedEffect(flight.id, cabinClass, passengerNumber) {
        viewModel.getSeatMap(flight.id, cabinClass, previousSeat?.flightSeatId)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AppSpacing.p12),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        when (val status = state.seatMapStatus) {
            RequestStatus.Idle, RequestStatus.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Palette.primary)
                }
            }
            is RequestStatus.Error -> {
                Text(stringResource(status.messageRes))
                if (status.isRetryable) {
                    AppButton(
                        label = stringResource(R.string.retry),
                        onClick = {
                            viewModel.getSeatMap(flight.id, cabinClass, previousSeat?.flightSeatId)
                        }
                    )
                }
            }
            is RequestStatus.Success -> {
                val seatMap = status.data
                val selectedSeat = state.selectedSeat?.takeUnless { it.id in occupiedSeatIds }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.b15,
                    colors = CardDefaults.cardColors(containerColor = Palette.white),
                    elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppSpacing.p12),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf(
                            Triple(stringResource(cabinClass.title), seatMap.price, color),
                            Triple("Ocupado", 0.0, Palette.silverGray)
                        ).forEach { [name, price, seatColor] ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                            ) {
                                Surface(
                                    shape = AppShapes.b5,
                                    color = seatColor,
                                    modifier = Modifier.size(AppDimensions.ic28)
                                ) {}
                                Column {
                                    Text(
                                        text = name.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) },
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = stringResource(R.string.price, price),
                                        fontSize = AppTextSizes.t12
                                    )
                                }
                            }
                        }
                    }
                }
                SeatMapCard(
                    seats = seatMap.seats.filterNot { it.id in occupiedSeatIds },
                    minRow = seatMap.minRow,
                    maxRow = seatMap.maxRow,
                    maxColumn = seatMap.maxColumn,
                    selectedSeat = selectedSeat,
                    onSelectSeat = viewModel::onSelectSeat,
                    color = color,
                    modifier = Modifier.weight(1f)
                )
                state.selectedSeat?.let { seat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(AppDimensions.shadow, AppShapes.b15)
                            .clip(AppShapes.b15)
                            .background(Palette.white)
                            .padding(AppSpacing.p12),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.seat_selected_click),
                            fontSize = AppTextSizes.t18,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = seat.value,
                                fontSize = AppTextSizes.t18,
                                fontWeight = FontWeight.SemiBold,
                                color = Palette.primary
                            )
                            Text(
                                text = stringResource(R.string.price_added, seatMap.price)
                            )
                        }
                    }
                }
                AppButton(
                    label = stringResource(R.string.seat_select),
                    enabled = state.selectedSeat != null,
                    onClick = {
                        state.selectedSeat?.let {
                            onConfirm(it.toSeat(cabinClass, seatMap.price))
                        }
                    }
                )
            }
        }
    }
}