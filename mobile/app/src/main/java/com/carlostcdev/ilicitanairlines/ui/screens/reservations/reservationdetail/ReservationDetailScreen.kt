package com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationFlightResponse
import com.carlostcdev.ilicitanairlines.model.enums.RefundStatus
import com.carlostcdev.ilicitanairlines.model.enums.ReservationFlightStatus
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.ui.components.buttons.ActionButton
import com.carlostcdev.ilicitanairlines.ui.components.buttons.ActionButtonType
import com.carlostcdev.ilicitanairlines.ui.components.others.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.components.sheets.SheetTemplate
import com.carlostcdev.ilicitanairlines.ui.screens.reservations.components.ApiDataContent
import com.carlostcdev.ilicitanairlines.ui.screens.reservations.components.BoardingPassContent
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightDate
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightDateTime
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightTime
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import kotlinx.coroutines.delay

@Composable
fun ReservationDetailScreen(
    reservationId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReservationDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var apiTicketId by remember(reservationId) { mutableStateOf<Long?>(null) }
    var showCheckin by remember(reservationId) { mutableStateOf(false) }
    var showCancellation by remember(reservationId) { mutableStateOf(false) }
    var showRemove by remember(reservationId) { mutableStateOf(false) }

    LaunchedEffect(viewModel, reservationId, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.openReservation(reservationId)
            var seconds = 0
            while (true) {
                delay(1000)
                viewModel.tick()
                if (++seconds == 30) {
                    seconds = 0
                    if (apiTicketId == null && !showCheckin && !showCancellation && !showRemove && !state.completed) {
                        viewModel.refresh()
                    }
                }
            }
        }
    }

    LaunchedEffect(state.checkedIn, state.completed) {
        if (state.checkedIn || state.completed) apiTicketId = null
    }

    LaunchedEffect(state.removeStatus) {
        if (state.removeStatus is RequestStatus.Success) onBack()
    }

    val reservation = state.reservation
    val flight = state.selectedFlight

    if (reservation == null) {
        Box(modifier = modifier.fillMaxSize().background(Palette.white), contentAlignment = Alignment.Center) {
            val error = state.detailStatus as? RequestStatus.Error
            if (error == null) LoadingOverlay(message = stringResource(R.string.loading))
            else Column(
                modifier = Modifier.padding(AppSpacing.p16),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(error.messageRes), textAlign = TextAlign.Center, color = Palette.error)
                ActionButton(
                    text = stringResource(R.string.retry),
                    icon = R.drawable.ic_refresh,
                    onClick = { viewModel.refresh() }
                )
            }
        }
        return
    }

    Column(modifier = modifier.fillMaxSize().background(Palette.white)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Palette.secondaryBlack).padding(AppSpacing.p16),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.reservation_reference),
                    color = Palette.white,
                    fontSize = AppTextSizes.t12
                )
                Text(
                    text = reservation.bookingReference,
                    color = Palette.white,
                    fontSize = AppTextSizes.t28,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = stringResource(if (state.completed) R.string.reservation_completed else reservation.status.title),
                color = if (reservation.status == ReservationStatus.CANCELLED) Palette.error else Palette.secondaryBlack,
                fontSize = AppTextSizes.t14,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.background(Palette.white, AppShapes.b5).padding(AppSpacing.p8)
            )
        }

        if (state.flights.size > 1 && !state.completed) {
            Row(
                modifier = Modifier.fillMaxWidth().selectableGroup().padding(AppSpacing.p12),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                state.flights.forEach { segment ->
                    val used = state.isUsed(segment)
                    val selected = segment.id == flight?.id
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(AppShapes.b10)
                            .background(if (selected) Palette.primary else Palette.lightGray)
                            .selectable(
                                selected = selected,
                                enabled = !used && !state.isLoading,
                                role = Role.Tab,
                                onClick = { viewModel.selectFlight(segment.id) }
                            )
                            .padding(AppSpacing.p8),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4), verticalAlignment = Alignment.CenterVertically) {
                            if (used) Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = stringResource(R.string.reservation_boarded),
                                tint = Palette.primary,
                                modifier = Modifier.size(AppDimensions.ic18)
                            )
                            Text(
                                text = stringResource(if (segment.segmentNumber == 1) R.string.outbound else R.string.inbound),
                                color = if (selected) Palette.white else Palette.lightBlack,
                                fontSize = AppTextSizes.t12
                            )
                        }
                        Text(
                            text = stringResource(R.string.reservation_route, segment.originIata, segment.destinationIata),
                            color = if (selected) Palette.white else Palette.black,
                            fontWeight = FontWeight.Bold,
                            fontSize = AppTextSizes.t16
                        )
                    }
                }
            }
        }

        state.refreshError?.let { error ->
            Column(
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.p12),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Text(stringResource(error.messageRes), color = Palette.error, fontSize = AppTextSizes.t14)
                ActionButton(
                    text = stringResource(R.string.retry),
                    icon = R.drawable.ic_refresh,
                    enabled = !state.isLoading,
                    onClick = { viewModel.refresh() }
                )
            }
        }

        if (state.checkedIn && !state.completed && flight != null && reservation.status == ReservationStatus.CONFIRMED) {
            key(flight.id) {
                BoardingPassContent(
                    flight = flight,
                    passes = state.boardingPasses,
                    status = state.checkinStatus,
                    enabled = !state.isLoading,
                    onRefresh = { viewModel.refresh() },
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            val listState = rememberLazyListState()
            LaunchedEffect(flight?.id, state.completed) { listState.scrollToItem(0) }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(AppSpacing.p12),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                if (state.completed || reservation.status == ReservationStatus.CANCELLED) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().background(Palette.lightGray, AppShapes.b15).padding(AppSpacing.p16),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(if (state.completed) R.drawable.ic_check else R.drawable.ic_close),
                                contentDescription = null,
                                tint = if (state.completed) Palette.primary else Palette.error,
                                modifier = Modifier.size(AppDimensions.ic40)
                            )
                            Text(
                                text = stringResource(if (state.completed) R.string.reservation_trip_completed else R.string.reservation_cancelled),
                                fontSize = AppTextSizes.t20,
                                fontWeight = FontWeight.Bold,
                                color = Palette.black
                            )
                        }
                    }
                    items(state.flights, key = { "flight-${it.id}" }) { segment ->
                        ReservationFlightCard(segment, state.isUsed(segment))
                    }

                    item {
                        Text(
                            text = stringResource(R.string.passengers),
                            fontSize = AppTextSizes.t20,
                            fontWeight = FontWeight.Bold,
                            color = Palette.black
                        )
                    }
                    items(state.passengers, key = { "passenger-${it.id}" }) { passenger ->
                        Text(
                            text = "${passenger.firstName} ${passenger.lastName}",
                            modifier = Modifier.fillMaxWidth().background(Palette.lightGray, AppShapes.b10).padding(AppSpacing.p12),
                            fontSize = AppTextSizes.t16,
                            color = Palette.black
                        )
                    }
                } else if (flight != null) {
                    item { ReservationFlightCard(flight, state.isUsed(flight)) }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(AppDimensions.bw1, Palette.silverGray, AppShapes.b15)
                                .padding(AppSpacing.p12),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_flight_ticket),
                                    contentDescription = null,
                                    tint = Palette.primary,
                                    modifier = Modifier.size(AppDimensions.ic28)
                                )
                                Text(
                                    text = stringResource(R.string.reservation_checkin_title),
                                    fontSize = AppTextSizes.t20,
                                    fontWeight = FontWeight.Bold,
                                    color = Palette.black
                                )
                            }
                            Text(
                                text = when (state.checkinWindow) {
                                    CheckinWindow.UPCOMING -> stringResource(R.string.reservation_checkin_opens,
                                        flight.checkinOpensAtUtc.formatFlightDateTime(flight.originTimezone))
                                    CheckinWindow.OPEN -> stringResource(R.string.reservation_checkin_closes,
                                        flight.checkinClosesAtUtc.formatFlightDateTime(flight.originTimezone))
                                    CheckinWindow.CLOSED -> stringResource(R.string.reservation_checkin_closed)
                                    CheckinWindow.UNAVAILABLE -> stringResource(R.string.reservation_checkin_unavailable)
                                    CheckinWindow.COMPLETED -> stringResource(R.string.reservation_checkin_done)
                                },
                                color = if (state.checkinWindow == CheckinWindow.OPEN) Palette.primary else Palette.lightBlack,
                                fontSize = AppTextSizes.t14,
                                fontWeight = FontWeight.Medium
                            )
                            (state.checkinStatus as? RequestStatus.Error)?.let {
                                Text(stringResource(it.messageRes), color = Palette.error, fontSize = AppTextSizes.t14)
                                ActionButton(
                                    text = stringResource(R.string.retry),
                                    icon = R.drawable.ic_refresh,
                                    enabled = !state.isLoading,
                                    onClick = { viewModel.refresh() }
                                )
                            }
                            ActionButton(
                                text = stringResource(R.string.checkin),
                                icon = R.drawable.ic_flight_ticket,
                                actionButtonType = ActionButtonType.SECONDARY,
                                enabled = state.canCheckIn,
                                onClick = {
                                    if (viewModel.reviewCheckin()) showCheckin = true
                                }
                            )
                        }
                    }

                    item {
                        Text(
                            text = stringResource(R.string.passengers),
                            fontSize = AppTextSizes.t20,
                            fontWeight = FontWeight.Bold,
                            color = Palette.black
                        )
                    }

                    items(state.passengers, key = { "passenger-${it.id}" }) { passenger ->
                        val ticket = state.flightTickets.firstOrNull { it.passengerId == passenger.id } ?: return@items

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(AppDimensions.bw1, Palette.silverGray, AppShapes.b15)
                                .padding(AppSpacing.p12),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_user),
                                    contentDescription = null,
                                    tint = Palette.primary,
                                    modifier = Modifier.size(AppDimensions.ic28)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${passenger.firstName} ${passenger.lastName}",
                                        fontSize = AppTextSizes.t16,
                                        fontWeight = FontWeight.Bold,
                                        color = Palette.black
                                    )
                                    Text(
                                        text = ticket.ticketNumber,
                                        fontSize = AppTextSizes.t12,
                                        color = Palette.lightBlack
                                    )
                                }
                                Column(
                                    modifier = Modifier.background(Palette.secondaryBlack, AppShapes.b5).padding(AppSpacing.p8),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(stringResource(R.string.seat), fontSize = AppTextSizes.t12, color = Palette.white)
                                    Text(
                                        text = ticket.seatNumber ?: stringResource(R.string.random),
                                        color = Palette.white,
                                        fontSize = AppTextSizes.t16,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            ticket.baggages.forEach { baggage ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(baggage.type.icon),
                                        contentDescription = null,
                                        tint = Palette.primary,
                                        modifier = Modifier.size(AppDimensions.ic24)
                                    )
                                    Text(
                                        text = stringResource(baggage.type.title),
                                        modifier = Modifier.weight(1f),
                                        fontSize = AppTextSizes.t14,
                                        color = Palette.black
                                    )
                                    Text(stringResource(R.string.quantity, baggage.quantity), fontSize = AppTextSizes.t14)
                                }
                            }
                            ActionButton(
                                text = stringResource(R.string.reservation_travel_data),
                                icon = R.drawable.ic_id_card,
                                enabled = !state.isLoading,
                                onClick = {
                                    if (viewModel.getApiData(ticket.id)) apiTicketId = ticket.id
                                }
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.p8),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.total), color = Palette.black, fontSize = AppTextSizes.t16)
                        Text(
                            text = stringResource(R.string.price, reservation.totalAmount),
                            color = Palette.secondaryBlack,
                            fontSize = AppTextSizes.t20,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    state.detail?.refund?.let { refund ->
                        Text(
                            text = stringResource(R.string.reservation_refund_result,
                                stringResource(R.string.price, refund.amount), stringResource(refund.status.title)),
                            color = if (refund.status == RefundStatus.FAILED) Palette.error else Palette.primary,
                            fontSize = AppTextSizes.t14
                        )
                    }
                }

                if (reservation.status == ReservationStatus.CONFIRMED && !state.completed) {
                    item {
                        ActionButton(
                            text = stringResource(R.string.reservation_cancel),
                            icon = R.drawable.ic_delete,
                            actionButtonType = ActionButtonType.WARNING,
                            enabled = state.cancellable,
                            onClick = { showCancellation = true }
                        )
                        if (!state.canCancelAt(state.now)) {
                            Text(
                                text = stringResource(R.string.reservation_cancellation_unavailable),
                                modifier = Modifier.padding(top = AppSpacing.p4),
                                color = Palette.lightBlack,
                                fontSize = AppTextSizes.t12
                            )
                        }
                    }
                }

                if (state.savedLocally) {
                    item {
                        ActionButton(
                            text = stringResource(R.string.reservation_remove),
                            icon = R.drawable.ic_close,
                            enabled = !state.isLoading,
                            onClick = { showRemove = true }
                        )
                    }
                }
            }
        }
    }

    apiTicketId?.let { ticketId ->
        val ticket = state.flightTickets.firstOrNull { it.id == ticketId }
        val passenger = state.passengers.firstOrNull { it.id == ticket?.passengerId }
        if (ticket != null && passenger != null && flight != null && !state.checkedIn) {
            SheetTemplate(onDismiss = { apiTicketId = null }) { closeSheet ->
                ApiDataContent(
                    state = state,
                    ticket = ticket,
                    flight = flight,
                    passengerName = "${passenger.firstName} ${passenger.lastName}",
                    onRetry = { viewModel.getApiData(ticketId) },
                    onSave = { viewModel.updateApiData(ticketId, it) },
                    onClose = closeSheet
                )
            }
        }
    }

    if (showCheckin && flight != null) {
        SheetTemplate(onDismiss = { showCheckin = false }) { closeSheet ->
            LaunchedEffect(state.checkedIn, state.completed) {
                if (state.checkedIn || state.completed) closeSheet()
            }
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(AppSpacing.p16),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Text(stringResource(R.string.reservation_checkin_review), fontSize = AppTextSizes.t24, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.reservation_checkin_group), color = Palette.lightBlack, fontSize = AppTextSizes.t14)

                when (val review = state.reviewStatus) {
                    RequestStatus.Idle, RequestStatus.Loading -> CircularProgressIndicator(color = Palette.primary, modifier = Modifier.align(Alignment.CenterHorizontally))
                    is RequestStatus.Error -> {
                        Text(stringResource(review.messageRes), color = Palette.error)
                        ActionButton(text = stringResource(R.string.retry), icon = R.drawable.ic_refresh, onClick = { viewModel.reviewCheckin() })
                    }
                    is RequestStatus.Success -> {
                        state.passengers.forEach { passenger ->
                            val ticket = state.flightTickets.firstOrNull { it.passengerId == passenger.id }
                            val data = review.data.firstOrNull { it.ticketId == ticket?.id }
                            val valid = data != null && isValidApiData(data, flight, state.now)
                            Row(
                                modifier = Modifier.fillMaxWidth().background(Palette.lightGray, AppShapes.b10).padding(AppSpacing.p12),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(if (valid) R.drawable.ic_check else R.drawable.ic_close),
                                    contentDescription = null,
                                    tint = if (valid) Palette.primary else Palette.error,
                                    modifier = Modifier.size(AppDimensions.ic24)
                                )
                                Column {
                                    Text("${passenger.firstName} ${passenger.lastName}", fontWeight = FontWeight.Bold, color = Palette.black)
                                    Text(
                                        text = stringResource(if (valid) R.string.reservation_data_valid else R.string.reservation_data_invalid),
                                        fontSize = AppTextSizes.t12,
                                        color = if (valid) Palette.primary else Palette.error
                                    )
                                }
                            }
                        }
                        if (state.hasDuplicateDocuments) {
                            Text(stringResource(R.string.reservation_duplicate_documents), color = Palette.error, fontSize = AppTextSizes.t14)
                        }
                        if (state.checkinWindow != CheckinWindow.OPEN || state.checkin?.available == false) {
                            Text(stringResource(R.string.reservation_checkin_unavailable), color = Palette.error)
                        }
                        (state.checkinStatus as? RequestStatus.Error)?.let {
                            Text(stringResource(it.messageRes), color = Palette.error, fontSize = AppTextSizes.t14)
                            ActionButton(text = stringResource(R.string.retry), icon = R.drawable.ic_refresh, onClick = { viewModel.refresh() })
                        }
                        ActionButton(
                            text = stringResource(R.string.confirm),
                            icon = R.drawable.ic_check,
                            actionButtonType = ActionButtonType.SECONDARY,
                            enabled = state.canConfirmCheckin,
                            onClick = viewModel::checkIn
                        )
                    }
                }
                ActionButton(text = stringResource(R.string.back), icon = R.drawable.ic_arrow_back, onClick = closeSheet, enabled = !state.isLoading)
            }
        }
    }

    if (showCancellation || showRemove) {
        val remove = showRemove
        val status = if (remove) state.removeStatus else state.cancellationStatus
        SheetTemplate(onDismiss = { showCancellation = false; showRemove = false }) { closeSheet ->
            LaunchedEffect(status) {
                if (status is RequestStatus.Success) closeSheet()
            }
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(AppSpacing.p16),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Text(
                    text = stringResource(if (remove) R.string.reservation_remove else R.string.reservation_cancel),
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.Bold
                )
                Text(stringResource(if (remove) R.string.reservation_remove_description else R.string.reservation_cancel_description), color = Palette.lightBlack)
                if (!remove) {
                    state.flights.forEach { segment ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(R.string.reservation_route, segment.originIata, segment.destinationIata))
                            Text(
                                text = if (segment.refundable) stringResource(R.string.price, segment.priceAmount)
                                else stringResource(R.string.reservation_not_refundable),
                                fontWeight = FontWeight.Medium,
                                color = if (segment.refundable) Palette.primary else Palette.lightBlack
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.reservation_expected_refund, stringResource(R.string.price, state.refundableAmount)),
                        color = Palette.secondaryBlack,
                        fontWeight = FontWeight.Bold,
                        fontSize = AppTextSizes.t18
                    )
                }
                (status as? RequestStatus.Error)?.let { Text(stringResource(it.messageRes), color = Palette.error) }
                ActionButton(
                    text = stringResource(R.string.confirm),
                    icon = R.drawable.ic_delete,
                    actionButtonType = ActionButtonType.WARNING,
                    enabled = if (remove) state.savedLocally && !state.isLoading else state.cancellable,
                    onClick = if (remove) viewModel::removeReservation else viewModel::cancelReservation
                )
                ActionButton(text = stringResource(R.string.back), icon = R.drawable.ic_arrow_back, onClick = closeSheet, enabled = !state.isLoading)
            }
        }
    }
}

