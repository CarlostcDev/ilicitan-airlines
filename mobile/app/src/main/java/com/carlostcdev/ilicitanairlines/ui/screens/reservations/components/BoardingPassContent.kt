package com.carlostcdev.ilicitanairlines.ui.screens.reservations.components

import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.BoardingPassResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.CheckinResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationFlightResponse
import com.carlostcdev.ilicitanairlines.model.enums.FlightStatus
import com.carlostcdev.ilicitanairlines.model.enums.TicketStatus
import com.carlostcdev.ilicitanairlines.ui.components.buttons.ActionButton
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightDate
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightTime
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.time.OffsetDateTime

private const val BOARDING_MINUTES = 20L

@Composable
internal fun BoardingPassContent(
    flight: ReservationFlightResponse,
    passes: List<BoardingPassResponse>,
    status: RequestStatus<CheckinResponse>,
    enabled: Boolean,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    originCity: String = "",
    destinationCity: String = ""
) {
    val departure = flight.estimatedDepartureUtc ?: flight.scheduledDepartureUtc
    val arrival = flight.estimatedArrivalUtc ?: flight.scheduledArrivalUtc
    val boarding = departure.minusMinutes(BOARDING_MINUTES)

    val statusColor = when (flight.flightStatus) {
        FlightStatus.SCHEDULED, FlightStatus.BOARDING -> Palette.primary
        FlightStatus.DELAYED -> Palette.warn
        FlightStatus.CANCELLED -> Palette.error
        else -> Palette.secondaryBlack
    }

    val expired = when (flight.flightStatus) {
        FlightStatus.DEPARTED, FlightStatus.ARRIVED, FlightStatus.CANCELLED -> true
        else -> false
    }

    val notAssigned = stringResource(R.string.reservation_not_assigned)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.white)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Palette.primary)
                .statusBarsPadding()
                .padding(horizontal = AppSpacing.p4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back),
                    tint = Palette.white,
                    modifier = Modifier.size(AppDimensions.ic24)
                )
            }
            Text(
                text = stringResource(R.string.reservation_boarding_pass_title),
                fontSize = AppTextSizes.t20,
                fontWeight = FontWeight.Bold,
                color = Palette.white,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(
                onClick = onRefresh,
                enabled = enabled
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_refresh),
                    contentDescription = stringResource(R.string.reservation_refresh_passes),
                    tint = if (enabled) Palette.white else Palette.silverGray,
                    modifier = Modifier.size(AppDimensions.ic24)
                )
            }
        }

        if (passes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (status == RequestStatus.Loading || status == RequestStatus.Idle) {
                    CircularProgressIndicator(color = Palette.primary)
                } else {
                    Column(
                        modifier = Modifier.padding(AppSpacing.p16),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                    ) {
                        Text(
                            text = stringResource((status as? RequestStatus.Error)?.messageRes ?: R.string.reservation_passes_unavailable),
                            textAlign = TextAlign.Center,
                            color = Palette.lightBlack
                        )
                        ActionButton(
                            text = stringResource(R.string.retry),
                            icon = R.drawable.ic_refresh,
                            onClick = onRefresh,
                            enabled = enabled
                        )
                    }
                }
            }
            return@Column
        }

        val firstUnused = passes.indexOfFirst { it.status == TicketStatus.CHECKED_IN }.coerceAtLeast(0)
        val pagerState = rememberPagerState(initialPage = firstUnused, pageCount = { passes.size })

        LaunchedEffect(passes) {
            if (passes.getOrNull(pagerState.currentPage)?.status == TicketStatus.BOARDED &&
                passes.getOrNull(firstUnused)?.status == TicketStatus.CHECKED_IN
            ) {
                pagerState.animateScrollToPage(firstUnused)
            }
        }

        HorizontalPager(
            state = pagerState,
            key = { passes[it].id },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            val pass = passes.getOrNull(page) ?: return@HorizontalPager
            val used = pass.status == TicketStatus.BOARDED

            val qr = remember(pass.qrPayload, pass.status, expired) {
                if (pass.status != TicketStatus.CHECKED_IN || expired || pass.qrPayload.isBlank()) null
                else runCatching {
                    val matrix = QRCodeWriter().encode(pass.qrPayload, BarcodeFormat.QR_CODE, 512, 512)
                    val foreground = Palette.darkBlack.toArgb()
                    val background = Palette.white.toArgb()
                    val pixels = IntArray(matrix.width * matrix.height) { index ->
                        if (matrix[index % matrix.width, index / matrix.width]) foreground else background
                    }
                    Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888).asImageBitmap()
                }.getOrNull()
            }

            val boardingDetails = remember(pass.boardingGroup, pass.boardingZone) {
                listOf(
                    R.string.reservation_group to pass.boardingGroup,
                    R.string.reservation_zone to pass.boardingZone
                ).filter { !it.second.isNullOrBlank() }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val compact = maxHeight < 650.dp
                val landscape = maxWidth > maxHeight
                val spacing = if (compact) AppSpacing.p4 else AppSpacing.p8
                val padding = if (compact) AppSpacing.p8 else AppSpacing.p16

                val flightInformation: @Composable () -> Unit = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.p16, vertical = padding),
                        verticalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.reservation_boarding_passenger),
                                    fontSize = AppTextSizes.t12,
                                    color = Palette.lightBlack
                                )
                                Text(
                                    text = pass.passengerName,
                                    fontSize = if (compact) AppTextSizes.t18 else AppTextSizes.t22,
                                    fontWeight = FontWeight.Bold,
                                    color = Palette.black,
                                    maxLines = if (compact) 1 else 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = stringResource(R.string.reservation_boarding_flight),
                                    fontSize = AppTextSizes.t12,
                                    color = Palette.lightBlack
                                )
                                Text(
                                    text = pass.flightNumber,
                                    fontSize = if (compact) AppTextSizes.t18 else AppTextSizes.t22,
                                    fontWeight = FontWeight.Bold,
                                    color = Palette.secondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pass.cabinClassCode,
                                fontSize = AppTextSizes.t12,
                                fontWeight = FontWeight.Bold,
                                color = Palette.white,
                                modifier = Modifier
                                    .background(Palette.secondary, AppShapes.b5)
                                    .padding(horizontal = AppSpacing.p8, vertical = AppSpacing.p4)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(AppSpacing.p8)
                                        .background(statusColor, CircleShape)
                                )
                                Text(
                                    text = stringResource(flight.flightStatus.title),
                                    color = statusColor,
                                    fontSize = AppTextSizes.t14,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        HorizontalDivider(color = Palette.silverGray)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                        ) {
                            BoardingPassAirport(
                                label = R.string.departure_date_placeholder,
                                iata = pass.originIata,
                                city = originCity,
                                date = departure,
                                scheduledDate = flight.scheduledDepartureUtc,
                                timezone = flight.originTimezone,
                                compact = compact,
                                modifier = Modifier.weight(1f)
                            )

                            Box(
                                modifier = Modifier.weight(0.7f),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(AppDimensions.s4)
                                ) {
                                    drawLine(
                                        color = Palette.primary,
                                        start = center.copy(x = 0f),
                                        end = center.copy(x = size.width),
                                        strokeWidth = AppDimensions.bw1.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(AppSpacing.p4.toPx(), AppSpacing.p4.toPx())
                                        )
                                    )
                                }
                                Icon(
                                    painter = painterResource(R.drawable.ic_aircraft),
                                    contentDescription = null,
                                    tint = Palette.primary,
                                    modifier = Modifier
                                        .background(Palette.white)
                                        .padding(horizontal = AppSpacing.p4)
                                        .size(if (compact) AppDimensions.ic24 else AppDimensions.ic30)
                                        .rotate(90f)
                                )
                            }

                            BoardingPassAirport(
                                label = R.string.arrival_date_placeholder,
                                iata = pass.destinationIata,
                                city = destinationCity,
                                date = arrival,
                                scheduledDate = flight.scheduledArrivalUtc,
                                timezone = flight.destinationTimezone,
                                compact = compact,
                                isArrival = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                val qrContent: @Composable (Modifier) -> Unit = { qrModifier ->
                    Column(
                        modifier = qrModifier,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                used -> Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_check),
                                        contentDescription = null,
                                        tint = Palette.primary,
                                        modifier = Modifier.size(if (compact) AppDimensions.ic48 else AppDimensions.ic100)
                                    )
                                    Text(
                                        text = stringResource(R.string.reservation_pass_used),
                                        color = Palette.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = AppTextSizes.t20
                                    )
                                }

                                expired -> Text(
                                    text = stringResource(R.string.reservation_pass_expired),
                                    color = Palette.lightBlack,
                                    fontSize = AppTextSizes.t18,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )

                                qr != null -> Image(
                                    bitmap = qr,
                                    contentDescription = stringResource(R.string.reservation_boarding_qr),
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.None
                                )

                                else -> Text(
                                    text = stringResource(R.string.reservation_qr_unavailable),
                                    color = Palette.error,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.reservation_reference),
                                fontSize = AppTextSizes.t14,
                                color = Palette.lightBlack
                            )
                            Text(
                                text = pass.bookingReference,
                                color = Palette.secondaryBlack,
                                fontSize = AppTextSizes.t18,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                val boardingInformation: @Composable () -> Unit = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.p12, vertical = padding),
                        verticalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .clip(AppShapes.b10)
                                .background(Palette.lightGray),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(Palette.primary)
                                    .padding(AppSpacing.p8),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_seat),
                                    contentDescription = null,
                                    tint = Palette.white,
                                    modifier = Modifier.size(AppDimensions.ic24)
                                )
                                Text(
                                    text = stringResource(R.string.seat),
                                    fontSize = AppTextSizes.t14,
                                    color = Palette.white
                                )
                                Text(
                                    text = pass.seatNumber.ifBlank { notAssigned },
                                    color = Palette.white,
                                    fontSize = if (compact) AppTextSizes.t24 else AppTextSizes.t32,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1.7f)
                                    .padding(if (compact) AppSpacing.p8 else AppSpacing.p12),
                                verticalArrangement = Arrangement.spacedBy(spacing)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                ) {
                                    BoardingPassValue(
                                        label = R.string.reservation_terminal,
                                        value = pass.terminal?.takeIf { it.isNotBlank() } ?: notAssigned,
                                        valueSize = if (compact) AppTextSizes.t18 else AppTextSizes.t24,
                                        modifier = Modifier.weight(1f)
                                    )
                                    BoardingPassValue(
                                        label = R.string.reservation_gate,
                                        value = pass.gate?.takeIf { it.isNotBlank() } ?: notAssigned,
                                        valueSize = if (compact) AppTextSizes.t18 else AppTextSizes.t24,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                HorizontalDivider(color = Palette.silverGray)

                                BoardingPassValue(
                                    label = R.string.reservation_boarding_time,
                                    value = boarding.formatFlightTime(flight.originTimezone),
                                    modifier = Modifier.fillMaxWidth(),
                                    valueSize = if (compact) AppTextSizes.t18 else AppTextSizes.t22
                                )
                            }
                        }

                        if (boardingDetails.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = AppSpacing.p4),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                            ) {
                                boardingDetails.forEach { [label, value] ->
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8, Alignment.CenterHorizontally),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(label),
                                            fontSize = AppTextSizes.t14,
                                            color = Palette.lightBlack
                                        )
                                        Text(
                                            text = value.orEmpty(),
                                            fontSize = AppTextSizes.t16,
                                            fontWeight = FontWeight.Bold,
                                            color = Palette.secondaryBlack
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (landscape) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            flightInformation()
                            boardingInformation()
                        }

                        qrContent(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(AppSpacing.p12)
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        flightInformation()

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (compact) AppSpacing.p12 else AppSpacing.p20)
                                .clipToBounds()
                        ) {
                            val radius = size.height / 2f

                            drawLine(
                                color = Palette.silverGray,
                                start = Offset(radius, center.y),
                                end = Offset(size.width - radius, center.y),
                                strokeWidth = AppDimensions.bw2.toPx(),
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(AppSpacing.p8.toPx(), AppSpacing.p4.toPx())
                                )
                            )
                            drawCircle(
                                color = Palette.lightGray,
                                radius = radius,
                                center = Offset(0f, center.y)
                            )
                            drawCircle(
                                color = Palette.lightGray,
                                radius = radius,
                                center = Offset(size.width, center.y)
                            )
                        }

                        qrContent(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.p16)
                        )

                        boardingInformation()
                    }
                }
            }
        }

        if (passes.size > 1) {
            HorizontalDivider(color = Palette.silverGray)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p8),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.reservation_pass_index,
                        pagerState.currentPage.coerceAtMost(passes.lastIndex) + 1,
                        passes.size
                    ),
                    color = Palette.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = AppTextSizes.t14
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(passes.size) { index ->
                        Box(
                            modifier = Modifier
                                .size(
                                    width = if (pagerState.currentPage == index) AppSpacing.p20 else AppSpacing.p8,
                                    height = AppSpacing.p8
                                )
                                .background(
                                    if (pagerState.currentPage == index) Palette.primary else Palette.silverGray,
                                    CircleShape
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardingPassAirport(
    @StringRes label: Int,
    iata: String,
    city: String,
    date: OffsetDateTime,
    scheduledDate: OffsetDateTime,
    timezone: String,
    compact: Boolean,
    modifier: Modifier = Modifier,
    isArrival: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (isArrival) Alignment.End else Alignment.Start
    ) {
        Text(
            text = stringResource(label),
            fontSize = AppTextSizes.t12,
            color = Palette.lightBlack
        )
        Text(
            text = iata,
            color = Palette.secondaryBlack,
            fontSize = if (compact) AppTextSizes.t24 else AppTextSizes.t32,
            fontWeight = FontWeight.Bold
        )
        if (city.isNotBlank()) {
            Text(
                text = city,
                fontSize = AppTextSizes.t14,
                color = Palette.lightBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (isArrival) TextAlign.End else TextAlign.Start
            )
        }
        Text(
            text = date.formatFlightTime(timezone),
            fontSize = if (compact) AppTextSizes.t22 else AppTextSizes.t28,
            fontWeight = FontWeight.Bold,
            color = Palette.black
        )
        if (date != scheduledDate) {
            Text(
                text = scheduledDate.formatFlightTime(timezone),
                fontSize = AppTextSizes.t12,
                color = Palette.blackGray,
                textDecoration = TextDecoration.LineThrough
            )
        }
        Text(
            text = date.formatFlightDate(timezone),
            fontSize = AppTextSizes.t12,
            color = Palette.lightBlack
        )
    }
}

@Composable
private fun BoardingPassValue(
    @StringRes label: Int,
    value: String,
    modifier: Modifier = Modifier,
    valueSize: TextUnit = AppTextSizes.t24
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p2)
    ) {
        Text(
            text = stringResource(label),
            fontSize = AppTextSizes.t12,
            color = Palette.lightBlack,
            textAlign = TextAlign.Center
        )
        Text(
            text = value,
            fontSize = valueSize,
            fontWeight = FontWeight.Bold,
            color = Palette.secondaryBlack,
            textAlign = TextAlign.Center
        )
    }
}