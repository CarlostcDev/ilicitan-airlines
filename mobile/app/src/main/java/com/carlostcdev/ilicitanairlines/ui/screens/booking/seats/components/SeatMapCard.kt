package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlin.math.ceil
import kotlin.math.roundToInt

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

private data class MapPosition(val offset: IntOffset, val size: IntSize)

private data class MapLabel(val value: String, val position: MapPosition)

private data class MapSeat(val seat: SeatResponse, val position: MapPosition)

private data class CabinLayout(
    val size: IntSize,
    val aircraftScale: Float,
    val seatArea: MapPosition,
    val rowHeight: Int,
    val seatHeight: Int,
    val labels: List<MapLabel>,
    val seats: List<MapSeat>
)

@Composable
fun SeatMapCard(
    seatMap: SeatMapResponse,
    seatOwners: Map<Long, Int>,
    passengerNumber: Int,
    showGroup: Boolean,
    onSelectSeat: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val prices = remember(seatMap) { seatMap.seats.filter { it.available }.map { it.price }.distinct().sorted() }
    val showPrices = prices.size > 1
    val density = LocalDensity.current
    val seatWidth = with(density) { AppDimensions.s48.roundToPx() }
    val seatHeight = with(density) { AppDimensions.ic40.roundToPx() }
    val rowHeight = with(density) { (if (showPrices) AppDimensions.s56 + AppSpacing.p4 else AppDimensions.s48).roundToPx() }
    val aisleWidth = with(density) { AppSpacing.p24.roundToPx() }
    val sideMargin = with(density) { AppSpacing.p24.roundToPx() }
    val labelHeight = with(density) { AppDimensions.ic24.roundToPx() }

    val cabin = remember(seatMap, seatWidth, seatHeight, rowHeight, aisleWidth, sideMargin, labelHeight) {
        buildCabinLayout(seatMap, seatWidth, seatHeight, rowHeight, aisleWidth, sideMargin, labelHeight)
    }

    Column(modifier = modifier.fillMaxSize().background(Palette.white)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.p8),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SeatVisual.entries.filter { showGroup || it != SeatVisual.GROUP }.forEach { visual ->
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AircraftSeat(
                        visual = visual,
                        modifier = Modifier.size(AppDimensions.ic28)
                    )
                    Column {
                        Text(
                            text = stringResource(visual.title),
                            fontSize = AppTextSizes.t12,
                            fontWeight = FontWeight.Medium,
                            color = Palette.black
                        )
                        if (visual == SeatVisual.AVAILABLE && prices.isNotEmpty()) {
                            Text(
                                text = if (showPrices) {
                                    stringResource(R.string.seat_price_from, stringResource(R.string.price, prices.first()))
                                } else {
                                    seatPrice(prices.first())
                                },
                                fontSize = AppTextSizes.t10,
                                color = Palette.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        if (cabin.seats.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.list_empty, stringResource(R.string.seats).lowercase()))
            }
            return@Column
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            val viewport = IntSize(constraints.maxWidth, constraints.maxHeight)
            if (viewport.width <= 0 || viewport.height <= 0) return@BoxWithConstraints

            val fitScale = (viewport.width.toFloat() / cabin.seatArea.size.width).coerceAtMost(1.25f)
            val aircraftFit = minOf(viewport.width.toFloat() / cabin.size.width, viewport.height.toFloat() / cabin.size.height)
            val minZoom = (aircraftFit / fitScale).coerceAtMost(1f)
            val area = cabin.seatArea
            val initialPadding = with(density) { AppSpacing.p24.toPx() }
            val initialOffset = boundOffset(
                Offset(
                    viewport.width / 2f - (area.offset.x + area.size.width / 2f) * fitScale,
                    -area.offset.y * fitScale + ((viewport.height - area.size.height * fitScale) / 2f).coerceAtLeast(initialPadding)
                ),
                viewport, cabin.size, fitScale
            )
            var zoom by rememberSaveable(cabin.size, area) { mutableFloatStateOf(1f) }
            var offsetX by rememberSaveable(cabin.size, area) { mutableFloatStateOf(initialOffset.x) }
            var offsetY by rememberSaveable(cabin.size, area) { mutableFloatStateOf(initialOffset.y) }
            val positions = remember(cabin) { cabin.labels.map { it.position } + cabin.seats.map { it.position } }

            LaunchedEffect(viewport, cabin.size, passengerNumber) {
                zoom = zoom.coerceIn(minZoom, 4f)
                val scale = fitScale * zoom
                var offset = boundOffset(Offset(offsetX, offsetY), viewport, cabin.size, scale)
                val selected = cabin.seats.firstOrNull { seatOwners[it.seat.id] == passengerNumber }

                if (selected != null) {
                    val position = selected.position
                    val center = Offset(
                        position.offset.x + position.size.width / 2f,
                        position.offset.y + position.size.height / 2f
                    )
                    val visible = offset + center * scale
                    if (visible.x !in 0f..viewport.width.toFloat() || visible.y !in 0f..viewport.height.toFloat()) {
                        offset = boundOffset(
                            Offset(viewport.width / 2f, viewport.height / 2f) - center * scale,
                            viewport, cabin.size, scale
                        )
                    }
                }

                offsetX = offset.x
                offsetY = offset.y
            }

            Layout(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val cameraScale = fitScale * zoom
                        val offset = boundOffset(Offset(offsetX, offsetY), viewport, cabin.size, cameraScale)

                        withTransform({
                            translate(offset.x, offset.y)
                            scale(cameraScale, cameraScale, pivot = Offset.Zero)
                        }) {
                            drawAircraft(cabin)
                        }
                    }
                    .pointerInput(viewport, cabin.size, fitScale, minZoom) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)

                            var transforming = false
                            var accumulatedPan = Offset.Zero

                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val pan = event.calculatePan()
                                val gestureZoom = event.calculateZoom()

                                if (!transforming) {
                                    accumulatedPan += pan
                                    transforming = event.changes.count { it.pressed } > 1 ||
                                            accumulatedPan.getDistance() > viewConfiguration.touchSlop
                                }

                                if (transforming) {
                                    val centroid = event.calculateCentroid(useCurrent = false)

                                    if (centroid.isSpecified) {
                                        val oldScale = fitScale * zoom
                                        val newZoom = (zoom * gestureZoom).coerceIn(minZoom, 4f)
                                        val newScale = fitScale * newZoom
                                        val previous = boundOffset(Offset(offsetX, offsetY), viewport, cabin.size, oldScale)
                                        val offset = boundOffset(
                                            centroid + pan - (centroid - previous) * (newScale / oldScale),
                                            viewport, cabin.size, newScale
                                        )

                                        zoom = newZoom
                                        offsetX = offset.x
                                        offsetY = offset.y
                                    }

                                    event.changes.forEach { it.consume() }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    },
                content = {
                    cabin.labels.forEach { label ->
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label.value,
                                fontSize = AppTextSizes.t12,
                                fontWeight = FontWeight.Medium,
                                color = Palette.lightBlack
                            )
                        }
                    }

                    cabin.seats.forEach { positioned ->
                        val seat = positioned.seat
                        val owner = seatOwners[seat.id]
                        val visual = when {
                            !seat.available -> SeatVisual.OCCUPIED
                            owner == passengerNumber -> SeatVisual.SELECTED
                            owner != null -> SeatVisual.GROUP
                            else -> SeatVisual.AVAILABLE
                        }
                        val enabled = visual == SeatVisual.AVAILABLE || visual == SeatVisual.SELECTED
                        val price = seatPrice(seat.price)
                        val status = if (visual == SeatVisual.GROUP && owner != null) {
                            stringResource(R.string.seat_group_description, seat.value, owner)
                        } else {
                            stringResource(R.string.seat_accessibility, seat.value, stringResource(visual.title))
                        }
                        val description = if (seat.available) stringResource(R.string.seat_accessibility, status, price) else status

                        Column(
                            modifier = Modifier
                                .selectable(
                                    selected = visual == SeatVisual.SELECTED,
                                    enabled = enabled,
                                    role = Role.RadioButton,
                                    onClick = { onSelectSeat(seat.id) }
                                )
                                .semantics { contentDescription = description },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AircraftSeat(
                                visual = visual,
                                label = if (visual == SeatVisual.GROUP) {
                                    stringResource(R.string.seat_passenger_short, requireNotNull(owner))
                                } else null,
                                modifier = Modifier.size(AppDimensions.ic40)
                            )
                            if (showPrices && seat.available) {
                                Text(
                                    text = price,
                                    fontSize = AppTextSizes.t12,
                                    fontWeight = FontWeight.Medium,
                                    color = Palette.secondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            ) { measurables, _ ->
                val elements = measurables.zip(positions).map { [measurable, position] ->
                    measurable.measure(Constraints.fixed(position.size.width, position.size.height))
                }

                layout(viewport.width, viewport.height) {
                    val scale = fitScale * zoom
                    val offset = boundOffset(Offset(offsetX, offsetY), viewport, cabin.size, scale)

                    elements.forEachIndexed { index, placeable ->
                        val position = positions[index]
                        val x = offset.x + position.offset.x * scale
                        val y = offset.y + position.offset.y * scale

                        if (x + position.size.width * scale > 0f && x < viewport.width &&
                            y + position.size.height * scale > 0f && y < viewport.height
                        ) {
                            val left = x.roundToInt()
                            val top = y.roundToInt()

                            placeable.placeWithLayer(left, top) {
                                transformOrigin = TransformOrigin(0f, 0f)
                                scaleX = scale
                                scaleY = scale
                                translationX = x - left
                                translationY = y - top
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun seatPrice(price: Double): String =
    if (price == 0.0) stringResource(R.string.free) else stringResource(R.string.price, price)

private fun boundOffset(offset: Offset, viewport: IntSize, content: IntSize, scale: Float): Offset {
    fun bound(value: Float, available: Int, length: Int): Float {
        val remaining = available - length * scale
        return if (remaining >= 0f) remaining / 2f else value.coerceIn(remaining, 0f)
    }

    return Offset(bound(offset.x, viewport.width, content.width), bound(offset.y, viewport.height, content.height))
}

private fun buildCabinLayout(
    seatMap: SeatMapResponse,
    seatWidth: Int,
    seatHeight: Int,
    rowHeight: Int,
    aisleWidth: Int,
    sideMargin: Int,
    labelHeight: Int
): CabinLayout {
    val columns = seatMap.seats.map { it.letter }.distinct().sorted()
    val rows = seatMap.seats.map { it.number }.distinct().sorted()
    val groups = when (columns.size) {
        4 -> if (columns.last() > 'F') listOf(columns.take(1), columns.subList(1, 3), columns.takeLast(1))
        else columns.chunked(2)
        7 -> listOf(columns.take(2), columns.subList(2, 5), columns.takeLast(2))
        8 -> listOf(columns.take(2), columns.subList(2, 6), columns.takeLast(2))
        9 -> columns.chunked(3)
        10 -> listOf(columns.take(3), columns.subList(3, 7), columns.takeLast(3))
        else -> if (columns.size <= 1) listOf(columns)
        else listOf(columns.take(columns.size / 2), columns.drop(columns.size / 2))
    }.filter { it.isNotEmpty() }

    val contentWidth = sideMargin * 2 + columns.size * seatWidth + (groups.size - 1).coerceAtLeast(0) * aisleWidth
    val contentHeight = labelHeight + rows.size * rowHeight
    val scale = maxOf(
        contentWidth / AircraftModel.CABIN_WIDTH,
        contentHeight / AircraftModel.CABIN_HEIGHT
    )
    val size = IntSize(ceil(AircraftModel.WIDTH * scale).toInt(), ceil(AircraftModel.HEIGHT * scale).toInt())
    val contentLeft = ((AircraftModel.WIDTH * scale - contentWidth) / 2f).roundToInt()
    val contentTop = (AircraftModel.CABIN_TOP * scale + (AircraftModel.CABIN_HEIGHT * scale - contentHeight) / 2f).roundToInt()
    val area = MapPosition(IntOffset(contentLeft, contentTop), IntSize(contentWidth, contentHeight))
    val rowsTop = contentTop + labelHeight
    val labels = mutableListOf<MapLabel>()
    val columnPositions = mutableMapOf<Char, Int>()
    val rowPositions = rows.withIndex().associate { it.value to rowsTop + it.index * rowHeight }
    var x = contentLeft + sideMargin

    groups.forEachIndexed { index, group ->
        group.forEach { letter ->
            columnPositions[letter] = x
            labels.add(MapLabel(letter.toString(), MapPosition(IntOffset(x, contentTop), IntSize(seatWidth, labelHeight))))
            x += seatWidth
        }

        if (index < groups.lastIndex) {
            rows.forEach { row ->
                labels.add(MapLabel(row.toString(), MapPosition(IntOffset(x, rowPositions.getValue(row)), IntSize(aisleWidth, rowHeight))))
            }
            x += aisleWidth
        }
    }

    val seats = seatMap.seats.map { seat ->
        MapSeat(
            seat,
            MapPosition(
                IntOffset(columnPositions.getValue(seat.letter), rowPositions.getValue(seat.number)),
                IntSize(seatWidth, rowHeight)
            )
        )
    }

    return CabinLayout(size, scale, area, rowHeight, seatHeight, labels, seats)
}

private object AircraftModel {
    const val WIDTH = 900f
    const val HEIGHT = 1040f
    const val FUSELAGE_LEFT = 385f
    const val FUSELAGE_RIGHT = 515f
    const val CABIN_WIDTH = 126f
    const val CABIN_TOP = 150f
    const val CABIN_BOTTOM = 820f
    const val CABIN_HEIGHT = CABIN_BOTTOM - CABIN_TOP

    val wings = Path().apply {
        moveTo(385f, 345f)
        lineTo(36f, 565f)
        quadraticTo(22f, 574f, 23f, 588f)
        lineTo(27f, 608f)
        quadraticTo(29f, 615f, 39f, 612f)
        lineTo(385f, 535f)
        lineTo(515f, 535f)
        lineTo(861f, 612f)
        quadraticTo(871f, 615f, 873f, 608f)
        lineTo(877f, 588f)
        quadraticTo(878f, 574f, 864f, 565f)
        lineTo(515f, 345f)
        close()
    }

    val stabilizers = Path().apply {
        moveTo(418f, 820f)
        lineTo(258f, 916f)
        quadraticTo(252f, 921f, 256f, 929f)
        lineTo(262f, 944f)
        lineTo(430f, 917f)
        lineTo(470f, 917f)
        lineTo(638f, 944f)
        lineTo(644f, 929f)
        quadraticTo(648f, 921f, 642f, 916f)
        lineTo(482f, 820f)
        close()
    }

    val fuselage = Path().apply {
        moveTo(450f, 16f)
        cubicTo(421f, 16f, 385f, 78f, 385f, 145f)
        lineTo(385f, 820f)
        cubicTo(385f, 895f, 414f, 968f, 443f, 1019f)
        quadraticTo(450f, 1028f, 457f, 1019f)
        cubicTo(486f, 968f, 515f, 895f, 515f, 820f)
        lineTo(515f, 145f)
        cubicTo(515f, 78f, 479f, 16f, 450f, 16f)
        close()
    }

    val fin = Path().apply {
        moveTo(450f, 865f)
        quadraticTo(455f, 865f, 457f, 886f)
        lineTo(458f, 1000f)
        quadraticTo(450f, 1010f, 442f, 1000f)
        lineTo(443f, 886f)
        quadraticTo(445f, 865f, 450f, 865f)
        close()
    }

    val cockpit = Path().apply {
        moveTo(421f, 83f)
        quadraticTo(450f, 54f, 479f, 83f)
        lineTo(474f, 101f)
        quadraticTo(450f, 80f, 426f, 101f)
        close()
    }
}

private fun DrawScope.drawAircraft(cabin: CabinLayout) {
    val model = AircraftModel
    val aircraftScale = cabin.aircraftScale

    withTransform({ scale(aircraftScale, aircraftScale, pivot = Offset.Zero) }) {
        val stroke = Stroke(1.25f)

        drawPath(model.wings, Palette.lightGray)
        drawPath(model.wings, Palette.silverGray, style = stroke)
        drawPath(model.stabilizers, Palette.lightGray)
        drawPath(model.stabilizers, Palette.silverGray, style = stroke)

        for (x in listOf(288f, 564f)) {
            val enginePosition = Offset(x, 410f)
            val engineSize = Size(48f, 120f)
            val radius = CornerRadius(18f)

            drawRoundRect(Palette.white, enginePosition, engineSize, radius)
            drawRoundRect(Palette.silverGray, enginePosition, engineSize, radius, style = stroke)
            drawRoundRect(Palette.darkGray, Offset(x + 5f, 418f), Size(38f, 16f), CornerRadius(7f))
        }

        drawPath(model.fuselage, Palette.white)
        drawPath(model.fuselage, Palette.gray, style = stroke)
        drawPath(model.fin, Palette.lightGray)
        drawPath(model.fin, Palette.silverGray, style = stroke)
        drawPath(model.cockpit, Palette.secondaryBlack)
        drawLine(Palette.white, Offset(450f, 65f), Offset(450f, 94f), 1.75f)
        drawLine(Palette.white, Offset(435f, 73f), Offset(438f, 95f), 1.5f)
        drawLine(Palette.white, Offset(465f, 73f), Offset(462f, 95f), 1.5f)
    }

    val windowHeight = cabin.seatHeight * 0.70f
    val windowWidth = windowHeight * 0.32f
    val windowInset = AppSpacing.p4.toPx()
    val left = model.FUSELAGE_LEFT * aircraftScale + windowInset
    val right = model.FUSELAGE_RIGHT * aircraftScale - windowInset - windowWidth
    val top = model.CABIN_TOP * aircraftScale
    val bottom = model.CABIN_BOTTOM * aircraftScale
    val pitch = maxOf(cabin.rowHeight.toFloat(), (bottom - top) / 64f)
    val windowSize = Size(windowWidth, windowHeight)
    val radius = CornerRadius(windowWidth / 2f)
    var y = top + (pitch - windowHeight) / 2f

    while (y + windowHeight <= bottom) {
        drawRoundRect(Palette.darkGray, Offset(left, y), windowSize, radius)
        drawRoundRect(Palette.darkGray, Offset(right, y), windowSize, radius)
        y += pitch
    }
}

@Composable
private fun AircraftSeat(
    visual: SeatVisual,
    modifier: Modifier = Modifier,
    label: String? = null
) {
    Box(
        modifier = modifier.drawBehind {
            val arm = size.width * 0.13f
            val radius = CornerRadius(size.width * 0.14f)
            val stroke = Stroke(AppDimensions.bw1.toPx())
            val cushionTop = size.height * 0.38f

            drawRoundRect(
                color = visual.color,
                topLeft = Offset(arm, 0f),
                size = Size(size.width - arm * 2, size.height * 0.66f),
                cornerRadius = radius
            )
            drawRoundRect(
                color = visual.outline,
                topLeft = Offset(arm, 0f),
                size = Size(size.width - arm * 2, size.height * 0.66f),
                cornerRadius = radius,
                style = stroke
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
                style = stroke
            )
            listOf(0f, size.width - arm).forEach { x ->
                drawRoundRect(
                    color = visual.outline,
                    topLeft = Offset(x, cushionTop),
                    size = Size(arm, size.height - cushionTop),
                    cornerRadius = CornerRadius(arm / 2f)
                )
            }
        },
        contentAlignment = Alignment.Center
    ) {
        when {
            visual == SeatVisual.SELECTED -> Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = Palette.white,
                modifier = Modifier.size(AppDimensions.ic18)
            )
            label != null -> Text(
                text = label,
                fontSize = AppTextSizes.t12,
                color = if (visual == SeatVisual.GROUP) Palette.white else Palette.secondaryBlack,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
