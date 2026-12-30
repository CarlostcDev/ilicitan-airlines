package com.carlostcdev.ilicitanairlines.ui.screens.reservations.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.BoardingPassResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.CheckinResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationFlightResponse
import com.carlostcdev.ilicitanairlines.model.enums.FlightStatus
import com.carlostcdev.ilicitanairlines.model.enums.TicketStatus
import com.carlostcdev.ilicitanairlines.ui.components.buttons.ActionButton
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightDate
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightTime
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@Composable
internal fun BoardingPassContent(
    flight: ReservationFlightResponse,
    passes: List<BoardingPassResponse>,
    status: RequestStatus<CheckinResponse>,
    enabled: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (passes.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
                    ActionButton(text = stringResource(R.string.retry), icon = R.drawable.ic_refresh, onClick = onRefresh, enabled = enabled)
                }
            }
        }
        return
    }

    val firstUnused = passes.indexOfFirst { it.status == TicketStatus.CHECKED_IN }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = firstUnused, pageCount = { passes.size })

    LaunchedEffect(passes) {
        if (passes.getOrNull(pagerState.currentPage)?.status == TicketStatus.BOARDED &&
            passes.getOrNull(firstUnused)?.status == TicketStatus.CHECKED_IN) {
            pagerState.animateScrollToPage(firstUnused)
        }
    }

    Column(modifier = modifier.fillMaxSize().background(Palette.white)) {
        Text(
            text = pluralStringResource(R.plurals.reservation_boarding_pass_label, passes.size),
            fontSize = AppTextSizes.t20,
            fontWeight = FontWeight.Bold,
            color = Palette.black,
            modifier = Modifier.padding(AppSpacing.p12)
        )
        HorizontalPager(
            state = pagerState,
            key = { passes[it].id },
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) { page ->
            val pass = passes.getOrNull(page) ?: return@HorizontalPager
            val used = pass.status == TicketStatus.BOARDED
            val expired = flight.flightStatus in setOf(FlightStatus.DEPARTED, FlightStatus.ARRIVED, FlightStatus.CANCELLED)
            val qr = remember(pass.qrPayload, used, expired) {
                if (used || expired || pass.qrPayload.isBlank()) null else runCatching {
                    val matrix = QRCodeWriter().encode(pass.qrPayload, BarcodeFormat.QR_CODE, 512, 512)
                    val pixels = IntArray(matrix.width * matrix.height) { index ->
                        if (matrix[index % matrix.width, index / matrix.width]) Palette.darkBlack.toArgb() else Palette.white.toArgb()
                    }
                    Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888).asImageBitmap()
                }.getOrNull()
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val qrSize = minOf(
                    (maxWidth - AppSpacing.p32).coerceAtLeast(AppSpacing.p0),
                    (maxHeight * 0.46f).coerceAtLeast(AppDimensions.s255)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Palette.primary)
                                .padding(horizontal = AppSpacing.p20, vertical = AppSpacing.p8),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        fontSize = AppTextSizes.t14,
                                        color = Palette.white,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = pass.flightNumber,
                                        fontSize = AppTextSizes.t28,
                                        color = Palette.white,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = onRefresh, enabled = enabled) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_refresh),
                                        contentDescription = stringResource(R.string.reservation_refresh_passes),
                                        tint = if (enabled) Palette.white else Palette.silverGray,
                                        modifier = Modifier.size(AppDimensions.ic24)
                                    )
                                }
                            }
                            Text(
                                text = pass.passengerName,
                                fontSize = AppTextSizes.t24,
                                fontWeight = FontWeight.Bold,
                                color = Palette.white
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(pass.originIata, fontSize = AppTextSizes.t32, fontWeight = FontWeight.Bold, color = Palette.white)
                                Box(
                                    modifier = Modifier.weight(1f).padding(horizontal = AppSpacing.p12),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxWidth().height(AppDimensions.s4)) {
                                        drawLine(
                                            color = Palette.white,
                                            start = center.copy(x = 0f),
                                            end = center.copy(x = size.width),
                                            strokeWidth = AppDimensions.bw1.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(AppSpacing.p4.toPx(), AppSpacing.p4.toPx()))
                                        )
                                    }
                                    Icon(
                                        painter = painterResource(R.drawable.ic_aircraft),
                                        contentDescription = null,
                                        tint = Palette.white,
                                        modifier = Modifier.background(Palette.primary).padding(horizontal = AppSpacing.p4).size(AppDimensions.ic30).rotate(90f)
                                    )
                                }
                                Text(pass.destinationIata, fontSize = AppTextSizes.t32, fontWeight = FontWeight.Bold, color = Palette.white)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(pass.departureUtc.formatFlightDate(flight.originTimezone), fontSize = AppTextSizes.t14, color = Palette.white)
                                Text(pass.departureUtc.formatFlightTime(flight.originTimezone), fontSize = AppTextSizes.t18, fontWeight = FontWeight.Bold, color = Palette.white)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.p8, horizontal = AppSpacing.p12),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                        ) {
                            listOf(
                                R.string.seat to pass.seatNumber,
                                R.string.reservation_terminal to pass.terminal,
                                R.string.reservation_gate to pass.gate
                            ).forEach { [label, value] ->
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(stringResource(label), color = Palette.secondary, fontSize = AppTextSizes.t14)
                                    Text(
                                        text = value ?: stringResource(R.string.reservation_not_assigned),
                                        color = Palette.primary,
                                        fontSize = AppTextSizes.t28,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().background(Palette.lightGray).padding(horizontal = AppSpacing.p20, vertical = AppSpacing.p8),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                        ) {
                            listOf(
                                R.string.reservation_cabin to pass.cabinClassCode,
                                R.string.reservation_group to pass.boardingGroup,
                                R.string.reservation_zone to pass.boardingZone
                            ).filter { !it.second.isNullOrBlank() }.forEach { [label, value] ->
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(stringResource(label), fontSize = AppTextSizes.t12, color = Palette.secondary)
                                    Text(value.orEmpty(), fontSize = AppTextSizes.t16, fontWeight = FontWeight.Bold, color = Palette.primary)
                                }
                            }
                        }

                        Canvas(modifier = Modifier.fillMaxWidth().height(AppSpacing.p8).padding(horizontal = AppSpacing.p12)) {
                            drawLine(
                                color = Palette.secondary,
                                start = center.copy(x = 0f),
                                end = center.copy(x = size.width),
                                strokeWidth = AppDimensions.bw1.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(AppSpacing.p8.toPx(), AppSpacing.p4.toPx()))
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p4),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(qrSize),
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
                                        modifier = Modifier.size(AppDimensions.ic100)
                                    )
                                    Text(stringResource(R.string.reservation_pass_used), color = Palette.primary, fontWeight = FontWeight.Bold, fontSize = AppTextSizes.t20)
                                }
                                expired -> Text(
                                    text = stringResource(R.string.reservation_pass_expired),
                                    fontSize = AppTextSizes.t18,
                                    fontWeight = FontWeight.Bold,
                                    color = Palette.lightBlack,
                                    textAlign = TextAlign.Center
                                )
                                qr != null -> Image(
                                    bitmap = qr,
                                    contentDescription = stringResource(R.string.reservation_boarding_qr),
                                    modifier = Modifier.fillMaxSize(),
                                    filterQuality = FilterQuality.None
                                )
                                else -> Text(
                                    text = stringResource(R.string.reservation_qr_unavailable),
                                    color = Palette.error,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.reservation_reference),
                            fontSize = AppTextSizes.t12,
                            color = Palette.secondary
                        )
                        Text(
                            text = pass.bookingReference,
                            color = Palette.primary,
                            fontSize = AppTextSizes.t24,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (passes.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p8),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.reservation_pass_index, pagerState.currentPage.coerceAtMost(passes.lastIndex) + 1, passes.size),
                    color = Palette.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = AppTextSizes.t14
                )
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4), verticalAlignment = Alignment.CenterVertically) {
                    repeat(passes.size) { index ->
                        Box(
                            modifier = Modifier
                                .size(AppSpacing.p8)
                                .background(if (pagerState.currentPage == index) Palette.primary else Palette.silverGray, CircleShape)
                        )
                    }
                }
            }
        }
    }
}
