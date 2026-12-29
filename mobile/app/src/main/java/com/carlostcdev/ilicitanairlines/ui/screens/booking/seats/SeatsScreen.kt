package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.SeatAssignments
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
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
    bookingViewModel: BookingViewModel,
    viewModel: SeatsViewModel,
    modifier: Modifier = Modifier,
    onConfirm: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()
    val flight = booking[state.flightType] ?: return

    SeatsContent(
        state = state,
        origin = flight.originCode,
        destination = flight.destinationCode,
        aircraft = flight.aircraftModel,
        cabin = flight.fare.cabinClassCode,
        onChangePassenger = viewModel::onChangePassenger,
        onSelectSeat = viewModel::onSelectSeat,
        onRandomSeat = viewModel::onRandomSeat,
        onRetry = viewModel::retrySeatMap,
        onContinue = {
            val current = viewModel.uiState.value
            if (current.canContinue) {
                if (current.hasNextFlight) {
                    viewModel.onNextFlight()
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
    origin: String,
    destination: String,
    aircraft: String,
    cabin: String,
    onChangePassenger: (Int) -> Unit,
    onSelectSeat: (Long) -> Unit,
    onRandomSeat: () -> Unit,
    onRetry: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val direction = stringResource(if (state.flightType == FlightType.OUTBOUND) R.string.outbound else R.string.inbound)
    val selectedSeat = state.selectedSeat
    val isAutomatic = selectedSeat == null
    val multiplePassengers = state.totalPassengers > 1
    val stateHolder = rememberSaveableStateHolder()

    Column(
        modifier = modifier.fillMaxSize().background(Palette.white)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p8),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Palette.secondaryBlack, AppShapes.b10)
                    .padding(AppSpacing.p12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Text(
                    text = direction.uppercase(),
                    fontSize = AppTextSizes.t12,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.white
                )
                Text(
                    text = origin,
                    fontSize = AppTextSizes.t16,
                    fontWeight = FontWeight.Bold,
                    color = Palette.white
                )
                Icon(
                    painter = painterResource(R.drawable.ic_aircraft),
                    contentDescription = null,
                    tint = Palette.white,
                    modifier = Modifier.size(AppDimensions.ic18).rotate(90f)
                )
                Text(
                    text = destination,
                    fontSize = AppTextSizes.t16,
                    fontWeight = FontWeight.Bold,
                    color = Palette.white
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = aircraft,
                        fontSize = AppTextSizes.t12,
                        color = Palette.white,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!multiplePassengers) {
                        Text(
                            text = cabin.uppercase(),
                            fontSize = AppTextSizes.t12,
                            fontWeight = FontWeight.SemiBold,
                            color = Palette.white
                        )
                    }
                }
            }

            if (multiplePassengers) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.seat_passenger_progress, state.passengerNumber, state.totalPassengers),
                        color = Palette.secondaryBlack,
                        fontSize = AppTextSizes.t16,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = cabin.uppercase(),
                        color = Palette.primary,
                        fontSize = AppTextSizes.t14,
                        fontWeight = FontWeight.Bold
                    )
                }
                stateHolder.SaveableStateProvider("passengers_${state.flightType.name}") {
                    val passengerListState = rememberLazyListState()
                    LaunchedEffect(state.passengerNumber) {
                        val index = state.passengerNumber - 1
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
                            val active = state.passengerNumber == number
                            val seat = state.currentSeats[number]

                            Column(
                                modifier = Modifier
                                    .width(AppDimensions.s80)
                                    .clip(AppShapes.b10)
                                    .background(if (active) Palette.primary else Palette.white)
                                    .border(AppDimensions.bw1, if (active) Palette.primary else Palette.silverGray, AppShapes.b10)
                                    .selectable(
                                        selected = active,
                                        role = Role.Tab,
                                        onClick = { onChangePassenger(number) }
                                    )
                                    .padding(horizontal = AppSpacing.p4, vertical = AppSpacing.p8),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(R.string.passenger_number, number),
                                    fontSize = AppTextSizes.t12,
                                    color = if (active) Palette.white else Palette.lightBlack,
                                    maxLines = 1
                                )
                                Text(
                                    text = seat?.value ?: stringResource(R.string.seat_auto_short),
                                    fontSize = AppTextSizes.t16,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Palette.white else if (seat != null) Palette.primary else Palette.blackGray
                                )
                            }
                        }
                    }
                }
            }

            if (state.flightType in state.changedFlights) {
                Text(
                    text = stringResource(R.string.seat_unavailable),
                    color = Palette.error,
                    fontSize = AppTextSizes.t12
                )
            }
        }

        when (val status = state.seatMapStatus) {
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
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    stateHolder.SaveableStateProvider("map_${state.flightType.name}") {
                        SeatMapCard(
                            seatMap = status.data,
                            seatOwners = state.seatOwners,
                            passengerNumber = state.passengerNumber,
                            showGroup = multiplePassengers,
                            onSelectSeat = onSelectSeat,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Palette.silverGray)

        Column(
            modifier = Modifier.fillMaxWidth().background(Palette.white).padding(AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppShapes.b10)
                    .background(if (isAutomatic) Palette.lightGray else Palette.white)
                    .border(AppDimensions.bw1, if (isAutomatic) Palette.primary else Palette.silverGray, AppShapes.b10)
                    .selectable(
                        selected = isAutomatic,
                        role = Role.RadioButton,
                        onClick = onRandomSeat
                    )
                    .padding(AppSpacing.p12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Icon(
                    painter = painterResource(if (isAutomatic) R.drawable.ic_check else R.drawable.ic_seat),
                    contentDescription = null,
                    tint = Palette.primary,
                    modifier = Modifier.size(AppDimensions.ic20)
                )
                Text(
                    text = stringResource(R.string.select_random_seat),
                    modifier = Modifier.weight(1f),
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.secondaryBlack
                )
                Text(
                    text = stringResource(R.string.free),
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Text(
                    text = selectedSeat?.value ?: stringResource(R.string.seat_auto_short),
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.Bold,
                    color = Palette.secondaryBlack
                )
                Column(modifier = Modifier.weight(1f)) {
                    if (multiplePassengers) {
                        Text(
                            text = stringResource(R.string.passenger_number, state.passengerNumber),
                            fontSize = AppTextSizes.t14,
                            fontWeight = FontWeight.Medium,
                            color = Palette.black
                        )
                    }
                    Text(
                        text = stringResource(R.string.booking_flight_direction, cabin, direction),
                        fontSize = AppTextSizes.t12,
                        color = Palette.lightBlack
                    )
                }
                Text(
                    text = if (selectedSeat == null || selectedSeat.price == 0.0) stringResource(R.string.free)
                    else stringResource(R.string.price, selectedSeat.price),
                    fontSize = AppTextSizes.t18,
                    fontWeight = FontWeight.Bold,
                    color = Palette.secondaryBlack
                )
            }

            if (multiplePassengers || state.isRoundTrip) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.seat_total),
                        fontSize = AppTextSizes.t14,
                        color = Palette.lightBlack
                    )
                    Text(
                        text = stringResource(R.string.price, state.totalPrice),
                        fontSize = AppTextSizes.t18,
                        fontWeight = FontWeight.Bold,
                        color = Palette.secondaryBlack
                    )
                }
            }

            AppButton(
                label = stringResource(if (state.hasNextFlight) R.string.seat_continue_return else R.string.seat_confirm),
                onClick = onContinue,
                enabled = state.canContinue
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 760, locale = "es")
@Composable
private fun SeatsContentPreview() {
    val seats = (9..32).flatMap { row ->
        ('A'..'F').map { letter ->
            SeatResponse(
                id = (row * 100 + letter.code).toLong(),
                number = row,
                letter = letter,
                value = "$row$letter",
                price = 19.99,
                available = row == 12 || (row + letter.code) % 4 != 0
            )
        }
    }
    val assignments = (1..8).associateWith { number ->
        if (number <= 3) {
            val seat = seats.first { it.number == 12 && it.letter == 'A' + (number - 1) }
            Seat(seat.id, seat.number, seat.letter, "ECONOMY", seat.price)
        } else null
    }

    IlicitanAirlinesTheme {
        SeatsContent(
            state = SeatsUiState(
                totalPassengers = 8,
                isRoundTrip = true,
                activePassengers = mapOf(FlightType.OUTBOUND to 3),
                seats = SeatAssignments(outbound = assignments, inbound = (1..8).associateWith { null }),
                seatMaps = mapOf(FlightType.OUTBOUND to RequestStatus.Success(SeatMapResponse(9, 32, 'F', seats)))
            ),
            origin = "MAD",
            destination = "ALC",
            aircraft = "Airbus A321neo",
            cabin = "Economy",
            onChangePassenger = {},
            onSelectSeat = {},
            onRandomSeat = {},
            onRetry = {},
            onContinue = {}
        )
    }
}
