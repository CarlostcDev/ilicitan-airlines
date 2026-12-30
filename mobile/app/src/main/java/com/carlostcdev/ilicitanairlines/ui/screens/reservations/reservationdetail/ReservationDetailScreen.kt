package com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail

import android.content.ClipData
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil3.compose.AsyncImage
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationFlightResponse
import com.carlostcdev.ilicitanairlines.model.enums.FlightStatus
import com.carlostcdev.ilicitanairlines.model.enums.ReservationFlightStatus
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.ui.components.buttons.ActionButton
import com.carlostcdev.ilicitanairlines.ui.components.buttons.ActionButtonType
import com.carlostcdev.ilicitanairlines.ui.components.others.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.components.sheets.SheetTemplate
import com.carlostcdev.ilicitanairlines.ui.enums.StatusSnackbarType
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
import com.carlostcdev.ilicitanairlines.util.state.notifySnackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private enum class ReservationSheetType {
    TRAVEL_DATA,
    BAGGAGE,
    CHECKIN,
    CANCELLATION,
    REMOVE
}

@Composable
fun ReservationDetailScreen(
    reservationId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReservationDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val locale = LocalConfiguration.current.locales[0]

    var sheet by remember(reservationId) { mutableStateOf<ReservationSheetType?>(null) }
    var apiTicketId by remember(reservationId) { mutableStateOf<Long?>(null) }
    var pendingTicketId by remember(reservationId) { mutableStateOf<Long?>(null) }
    var boardingPassSegmentId by rememberSaveable(reservationId) { mutableStateOf<Long?>(null) }
    var referenceCopyCount by remember(reservationId) { mutableIntStateOf(0) }

    val referenceCopied = referenceCopyCount > 0
    val reservation = state.reservation
    val flight = state.selectedFlight

    val showingBoardingPasses = boardingPassSegmentId != null &&
            boardingPassSegmentId == flight?.id &&
            state.checkedIn &&
            !state.completed &&
            reservation?.status == ReservationStatus.CONFIRMED

    LaunchedEffect(reservationId, referenceCopyCount) {
        if (referenceCopied) {
            delay(3000)
            referenceCopyCount = 0
        }
    }

    LaunchedEffect(viewModel, reservationId, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.openReservation(reservationId)

            var seconds = 0

            while (true) {
                delay(1000)
                viewModel.tick()

                if (++seconds == 30) {
                    seconds = 0
                    if (sheet == null && apiTicketId == null && !state.completed) {
                        viewModel.refresh()
                    }
                }
            }
        }
    }

    LaunchedEffect(flight?.id) {
        if (boardingPassSegmentId != flight?.id) boardingPassSegmentId = null

        apiTicketId = null
        pendingTicketId = null

        if (sheet in setOf(ReservationSheetType.TRAVEL_DATA, ReservationSheetType.BAGGAGE, ReservationSheetType.CHECKIN)) {
            sheet = null
        }
    }

    LaunchedEffect(state.checkedIn, state.completed) {
        if (state.checkedIn || state.completed) apiTicketId = null
        if (state.completed) boardingPassSegmentId = null
    }

    LaunchedEffect(state.removeStatus) {
        if (state.removeStatus is RequestStatus.Success) onBack()
    }

    BackHandler(enabled = showingBoardingPasses) {
        boardingPassSegmentId = null
    }

    if (reservation == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Palette.white),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.back),
                tint = Palette.black,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(AppSpacing.p12)
                    .size(AppDimensions.ic40)
                    .clip(CircleShape)
                    .background(Palette.lightGray)
                    .clickable(role = Role.Button, onClick = onBack)
                    .padding(AppSpacing.p8)
            )

            val error = state.detailStatus as? RequestStatus.Error

            if (error == null) {
                LoadingOverlay(message = stringResource(R.string.loading))
            } else {
                Column(
                    modifier = Modifier.padding(AppSpacing.p16),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    Text(
                        text = stringResource(error.messageRes),
                        color = Palette.error,
                        textAlign = TextAlign.Center
                    )
                    ActionButton(
                        text = stringResource(R.string.retry),
                        icon = R.drawable.ic_refresh,
                        onClick = viewModel::refresh
                    )
                }
            }
        }
        return
    }

    if (showingBoardingPasses && flight != null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Palette.white)
                .statusBarsPadding()
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.back),
                tint = Palette.black,
                modifier = Modifier
                    .padding(AppSpacing.p12)
                    .size(AppDimensions.ic40)
                    .clip(CircleShape)
                    .background(Palette.lightGray)
                    .clickable(role = Role.Button) { boardingPassSegmentId = null }
                    .padding(AppSpacing.p8)
            )

            key(flight.id) {
                BoardingPassContent(
                    flight = flight,
                    passes = state.boardingPasses,
                    status = state.checkinStatus,
                    enabled = !state.isLoading,
                    onRefresh = viewModel::refresh,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        }
        return
    }

    val firstFlight = state.flights.firstOrNull()
    val lastFlight = state.flights.lastOrNull()
    val destinationIata = firstFlight?.destinationIata.orEmpty()
    val destination = state.airports[destinationIata]
    val firstDate = firstFlight?.departureDate
    val lastDate = lastFlight?.departureDate

    val monthFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMMM", locale) }
    val tabDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("d MMM", locale) }
    val dateFormatter = remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale) }

    val travelDates = when {
        firstDate == null -> ""
        lastDate == null || firstDate == lastDate -> stringResource(
            R.string.reservation_header_date,
            firstDate.dayOfMonth,
            firstDate.format(monthFormatter),
            firstDate.year
        )
        firstDate.month == lastDate.month && firstDate.year == lastDate.year -> stringResource(
            R.string.reservation_header_date_range,
            firstDate.dayOfMonth,
            lastDate.dayOfMonth,
            firstDate.format(monthFormatter),
            firstDate.year
        )
        else -> stringResource(
            R.string.reservation_header_dates,
            firstDate.format(dateFormatter),
            lastDate.format(dateFormatter)
        )
    }

    val referenceLabel = stringResource(R.string.reservation_reference)
    val terminal = state.completed || reservation.status == ReservationStatus.CANCELLED

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.white)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Palette.secondary)
                ) {
                    AsyncImage(
                        model = destination?.cityBannerUrl
                            ?: "https://assets.ilicitan-airlines.com/backgrounds/cities/$destinationIata-background.webp",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Palette.transparentSecondary,
                                        Palette.transparentBlack
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .heightIn(min = 192.dp)
                            .padding(AppSpacing.p12),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.back),
                                tint = Palette.black,
                                modifier = Modifier
                                    .size(AppDimensions.ic40)
                                    .clip(CircleShape)
                                    .background(Palette.white)
                                    .clickable(role = Role.Button, onClick = onBack)
                                    .padding(AppSpacing.p8)
                            )

                            Row(
                                modifier = Modifier
                                    .clip(AppShapes.b10)
                                    .background(Palette.white)
                                    .clickable(
                                        onClickLabel = stringResource(R.string.reservation_copy_reference),
                                        role = Role.Button
                                    ) {
                                        scope.launch {
                                            clipboard.setClipEntry(
                                                ClipEntry(
                                                    ClipData.newPlainText(referenceLabel, reservation.bookingReference)
                                                )
                                            )
                                            referenceCopyCount++
                                            notifySnackbar(R.string.reservation_reference_copied, StatusSnackbarType.SUCCESS)
                                        }
                                    }
                                    .padding(AppSpacing.p12),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val color by animateColorAsState(
                                    targetValue = if (referenceCopied) Palette.primary else Palette.secondaryBlack,
                                    animationSpec = tween(200)
                                )

                                Text(
                                    text = reservation.bookingReference,
                                    fontSize = AppTextSizes.t14,
                                    fontWeight = FontWeight.Bold,
                                    color = color
                                )
                                Crossfade(
                                    targetState = referenceCopied,
                                    animationSpec = tween(200),
                                    modifier = Modifier.size(AppDimensions.ic18),
                                    label = "ReferenceCopied"
                                ) { copied ->
                                    Icon(
                                        painter = painterResource(if (copied) R.drawable.ic_check else R.drawable.ic_copy),
                                        contentDescription = null,
                                        tint = color
                                    )
                                }
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                        ) {
                            Text(
                                text = destination?.cityName ?: destinationIata.ifBlank {
                                    stringResource(R.string.reservation_detail_title)
                                },
                                fontSize = AppTextSizes.t32,
                                fontWeight = FontWeight.Bold,
                                color = Palette.white,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = travelDates,
                                fontSize = AppTextSizes.t14,
                                fontWeight = FontWeight.Medium,
                                color = Palette.white
                            )
                        }
                    }
                }
            }

            if (state.flights.size > 1 && !terminal) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup()
                            .padding(horizontal = AppSpacing.p12)
                    ) {
                        state.flights.forEach { segment ->
                            val selected = flight?.id == segment.id
                            val used = state.isUsed(segment)
                            val color = if (selected) Palette.primary else Palette.lightBlack

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .selectable(
                                        selected = selected,
                                        enabled = !used && !state.isLoading,
                                        role = Role.Tab,
                                        onClick = { viewModel.selectFlight(segment.id) }
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = AppSpacing.p12),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            when {
                                                used -> R.drawable.ic_check
                                                segment.segmentNumber == 1 -> R.drawable.ic_flight_takeoff
                                                else -> R.drawable.ic_flight_land
                                            }
                                        ),
                                        contentDescription = null,
                                        tint = color,
                                        modifier = Modifier.size(AppDimensions.ic20)
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.reservation_segment_date,
                                            stringResource(
                                                if (segment.segmentNumber == 1) R.string.outbound else R.string.inbound
                                            ),
                                            segment.departureDate.format(tabDateFormatter)
                                        ),
                                        fontSize = AppTextSizes.t14,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = color,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (selected) AppSpacing.p2 else AppSpacing.p1)
                                        .background(if (selected) Palette.primary else Palette.silverGray)
                                )
                            }
                        }
                    }
                }
            }

            state.refreshError?.let { error ->
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = AppSpacing.p12),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                    ) {
                        Text(
                            text = stringResource(error.messageRes),
                            color = Palette.error,
                            fontSize = AppTextSizes.t14
                        )
                        ActionButton(
                            text = stringResource(R.string.retry),
                            icon = R.drawable.ic_refresh,
                            enabled = !state.isLoading,
                            onClick = viewModel::refresh
                        )
                    }
                }
            }

            if (terminal) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p8),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val color = if (state.completed) Palette.primary else Palette.error

                        Icon(
                            painter = painterResource(
                                if (state.completed) R.drawable.ic_check else R.drawable.ic_close
                            ),
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(AppDimensions.ic28)
                        )
                        Text(
                            text = stringResource(
                                if (state.completed) R.string.reservation_trip_completed else R.string.reservation_cancelled
                            ),
                            fontSize = AppTextSizes.t20,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                    }
                }

                items(state.flights, key = { "flight-${it.id}" }) { segment ->
                    ReservationFlightCard(
                        flight = segment,
                        originCity = state.airports[segment.originIata]?.cityName.orEmpty(),
                        destinationCity = state.airports[segment.destinationIata]?.cityName.orEmpty(),
                        used = state.isUsed(segment),
                        modifier = Modifier.padding(horizontal = AppSpacing.p12)
                    )
                }
            } else if (flight != null) {
                item {
                    ReservationFlightCard(
                        flight = flight,
                        originCity = state.airports[flight.originIata]?.cityName.orEmpty(),
                        destinationCity = state.airports[flight.destinationIata]?.cityName.orEmpty(),
                        used = state.isUsed(flight),
                        modifier = Modifier.padding(horizontal = AppSpacing.p12)
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.p12),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                    ) {
                        ReservationButton(
                            text = if (state.checkedIn) pluralStringResource(
                                R.plurals.reservation_boarding_pass_label,
                                state.passengers.size
                            ) else stringResource(R.string.checkin),
                            icon = if (state.checkedIn) R.drawable.ic_flight_ticket else R.drawable.ic_qr_code_scanner,
                            enabled = if (state.checkedIn) !state.isLoading &&
                                    reservation.status == ReservationStatus.CONFIRMED
                            else state.canCheckIn,
                            onClick = {
                                if (state.checkedIn) {
                                    boardingPassSegmentId = flight.id
                                } else if (viewModel.reviewCheckin()) {
                                    sheet = ReservationSheetType.CHECKIN
                                }
                            }
                        )

                        val checkinMessage = when (state.checkinWindow) {
                            CheckinWindow.UPCOMING -> stringResource(
                                R.string.reservation_checkin_opens,
                                flight.checkinOpensAtUtc.formatFlightDateTime(flight.originTimezone)
                            )
                            CheckinWindow.CLOSED -> stringResource(R.string.reservation_checkin_closed)
                            CheckinWindow.UNAVAILABLE -> stringResource(R.string.reservation_checkin_unavailable)
                            CheckinWindow.OPEN -> if (state.checkin?.available == false) {
                                stringResource(R.string.reservation_checkin_unavailable)
                            } else null
                            CheckinWindow.COMPLETED -> null
                        }

                        if (checkinMessage != null) {
                            Text(
                                text = checkinMessage,
                                fontSize = AppTextSizes.t12,
                                color = Palette.lightBlack,
                                textAlign = TextAlign.Center
                            )
                        }

                        (state.checkinStatus as? RequestStatus.Error)?.let { error ->
                            Text(
                                text = stringResource(error.messageRes),
                                color = Palette.error,
                                fontSize = AppTextSizes.t12,
                                textAlign = TextAlign.Center
                            )
                            ActionButton(
                                text = stringResource(R.string.retry),
                                icon = R.drawable.ic_refresh,
                                enabled = !state.isLoading,
                                onClick = viewModel::refresh
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p4),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.reservation_passenger_count,
                            state.passengers.size,
                            state.passengers.size
                        ),
                        fontSize = AppTextSizes.t18,
                        fontWeight = FontWeight.SemiBold,
                        color = Palette.black
                    )

                    if (!terminal && flight != null && !state.checkedIn &&
                        reservation.status == ReservationStatus.CONFIRMED
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(AppShapes.b5)
                                .clickable(
                                    enabled = !state.isLoading,
                                    role = Role.Button
                                ) { sheet = ReservationSheetType.TRAVEL_DATA }
                                .padding(vertical = AppSpacing.p8),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.reservation_travel_data),
                                fontSize = AppTextSizes.t12,
                                fontWeight = FontWeight.SemiBold,
                                color = Palette.primary
                            )
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_down),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier
                                    .size(AppDimensions.ic18)
                                    .rotate(-90f)
                            )
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = AppSpacing.p12)) {
                    state.passengers.forEachIndexed { index, passenger ->
                        val ticket = state.flightTickets.firstOrNull { it.passengerId == passenger.id }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = AppSpacing.p8),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_user),
                                contentDescription = null,
                                tint = Palette.secondary,
                                modifier = Modifier
                                    .size(AppDimensions.ic40)
                                    .background(Palette.lightGray, CircleShape)
                                    .padding(AppSpacing.p10)
                            )
                            Text(
                                text = "${passenger.firstName} ${passenger.lastName}",
                                modifier = Modifier.weight(1f),
                                fontSize = AppTextSizes.t14,
                                fontWeight = FontWeight.Medium,
                                color = Palette.black
                            )
                            if (ticket != null) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_seat),
                                    contentDescription = stringResource(R.string.seat),
                                    tint = Palette.secondaryBlack,
                                    modifier = Modifier.size(AppDimensions.ic18)
                                )
                                Text(
                                    text = ticket.seatNumber ?: stringResource(R.string.random),
                                    fontSize = AppTextSizes.t12,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Palette.secondaryBlack
                                )
                            }
                        }

                        if (index < state.passengers.lastIndex) {
                            HorizontalDivider(color = Palette.silverGray)
                        }
                    }

                    if (!terminal && flight != null) {
                        HorizontalDivider(color = Palette.silverGray)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { sheet = ReservationSheetType.BAGGAGE }
                                .padding(vertical = AppSpacing.p16),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_baggage),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier.size(AppDimensions.ic24)
                            )
                            Text(
                                text = stringResource(R.string.reservation_baggage_seats),
                                modifier = Modifier.weight(1f),
                                fontSize = AppTextSizes.t14,
                                fontWeight = FontWeight.Medium,
                                color = Palette.black
                            )
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_down),
                                contentDescription = null,
                                tint = Palette.black,
                                modifier = Modifier
                                    .size(AppDimensions.ic18)
                                    .rotate(-90f)
                            )
                        }
                    }
                }
            }

            if (state.savedLocally) {
                item {
                    ReservationButton(
                        text = stringResource(R.string.reservation_remove),
                        icon = R.drawable.ic_close,
                        actionButtonType = ActionButtonType.PRIMARY,
                        modifier = Modifier.padding(horizontal = AppSpacing.p12),
                        enabled = !state.isLoading,
                        onClick = { sheet = ReservationSheetType.REMOVE }
                    )
                }
            }
        }

        if (reservation.status == ReservationStatus.CONFIRMED && !state.completed) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Palette.white)
                    .padding(AppSpacing.p12),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                if (!state.canCancelAt(state.now)) {
                    Text(
                        text = stringResource(R.string.reservation_cancellation_unavailable),
                        fontSize = AppTextSizes.t12,
                        color = Palette.lightBlack,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ReservationButton(
                    text = stringResource(R.string.reservation_cancel),
                    icon = R.drawable.ic_delete,
                    actionButtonType = ActionButtonType.WARNING,
                    enabled = state.cancellable,
                    onClick = { sheet = ReservationSheetType.CANCELLATION }
                )
            }
        }
    }

    if (sheet == ReservationSheetType.TRAVEL_DATA && flight != null && !state.checkedIn) {
        SheetTemplate(
            onDismiss = {
                sheet = null
                pendingTicketId?.let {
                    if (viewModel.getApiData(it)) apiTicketId = it
                }
                pendingTicketId = null
            }
        ) { closeSheet ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(AppSpacing.p16),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Text(
                    text = stringResource(R.string.reservation_travel_data),
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.Bold
                )

                state.passengers.forEach { passenger ->
                    val ticket = state.flightTickets.firstOrNull { it.passengerId == passenger.id }

                    ActionButton(
                        text = "${passenger.firstName} ${passenger.lastName}",
                        icon = R.drawable.ic_id_card,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = ticket != null && !state.isLoading,
                        onClick = {
                            pendingTicketId = ticket?.id
                            closeSheet()
                        }
                    )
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

    if (sheet == ReservationSheetType.BAGGAGE && flight != null) {
        SheetTemplate(onDismiss = { sheet = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(AppSpacing.p16),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Text(
                    text = stringResource(R.string.reservation_baggage_seats),
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.reservation_route, flight.originIata, flight.destinationIata),
                    color = Palette.primary,
                    fontWeight = FontWeight.SemiBold
                )

                state.passengers.forEach { passenger ->
                    val ticket = state.flightTickets.firstOrNull { it.passengerId == passenger.id }

                    if (ticket != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(AppDimensions.bw1, Palette.silverGray, AppShapes.b15)
                                .padding(AppSpacing.p12),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                            ) {
                                Text(
                                    text = "${passenger.firstName} ${passenger.lastName}",
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    painter = painterResource(R.drawable.ic_seat),
                                    contentDescription = stringResource(R.string.seat),
                                    tint = Palette.primary,
                                    modifier = Modifier.size(AppDimensions.ic20)
                                )
                                Text(
                                    text = ticket.seatNumber ?: stringResource(R.string.random),
                                    color = Palette.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            HorizontalDivider(color = Palette.silverGray)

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
                                        modifier = Modifier.size(AppDimensions.ic28)
                                    )
                                    Text(
                                        text = stringResource(baggage.type.title),
                                        modifier = Modifier.weight(1f),
                                        fontSize = AppTextSizes.t14
                                    )
                                    Text(
                                        text = stringResource(R.string.quantity, baggage.quantity),
                                        fontSize = AppTextSizes.t14
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (sheet == ReservationSheetType.CHECKIN && flight != null) {
        SheetTemplate(onDismiss = { sheet = null }) { closeSheet ->
            LaunchedEffect(state.checkedIn, state.completed) {
                if (state.checkedIn || state.completed) closeSheet()
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(AppSpacing.p16),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Text(
                    text = stringResource(R.string.reservation_checkin_review),
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.reservation_checkin_group),
                    fontSize = AppTextSizes.t14,
                    color = Palette.lightBlack
                )

                when (val review = state.reviewStatus) {
                    RequestStatus.Idle, RequestStatus.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = Palette.primary
                        )
                    }

                    is RequestStatus.Error -> {
                        Text(
                            text = stringResource(review.messageRes),
                            color = Palette.error
                        )
                        ActionButton(
                            text = stringResource(R.string.retry),
                            icon = R.drawable.ic_refresh,
                            onClick = { viewModel.reviewCheckin() }
                        )
                    }

                    is RequestStatus.Success -> {
                        state.passengers.forEach { passenger ->
                            val ticket = state.flightTickets.firstOrNull { it.passengerId == passenger.id }
                            val data = review.data.firstOrNull { it.ticketId == ticket?.id }
                            val valid = data != null && isValidApiData(data, flight, state.now)
                            val color = if (valid) Palette.primary else Palette.error

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = AppSpacing.p8),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(if (valid) R.drawable.ic_check else R.drawable.ic_close),
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(AppDimensions.ic24)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${passenger.firstName} ${passenger.lastName}",
                                        fontWeight = FontWeight.SemiBold,
                                        color = Palette.black
                                    )
                                    Text(
                                        text = stringResource(
                                            if (valid) R.string.reservation_data_valid else R.string.reservation_data_invalid
                                        ),
                                        fontSize = AppTextSizes.t12,
                                        color = color
                                    )
                                }
                            }
                        }

                        if (state.hasDuplicateDocuments) {
                            Text(
                                text = stringResource(R.string.reservation_duplicate_documents),
                                color = Palette.error,
                                fontSize = AppTextSizes.t14
                            )
                        }

                        if (state.checkinWindow != CheckinWindow.OPEN || state.checkin?.available == false) {
                            Text(
                                text = stringResource(R.string.reservation_checkin_unavailable),
                                color = Palette.error,
                                fontSize = AppTextSizes.t14
                            )
                        }

                        (state.checkinStatus as? RequestStatus.Error)?.let {
                            Text(
                                text = stringResource(it.messageRes),
                                color = Palette.error
                            )
                        }

                        ReservationButton(
                            text = stringResource(R.string.confirm),
                            icon = R.drawable.ic_check,
                            enabled = state.canConfirmCheckin,
                            onClick = viewModel::checkIn
                        )
                    }
                }
            }
        }
    }

    if (sheet == ReservationSheetType.CANCELLATION || sheet == ReservationSheetType.REMOVE) {
        val remove = sheet == ReservationSheetType.REMOVE
        val status = if (remove) state.removeStatus else state.cancellationStatus

        SheetTemplate(onDismiss = { sheet = null }) { closeSheet ->
            LaunchedEffect(status) {
                if (status is RequestStatus.Success) closeSheet()
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(AppSpacing.p16),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Text(
                    text = stringResource(
                        if (remove) R.string.reservation_remove else R.string.reservation_cancel
                    ),
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.Bold,
                    color = Palette.black
                )
                Text(
                    text = stringResource(
                        if (remove) R.string.reservation_remove_description else R.string.reservation_cancel_description
                    ),
                    color = Palette.lightBlack,
                    fontSize = AppTextSizes.t14
                )

                if (!remove) {
                    state.flights.forEach { segment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.reservation_route, segment.originIata, segment.destinationIata),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (segment.refundable) {
                                    stringResource(R.string.price, segment.priceAmount)
                                } else stringResource(R.string.reservation_not_refundable),
                                color = if (segment.refundable) Palette.primary else Palette.lightBlack,
                                fontWeight = FontWeight.Medium,
                                fontSize = AppTextSizes.t14
                            )
                        }
                    }
                    HorizontalDivider(color = Palette.silverGray)
                    Text(
                        text = stringResource(
                            R.string.reservation_expected_refund,
                            stringResource(R.string.price, state.refundableAmount)
                        ),
                        color = Palette.secondaryBlack,
                        fontSize = AppTextSizes.t18,
                        fontWeight = FontWeight.Bold
                    )
                }

                (status as? RequestStatus.Error)?.let {
                    Text(
                        text = stringResource(it.messageRes),
                        color = Palette.error
                    )
                }

                ReservationButton(
                    text = stringResource(R.string.confirm),
                    icon = R.drawable.ic_delete,
                    actionButtonType = ActionButtonType.WARNING,
                    enabled = if (remove) state.savedLocally && !state.isLoading else state.cancellable,
                    onClick = if (remove) viewModel::removeReservation else viewModel::cancelReservation
                )
            }
        }
    }
}

