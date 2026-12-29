package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.SeatAssignments
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.navigation.Seats
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.components.SeatMapCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

@Composable
fun SeatsScreen(
    search: Seats,
    bookingViewModel: BookingViewModel,
    viewModel: SeatsViewModel,
    modifier: Modifier = Modifier,
    onNavigateToReturn: () -> Unit = {},
    onConfirm: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()
    val flightType = if (search.isReturn) FlightType.INBOUND else FlightType.OUTBOUND
    val flight = booking[flightType] ?: return

    LaunchedEffect(flightType, flight.id) {
        viewModel.loadSeatMap(flightType)
    }

    SeatsContent(
        state = state,
        flightType = flightType,
        onChangePassenger = { viewModel.onChangePassenger(flightType, it) },
        onSelectSeat = { viewModel.onSelectSeat(flightType, it) },
        onRandomSeat = { viewModel.onRandomSeat(flightType) },
        onRetry = { viewModel.retrySeatMap(flightType) },
        onContinue = {
            val current = viewModel.uiState.value
            if (current.canContinue(flightType)) {
                if (current.hasNextFlight(flightType)) {
                    onNavigateToReturn()
                } else {
                    bookingViewModel.setSeats(current.seats)
                    onConfirm()
                }
            }
        },
        modifier = modifier
    )
}

@Composable
private fun SeatsContent(
    state: SeatsUiState,
    flightType: FlightType,
    onChangePassenger: (Int) -> Unit,
    onSelectSeat: (Long) -> Unit,
    onRandomSeat: () -> Unit,
    onRetry: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val passengerNumber = state.passengerNumber(flightType)
    val currentSeats = state.seats[flightType]
    val selectedSeat = currentSeats[passengerNumber]
    val multiplePassengers = state.totalPassengers > 1

    Column(modifier = modifier.fillMaxSize().background(Palette.white)) {
        if (multiplePassengers) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p8)
            ) {
                val visible = state.totalPassengers.coerceAtMost(3)
                val width = maxOf(
                    AppDimensions.s80 + AppSpacing.p32,
                    (maxWidth - AppSpacing.p8 * (visible - 1)) / visible
                )
                val passengerListState = rememberLazyListState()

                LaunchedEffect(passengerNumber) {
                    val index = passengerNumber - 1
                    if (passengerListState.layoutInfo.visibleItemsInfo.none { it.index == index }) {
                        passengerListState.animateScrollToItem(index)
                    }
                }

                LazyRow(
                    state = passengerListState,
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    items(items = (1..state.totalPassengers).toList(), key = { it }) { number ->
                        val active = passengerNumber == number
                        val seat = currentSeats[number]
                        val price = if (seat == null || seat.price == 0.0) stringResource(R.string.free)
                        else stringResource(R.string.price, seat.price)

                        Column(
                            modifier = Modifier
                                .width(width)
                                .clip(AppShapes.b10)
                                .background(if (active) Palette.primary else Palette.white)
                                .border(AppDimensions.bw1, if (active) Palette.primary else Palette.silverGray, AppShapes.b10)
                                .selectable(
                                    selected = active,
                                    role = Role.Tab,
                                    onClick = { onChangePassenger(number) }
                                )
                                .padding(horizontal = AppSpacing.p4, vertical = AppSpacing.p4),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.passenger_number, number),
                                fontSize = AppTextSizes.t12,
                                color = if (active) Palette.white else Palette.lightBlack,
                                maxLines = 1
                            )
                            Text(
                                text = stringResource(R.string.seat_accessibility, seat?.value ?: stringResource(R.string.seat_auto_short), price),
                                fontSize = AppTextSizes.t14,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Palette.white else Palette.primary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (flightType in state.changedFlights) {
            Text(
                text = stringResource(R.string.seat_unavailable),
                modifier = Modifier.padding(horizontal = AppSpacing.p12),
                color = Palette.error,
                fontSize = AppTextSizes.t12
            )
        }

        when (val status = state.seatMapStatus(flightType)) {
            RequestStatus.Idle, RequestStatus.Loading -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Palette.primary)
                }
            }

            is RequestStatus.Error -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(AppSpacing.p16),
                    contentAlignment = Alignment.Center
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)) {
                        Text(
                            text = stringResource(status.messageRes),
                            color = Palette.error
                        )
                        if (status.isRetryable) {
                            AppButton(label = stringResource(R.string.retry), onClick = onRetry)
                        }
                    }
                }
            }

            is RequestStatus.Success -> {
                SeatMapCard(
                    seatMap = status.data,
                    seatOwners = state.seatOwners(flightType),
                    passengerNumber = passengerNumber,
                    showGroup = multiplePassengers,
                    onSelectSeat = onSelectSeat,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }

        HorizontalDivider(color = Palette.silverGray)

        Column(
            modifier = Modifier.fillMaxWidth().background(Palette.white).padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p8),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedSeat?.let { stringResource(R.string.seat_selected, it.value) }
                            ?: stringResource(R.string.select_random_seat),
                        fontSize = AppTextSizes.t14,
                        color = Palette.lightBlack
                    )
                    Text(
                        text = if (selectedSeat == null || selectedSeat.price == 0.0) stringResource(R.string.free)
                        else stringResource(R.string.price, selectedSeat.price),
                        fontSize = AppTextSizes.t18,
                        fontWeight = FontWeight.Bold,
                        color = Palette.secondaryBlack
                    )
                }
                if (multiplePassengers || state.isRoundTrip) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(if (state.isRoundTrip) R.string.seat_total_round_trip else R.string.seat_total),
                            fontSize = AppTextSizes.t14,
                            color = Palette.lightBlack
                        )
                        Text(
                            text = stringResource(R.string.price, state.totalPrice),
                            fontSize = AppTextSizes.t20,
                            fontWeight = FontWeight.Bold,
                            color = Palette.secondaryBlack
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppButton(
                    label = stringResource(R.string.seat_automatic_button),
                    buttonType = AppButtonType.SECONDARY,
                    onClick = onRandomSeat,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    label = stringResource(if (state.hasNextFlight(flightType)) R.string.next else R.string.confirm),
                    onClick = onContinue,
                    enabled = state.canContinue(flightType),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 760, locale = "es")
@Composable
private fun SeatsContentPreview() {
    val seats = (9..32).flatMap { row ->
        "ABCDEFGHJK".map { letter ->
            SeatResponse(
                id = (row * 100 + letter.code).toLong(),
                number = row,
                letter = letter,
                value = "$row$letter",
                price = if (row <= 12) 19.99 else 14.99,
                available = row == 12 || (row + letter.code) % 4 != 0
            )
        }
    }
    val assignments = (1..4).associateWith { number ->
        if (number <= 2) {
            val seat = seats.first { it.number == 12 && it.letter == 'A' + (number - 1) }
            Seat(seat.id, seat.number, seat.letter, "ECONOMY", seat.price)
        } else null
    }

    IlicitanAirlinesTheme {
        SeatsContent(
            state = SeatsUiState(
                totalPassengers = 4,
                isRoundTrip = true,
                activePassengers = mapOf(FlightType.OUTBOUND to 2),
                seats = SeatAssignments(outbound = assignments, inbound = (1..4).associateWith { null }),
                seatMaps = mapOf(FlightType.OUTBOUND to RequestStatus.Success(SeatMapResponse(9, 32, 'K', seats)))
            ),
            flightType = FlightType.OUTBOUND,
            onChangePassenger = {},
            onSelectSeat = {},
            onRandomSeat = {},
            onRetry = {},
            onContinue = {}
        )
    }
}