@Composable
private fun ReservationFlightCard(flight: ReservationFlightResponse, used: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(AppShapes.b15).border(AppDimensions.bw1, Palette.secondaryBlack, AppShapes.b15)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Palette.secondaryBlack).padding(AppSpacing.p12),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(flight.flightNumber, color = Palette.white, fontWeight = FontWeight.Bold, fontSize = AppTextSizes.t18)
            Text(
                text = stringResource(when {
                    used -> R.string.reservation_boarded
                    flight.status == ReservationFlightStatus.CANCELLED -> R.string.flight_cancelled
                    else -> flight.flightStatus.title
                }),
                color = Palette.white,
                fontSize = AppTextSizes.t12,
                fontWeight = FontWeight.Medium
            )
        }
        Column(modifier = Modifier.padding(AppSpacing.p12), verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                listOf(
                    Triple(flight.originIata, flight.estimatedDepartureUtc ?: flight.scheduledDepartureUtc, flight.originTimezone),
                    Triple(flight.destinationIata, flight.estimatedArrivalUtc ?: flight.scheduledArrivalUtc, flight.destinationTimezone)
                ).forEachIndexed { index, (iata, date, zone) ->
                    if (index == 1) {
                        Icon(
                            painter = painterResource(R.drawable.ic_aircraft),
                            contentDescription = null,
                            tint = Palette.primary,
                            modifier = Modifier.size(AppDimensions.ic28).rotate(90f)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = if (index == 0) Alignment.Start else Alignment.End
                    ) {
                        Text(iata, fontSize = AppTextSizes.t28, fontWeight = FontWeight.Bold, color = Palette.black)
                        Text(date.formatFlightTime(zone), fontWeight = FontWeight.Bold, fontSize = AppTextSizes.t18, color = Palette.black)
                        Text(date.formatFlightDate(zone), fontSize = AppTextSizes.t12, color = Palette.lightBlack)
                    }
                }
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(AppDimensions.s4)) {
                drawLine(
                    color = Palette.secondaryBlack,
                    start = center.copy(x = 0f),
                    end = center.copy(x = size.width),
                    strokeWidth = AppDimensions.bw1.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(AppSpacing.p4.toPx(), AppSpacing.p4.toPx()))
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.flight_fare_name, flight.cabinClassCode, flight.commercialFareCode.name),
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.Bold,
                    color = Palette.primary
                )
                Text(stringResource(R.string.price, flight.priceAmount), fontWeight = FontWeight.Bold, color = Palette.black)
            }
        }
    }
}

@get:StringRes
private val ReservationStatus.title: Int
    get() = when (this) {
        ReservationStatus.CONFIRMED -> R.string.payment_confirmed
        ReservationStatus.PENDING -> R.string.payment_pending
        ReservationStatus.CANCELLED -> R.string.reservation_cancelled
        ReservationStatus.COMPLETED -> R.string.reservation_completed
    }

@get:StringRes
private val RefundStatus.title: Int
    get() = when (this) {
        RefundStatus.PENDING -> R.string.reservation_refund_pending
        RefundStatus.SUCCEEDED -> R.string.reservation_refund_succeeded
        RefundStatus.FAILED -> R.string.reservation_refund_failed
        RefundStatus.SIMULATED -> R.string.reservation_refund_simulated
    }
