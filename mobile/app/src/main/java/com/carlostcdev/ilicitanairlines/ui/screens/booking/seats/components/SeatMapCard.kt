package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private enum class SeatVisual(
    @StringRes val title: Int,
    val color: Color,
    val outline: Color
) {
    AVAILABLE(R.string.seat_available, Palette.lightGray, Palette.primary),
    SELECTED(R.string.seat_chosen, Palette.primary, Palette.primary),
    GROUP(R.string.seat_group, Palette.secondaryBlack, Palette.secondaryBlack),
    OCCUPIED(R.string.seat_occupied, Palette.silverGray, Palette.gray)
}

@Composable
fun SeatMapCard(
    seatMap: SeatMapResponse,
    seatOwners: Map<Long, Int>,
    passengerNumber: Int,
    showGroup: Boolean,
    onSelectSeat: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val seatsByCoordinate = remember(seatMap) { seatMap.seats.associateBy { it.number to it.letter } }
    val rows = remember(seatMap) { seatMap.seats.map { it.number }.distinct().sorted() }
    val groups = remember(seatMap) {
        val columns = seatMap.seats.map { it.letter }.distinct().sorted()
        when (columns.size) {
            4 -> if (columns.last() > 'F') listOf(columns.take(1), columns.subList(1, 3), columns.takeLast(1))
            else columns.chunked(2)
            7 -> listOf(columns.take(2), columns.subList(2, 5), columns.takeLast(2))
            8 -> listOf(columns.take(2), columns.subList(2, 6), columns.takeLast(2))
            9 -> columns.chunked(3)
            10 -> listOf(columns.take(3), columns.subList(3, 7), columns.takeLast(3))
            else -> if (columns.size <= 1) listOf(columns)
            else listOf(columns.take(columns.size / 2), columns.drop(columns.size / 2))
        }.filter { it.isNotEmpty() }
    }

    val listState = rememberLazyListState()
    val horizontalState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val visibleRows by remember(rows, listState) {
        derivedStateOf {
            val first = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.index ?: 0
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: first
            (rows.getOrNull(first) ?: seatMap.minRow) to (rows.getOrNull(last) ?: seatMap.minRow)
        }
    }

    val seatWidth = AppDimensions.s48
    val aisleWidth = AppSpacing.p24
    val contentWidth = seatWidth * groups.sumOf { it.size } +
            aisleWidth * (groups.size - 1).coerceAtLeast(0) + AppSpacing.p32

    Column(modifier = modifier.fillMaxSize().background(Palette.white)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.p8, vertical = AppSpacing.p4),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SeatVisual.entries.filter { showGroup || it != SeatVisual.GROUP }.forEach { visual ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    Box(
                        modifier = Modifier.size(AppDimensions.ic14).drawBehind {
                            val radius = CornerRadius(AppSpacing.p4.toPx())
                            drawRoundRect(visual.color, cornerRadius = radius)
                            drawRoundRect(visual.outline, cornerRadius = radius, style = Stroke(AppDimensions.bw1.toPx()))
                        }
                    )
                    Text(
                        text = stringResource(visual.title),
                        fontSize = AppTextSizes.t12,
                        color = Palette.lightBlack
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.p12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { scope.launch { listState.scrollToItem(0) } },
                enabled = listState.canScrollBackward,
                modifier = Modifier.size(AppDimensions.ic40)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_down),
                    contentDescription = stringResource(R.string.seat_first_row),
                    tint = if (listState.canScrollBackward) Palette.primary else Palette.gray,
                    modifier = Modifier.size(AppDimensions.ic20).rotate(180f)
                )
            }
            Text(
                text = stringResource(R.string.seat_rows_visible, visibleRows.first, visibleRows.second),
                fontSize = AppTextSizes.t12,
                color = Palette.lightBlack
            )
            IconButton(
                onClick = { if (rows.isNotEmpty()) scope.launch { listState.scrollToItem(rows.lastIndex) } },
                enabled = listState.canScrollForward,
                modifier = Modifier.size(AppDimensions.ic40)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_down),
                    contentDescription = stringResource(R.string.seat_last_row),
                    tint = if (listState.canScrollForward) Palette.primary else Palette.gray,
                    modifier = Modifier.size(AppDimensions.ic20)
                )
            }
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val viewportWidth = maxWidth
            val mapWidth = maxOf(viewportWidth, contentWidth)

            LaunchedEffect(passengerNumber, seatMap, mapWidth) {
                val seat = seatMap.seats.firstOrNull { seatOwners[it.id] == passengerNumber } ?: return@LaunchedEffect
                val index = rows.indexOf(seat.number)

                if (index >= 0 && listState.layoutInfo.visibleItemsInfo.none { it.index == index }) {
                    listState.scrollToItem(index)
                }

                val group = groups.indexOfFirst { seat.letter in it }
                if (group >= 0 && mapWidth > viewportWidth) {
                    val preceding = groups.take(group).sumOf { it.size } + groups[group].indexOf(seat.letter)
                    val target = (mapWidth - contentWidth) / 2 + AppSpacing.p16 +
                            seatWidth * preceding + aisleWidth * group + seatWidth / 2
                    val maxScroll = snapshotFlow { horizontalState.maxValue }.first { it != Int.MAX_VALUE }
                    val targetPx = with(density) { (target - viewportWidth / 2).roundToPx() }
                    horizontalState.scrollTo(targetPx.coerceIn(0, maxScroll))
                }
            }

            Box(
                modifier = Modifier.fillMaxSize().horizontalScroll(horizontalState)
            ) {
                Column(
                    modifier = Modifier
                        .width(mapWidth)
                        .fillMaxHeight()
                        .drawBehind {
                            val edge = AppSpacing.p8.toPx()
                            val shoulder = AppSpacing.p16.toPx()
                            val nose = AppSpacing.p24.toPx()
                            val fuselage = Path().apply {
                                moveTo(edge, size.height)
                                lineTo(edge, nose)
                                quadraticTo(edge, 0f, edge + shoulder, 0f)
                                lineTo(size.width - edge - shoulder, 0f)
                                quadraticTo(size.width - edge, 0f, size.width - edge, nose)
                                lineTo(size.width - edge, size.height)
                            }
                            drawRect(Palette.lightGray)
                            drawPath(fuselage, Palette.white)
                            drawPath(fuselage, Palette.silverGray, style = Stroke(AppDimensions.bw2.toPx()))
                        }
                        .padding(horizontal = AppSpacing.p16)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(AppDimensions.ic28),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        groups.forEachIndexed { index, group ->
                            if (index > 0) Spacer(Modifier.width(aisleWidth))
                            group.forEach { letter ->
                                Text(
                                    text = letter.toString(),
                                    modifier = Modifier.width(seatWidth),
                                    color = Palette.lightBlack,
                                    fontSize = AppTextSizes.t12,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        items(items = rows, key = { it }) { row ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                groups.forEachIndexed { index, group ->
                                    if (index > 0) {
                                        Text(
                                            text = row.toString(),
                                            modifier = Modifier.width(aisleWidth),
                                            textAlign = TextAlign.Center,
                                            fontSize = AppTextSizes.t12,
                                            color = Palette.lightBlack
                                        )
                                    }
                                    group.forEach { letter ->
                                        val seat = seatsByCoordinate[row to letter]

                                        if (seat == null) {
                                            Spacer(Modifier.size(seatWidth))
                                        } else {
                                            AircraftSeat(
                                                seat = seat,
                                                owner = seatOwners[seat.id],
                                                passengerNumber = passengerNumber,
                                                onClick = { onSelectSeat(seat.id) },
                                                modifier = Modifier.size(seatWidth)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (horizontalState.maxValue in 1 until Int.MAX_VALUE) {
            Text(
                text = stringResource(R.string.seat_horizontal_scroll),
                fontSize = AppTextSizes.t12,
                color = Palette.lightBlack,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.p4)
            )
        }
    }
}

@Composable
private fun AircraftSeat(
    seat: SeatResponse,
    owner: Int?,
    passengerNumber: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = when {
        !seat.available -> SeatVisual.OCCUPIED
        owner == passengerNumber -> SeatVisual.SELECTED
        owner != null -> SeatVisual.GROUP
        else -> SeatVisual.AVAILABLE
    }
    val enabled = visual == SeatVisual.AVAILABLE || visual == SeatVisual.SELECTED
    val description = if (visual == SeatVisual.GROUP && owner != null) {
        stringResource(R.string.seat_group_description, seat.value, owner)
    } else {
        stringResource(R.string.seat_accessibility, seat.value, stringResource(visual.title))
    }

    Box(
        modifier = modifier
            .semantics { contentDescription = description }
            .selectable(
                selected = visual == SeatVisual.SELECTED,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(AppSpacing.p4)
            .drawBehind {
                val arm = AppSpacing.p4.toPx()
                val inset = AppSpacing.p4.toPx()
                val stroke = AppDimensions.bw1.toPx()
                val radius = CornerRadius(AppSpacing.p4.toPx())
                val backHeight = size.height * 0.62f
                val cushionTop = size.height * 0.42f

                drawRoundRect(
                    color = visual.color,
                    topLeft = Offset(inset, 0f),
                    size = Size(size.width - inset * 2, backHeight),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = visual.outline,
                    topLeft = Offset(inset, 0f),
                    size = Size(size.width - inset * 2, backHeight),
                    cornerRadius = radius,
                    style = Stroke(stroke)
                )
                drawRoundRect(
                    color = visual.color,
                    topLeft = Offset(0f, cushionTop),
                    size = Size(size.width, size.height - cushionTop),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = visual.outline,
                    topLeft = Offset(0f, cushionTop),
                    size = Size(size.width, size.height - cushionTop),
                    cornerRadius = radius,
                    style = Stroke(stroke)
                )
                listOf(0f, size.width - arm).forEach { x ->
                    drawRoundRect(
                        color = visual.outline,
                        topLeft = Offset(x, cushionTop),
                        size = Size(arm, size.height - cushionTop - stroke),
                        cornerRadius = CornerRadius(stroke)
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        when (visual) {
            SeatVisual.SELECTED -> Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = Palette.white,
                modifier = Modifier.size(AppDimensions.ic20)
            )
            SeatVisual.GROUP -> Text(
                text = stringResource(R.string.seat_passenger_short, requireNotNull(owner)),
                color = Palette.white,
                fontSize = AppTextSizes.t12,
                fontWeight = FontWeight.Bold
            )
            else -> Unit
        }
    }
}
