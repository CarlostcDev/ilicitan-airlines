package com.carlostcdev.ilicitanairlines.ui.screens.reservations.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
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
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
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
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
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

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p8),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.reservation_boarding_passes),
                fontSize = AppTextSizes.t20,
                fontWeight = FontWeight.Bold,
                color = Palette.black
            )
            if (passes.size > 1) Text(
                text = stringResource(R.string.reservation_pass_index, pagerState.currentPage.coerceAtMost(passes.lastIndex) + 1, passes.size),
                fontSize = AppTextSizes.t14,
                fontWeight = FontWeight.Bold,
                color = Palette.primary
            )
        }
        HorizontalPager(
            state = pagerState,
            key = { passes[it].id },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalAlignment = Alignment.Top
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

            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.p12),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppShapes.b15)
                        .border(AppDimensions.bw2, Palette.secondaryBlack, AppShapes.b15),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Palette.secondaryBlack).padding(AppSpacing.p16),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(stringResource(R.string.app_name), color = Palette.white, fontSize = AppTextSizes.t14, fontWeight = FontWeight.Bold)
                            Text(pass.flightNumber, color = Palette.white, fontSize = AppTextSizes.t24, fontWeight = FontWeight.Bold)
                        }
                        Icon(
                            painter = painterResource(R.drawable.ic_flight_ticket),
                            contentDescription = null,
                            tint = Palette.white,
                            modifier = Modifier.size(AppDimensions.ic40)
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(AppSpacing.p16),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                    ) {
                        Text(
                            text = pass.passengerName,
                            fontSize = AppTextSizes.t20,
                            fontWeight = FontWeight.Bold,
                            color = Palette.black
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pass.originIata, fontSize = AppTextSizes.t28, fontWeight = FontWeight.Bold, color = Palette.black)
                            Icon(
                                painter = painterResource(R.drawable.ic_aircraft),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier.size(AppDimensions.ic30).rotate(90f)
                            )
                            Text(pass.destinationIata, fontSize = AppTextSizes.t28, fontWeight = FontWeight.Bold, color = Palette.black)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(pass.departureUtc.formatFlightDate(flight.originTimezone), fontSize = AppTextSizes.t14, color = Palette.lightBlack)
                            Text(pass.departureUtc.formatFlightTime(flight.originTimezone), fontWeight = FontWeight.Bold, color = Palette.black)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().background(Palette.lightGray, AppShapes.b10).padding(AppSpacing.p12),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                        ) {
                            listOf(
                                R.string.seat to pass.seatNumber,
                                R.string.reservation_terminal to pass.terminal,
                                R.string.reservation_gate to pass.gate
                            ).forEach { (label, value) ->
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(stringResource(label), color = Palette.lightBlack, fontSize = AppTextSizes.t12)
                                    Text(
                                        text = value ?: stringResource(R.string.reservation_not_assigned),
                                        color = Palette.primary,
                                        fontSize = AppTextSizes.t24,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)) {
                            listOf(
                                R.string.reservation_cabin to pass.cabinClassCode,
                                R.string.reservation_group to pass.boardingGroup,
                                R.string.reservation_zone to pass.boardingZone
                            ).filter { !it.second.isNullOrBlank() }.forEach { (label, value) ->
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stringResource(label), fontSize = AppTextSizes.t12, color = Palette.lightBlack)
                                    Text(value.orEmpty(), fontWeight = FontWeight.Bold, color = Palette.black)
                                }
                            }
                        }
                    }

                    Canvas(modifier = Modifier.fillMaxWidth().height(AppDimensions.s4)) {
                        drawLine(
                            color = Palette.secondaryBlack,
                            start = center.copy(x = 0f),
                            end = center.copy(x = size.width),
                            strokeWidth = AppDimensions.bw2.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(AppSpacing.p4.toPx(), AppSpacing.p4.toPx()))
                        )
                        drawCircle(Palette.white, AppSpacing.p8.toPx(), center.copy(x = 0f))
                        drawCircle(Palette.white, AppSpacing.p8.toPx(), center.copy(x = size.width))
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(AppSpacing.p12),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (used) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier.size(AppDimensions.ic48)
                            )
                            Text(stringResource(R.string.reservation_pass_used), color = Palette.primary, fontWeight = FontWeight.Bold, fontSize = AppTextSizes.t18)
                        } else if (expired) {
                            Text(stringResource(R.string.reservation_pass_expired), fontWeight = FontWeight.Bold, color = Palette.lightBlack)
                        } else if (qr != null) {
                            Image(
                                bitmap = qr,
                                contentDescription = stringResource(R.string.reservation_boarding_qr),
                                modifier = Modifier.widthIn(max = AppDimensions.s255).fillMaxWidth().aspectRatio(1f),
                                filterQuality = FilterQuality.None
                            )
                        } else {
                            Text(stringResource(R.string.reservation_qr_unavailable), color = Palette.error)
                        }
                        Text(pass.bookingReference, color = Palette.secondaryBlack, fontSize = AppTextSizes.t18, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (passes.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.p4),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4, Alignment.CenterHorizontally)
            ) {
                repeat(passes.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(AppSpacing.p8)
                            .background(if (pagerState.currentPage == index) Palette.primary else Palette.silverGray, CircleShape)
                    )
                }
            }
            Text(
                text = stringResource(R.string.reservation_pass_swipe),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = Palette.lightBlack,
                fontSize = AppTextSizes.t12
            )
        }
        ActionButton(
            text = stringResource(R.string.reservation_refresh_passes),
            icon = R.drawable.ic_refresh,
            enabled = enabled,
            onClick = onRefresh,
            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p8)
        )
    }
}