@Composable
private fun ReservationFlightCard(
    flight: ReservationFlightResponse,
    originCity: String,
    destinationCity: String,
    used: Boolean,
    modifier: Modifier = Modifier
) {
    val departure = flight.estimatedDepartureUtc ?: flight.scheduledDepartureUtc
    val arrival = flight.estimatedArrivalUtc ?: flight.scheduledArrivalUtc

    val duration = Duration.between(departure, arrival).toMinutes().coerceAtLeast(0)
    val departureDate = departure.atZoneSameInstant(ZoneId.of(flight.originTimezone)).toLocalDate()
    val arrivalDate = arrival.atZoneSameInstant(ZoneId.of(flight.destinationTimezone)).toLocalDate()
    val locale = LocalConfiguration.current.locales[0]

    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofPattern("EEE, d MMM yyyy", locale)
    }

    val statusColor = when {
        used -> Palette.primary
        flight.status == ReservationFlightStatus.CANCELLED ||
                flight.flightStatus == FlightStatus.CANCELLED -> Palette.error
        flight.flightStatus == FlightStatus.DELAYED -> Palette.warn
        else -> Palette.secondary
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.b15,
        color = Palette.white,
        border = BorderStroke(AppDimensions.bw1, Palette.silverGray),
        shadowElevation = AppSpacing.p2
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Palette.secondaryBlack)
                    .padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p8),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_flight_takeoff),
                        contentDescription = null,
                        tint = Palette.white,
                        modifier = Modifier.size(AppDimensions.ic20)
                    )
                    Text(
                        text = flight.flightNumber,
                        fontSize = AppTextSizes.t14,
                        fontWeight = FontWeight.SemiBold,
                        color = Palette.white
                    )
                }

                Text(
                    text = departureDate.format(dateFormatter),
                    fontSize = AppTextSizes.t12,
                    fontWeight = FontWeight.Medium,
                    color = Palette.white
                )
            }

            Column(
                modifier = Modifier.padding(AppSpacing.p12),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = flight.originIata,
                            fontSize = AppTextSizes.t16,
                            fontWeight = FontWeight.SemiBold,
                            color = Palette.secondaryBlack
                        )
                        Text(
                            text = departure.formatFlightTime(flight.originTimezone),
                            fontSize = AppTextSizes.t28,
                            fontWeight = FontWeight.Bold,
                            color = Palette.black
                        )
                        if (originCity.isNotBlank()) {
                            Text(
                                text = originCity,
                                fontSize = AppTextSizes.t12,
                                color = Palette.lightBlack,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(0.9f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(AppSpacing.p32),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val path = Path().apply {
                                    moveTo(0f, size.height * 0.75f)
                                    quadraticTo(size.width / 2f, 0f, size.width, size.height * 0.75f)
                                }

                                drawPath(
                                    path = path,
                                    color = Palette.primary,
                                    style = Stroke(
                                        width = AppDimensions.bw1.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(AppSpacing.p4.toPx(), AppSpacing.p4.toPx())
                                        )
                                    )
                                )
                            }

                            Icon(
                                painter = painterResource(R.drawable.ic_aircraft),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier
                                    .size(AppDimensions.ic24)
                                    .background(Palette.white, CircleShape)
                                    .padding(AppSpacing.p2)
                                    .rotate(90f)
                            )
                        }

                        Text(
                            text = stringResource(R.string.flight_time, duration / 60, duration % 60),
                            fontSize = AppTextSizes.t12,
                            color = Palette.lightBlack,
                            textAlign = TextAlign.Center
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = flight.destinationIata,
                            fontSize = AppTextSizes.t16,
                            fontWeight = FontWeight.SemiBold,
                            color = Palette.secondaryBlack
                        )
                        Text(
                            text = arrival.formatFlightTime(flight.destinationTimezone),
                            fontSize = AppTextSizes.t28,
                            fontWeight = FontWeight.Bold,
                            color = Palette.black
                        )
                        if (destinationCity.isNotBlank()) {
                            Text(
                                text = destinationCity,
                                fontSize = AppTextSizes.t12,
                                color = Palette.lightBlack,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End
                            )
                        }
                        if (arrivalDate != departureDate) {
                            Text(
                                text = arrival.formatFlightDate(flight.destinationTimezone),
                                fontSize = AppTextSizes.t12,
                                color = Palette.lightBlack
                            )
                        }
                    }
                }

                HorizontalDivider(color = Palette.silverGray)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            R.string.flight_fare_name,
                            flight.cabinClassCode,
                            flight.commercialFareCode.name
                        ),
                        fontSize = AppTextSizes.t12,
                        fontWeight = FontWeight.SemiBold,
                        color = Palette.secondaryBlack
                    )

                    Text(
                        text = stringResource(
                            when {
                                used -> R.string.reservation_boarded
                                flight.status == ReservationFlightStatus.CANCELLED -> R.string.flight_cancelled
                                else -> flight.flightStatus.title
                            }
                        ),
                        fontSize = AppTextSizes.t12,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor
                    )
                }
            }
        }
    }
}

@Composable
private fun ReservationButton(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    actionButtonType: ActionButtonType = ActionButtonType.SECONDARY,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AppDimensions.s56),
        shape = AppShapes.b5,
        colors = actionButtonType.buttonColors,
        contentPadding = PaddingValues(horizontal = AppSpacing.p16, vertical = AppSpacing.p16)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(AppDimensions.ic20)
            )
            Text(
                text = text,
                fontSize = AppTextSizes.t16,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}