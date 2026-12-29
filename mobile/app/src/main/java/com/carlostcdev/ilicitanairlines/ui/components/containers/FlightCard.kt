package com.carlostcdev.ilicitanairlines.ui.components.containers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.CommercialFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightOptionResponse
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.CommercialFareType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.text.NumberFormat
import java.time.LocalDateTime

private const val TICKET_SPLIT = 0.70f

private enum class TicketShape(
    val roundedTop: Boolean,
    val roundedBottom: Boolean
) : Shape {
    COLLAPSED(true, true),
    EXPANDED(true, false),
    FARES(false, true);

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val corner = CornerRadius(AppShapes.b15.topStart.toPx(size, density))
        val notch = with(density) { AppSpacing.p8.toPx() }
        val top = if (roundedTop) corner else CornerRadius.Zero
        val bottom = if (roundedBottom) corner else CornerRadius.Zero
        val split = size.width * TICKET_SPLIT

        val outline = Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    topLeftCornerRadius = top,
                    topRightCornerRadius = top,
                    bottomLeftCornerRadius = bottom,
                    bottomRightCornerRadius = bottom
                )
            )
        }

        val cutouts = Path().apply {
            fun notchAt(x: Float, y: Float) {
                addOval(Rect(x - notch, y - notch, x + notch, y + notch))
            }

            when (this@TicketShape) {
                COLLAPSED -> {
                    notchAt(split, 0f)
                    notchAt(split, size.height)
                }
                EXPANDED -> {
                    notchAt(split, 0f)
                    notchAt(0f, size.height)
                    notchAt(size.width, size.height)
                }
                FARES -> {
                    notchAt(0f, 0f)
                    notchAt(size.width, 0f)
                }
            }
        }

        return Outline.Generic(
            Path.combine(PathOperation.Difference, outline, cutouts)
        )
    }
}

private fun Modifier.ticketSurface(shape: TicketShape): Modifier =
    this
        .shadow(AppDimensions.shadow, shape)
        .clip(shape)
        .background(Palette.white)
        .drawWithCache {
            val path = (shape.createOutline(size, layoutDirection, this) as Outline.Generic).path
            val border = AppDimensions.bw2.toPx()
            val notch = AppSpacing.p8.toPx()
            val stroke = Stroke(width = border * 2f, join = StrokeJoin.Round)
            val dash = PathEffect.dashPathEffect(
                floatArrayOf(AppSpacing.p8.toPx(), AppSpacing.p4.toPx())
            )

            onDrawWithContent {
                drawContent()

                clipRect(
                    top = if (shape == TicketShape.FARES) border else 0f,
                    bottom = if (shape == TicketShape.EXPANDED) size.height - border else size.height
                ) {
                    drawPath(path, Palette.secondaryBlack, style = stroke)
                }

                if (shape == TicketShape.FARES) {
                    drawLine(
                        color = Palette.secondaryBlack,
                        start = Offset(notch, border / 2f),
                        end = Offset(size.width - notch, border / 2f),
                        strokeWidth = border,
                        pathEffect = dash
                    )
                }
            }
        }

@Composable
fun FlightCard(
    flight: Flight,
    passengers: Int,
    onSelectFlight: (Flight) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false
) {
    var expanded by rememberSaveable(flight.id, flight.fareId) {
        mutableStateOf(initiallyExpanded)
    }
    var selectedFareId by rememberSaveable(flight.id, flight.fareId, flight.commercialFareId) {
        mutableLongStateOf(flight.commercialFareId)
    }

    val fares = remember(flight.commercialFares) {
        flight.commercialFares.sortedBy { it.price }
    }

    val selectedFare = fares.firstOrNull { it.id == selectedFareId }
        ?: fares.firstOrNull { it.id == flight.commercialFareId }
        ?: fares.firstOrNull()
        ?: return

    Column(modifier = modifier.fillMaxWidth()) {
        TicketSummary(
            flight = flight,
            fare = selectedFare,
            passengers = passengers,
            expanded = expanded,
            onClick = { expanded = !expanded }
        )
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(expandFrom = Alignment.Top),
            exit = shrinkVertically(shrinkTowards = Alignment.Top)
        ) {
            FareSelectionContent(
                flight = flight,
                fares = fares,
                selectedFare = selectedFare,
                passengers = passengers,
                onFareSelected = { selectedFareId = it },
                onConfirm = {
                    onSelectFlight(flight.withCommercialFare(selectedFare.id))
                }
            )
        }
    }
}

@Composable
private fun TicketSummary(
    flight: Flight,
    fare: CommercialFareOptionResponse,
    passengers: Int,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    val cabinName = CabinClassType.fromCode(flight.fare.cabinClassCode)
        ?.let { stringResource(it.title) }
        ?: flight.cabinClass
    val shape = if (expanded) TicketShape.EXPANDED else TicketShape.COLLAPSED

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .ticketSurface(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .height(IntrinsicSize.Min)
    ) {
        Column(
            modifier = Modifier
                .weight(TICKET_SPLIT)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppSpacing.p28)
                    .background(Palette.secondaryBlack)
                    .padding(horizontal = AppSpacing.p12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Text(
                    text = flight.aircraftModel,
                    fontSize = AppTextSizes.t12,
                    fontWeight = FontWeight.Bold,
                    color = Palette.white,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                CompositionLocalProvider(LocalContentColor provides Palette.white) {
                    IataFlight(iataCode = flight.iataCode)
                }
            }
            Column(
                modifier = Modifier.padding(AppSpacing.p12),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                TicketRoute(flight)

                HorizontalDivider(
                    thickness = AppDimensions.bw1,
                    color = Palette.lightBlack
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.flight_available_seats,
                            flight.fare.availableSeats,
                            flight.fare.availableSeats
                        ),
                        fontSize = AppTextSizes.t12,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (expanded) {
                            stringResource(R.string.flight_hide_fares)
                        } else {
                            stringResource(R.string.flight_show_fares, flight.commercialFares.size)
                        },
                        fontSize = AppTextSizes.t12,
                        fontWeight = FontWeight.Bold,
                        color = Palette.primary,
                        maxLines = 1
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_down),
                        contentDescription = null,
                        tint = Palette.primary,
                        modifier = Modifier
                            .size(AppDimensions.ic14)
                            .rotate(if (expanded) 180f else 0f)
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .weight(1f - TICKET_SPLIT)
                .fillMaxHeight()
                .background(Palette.primary)
                .drawWithCache {
                    val header = AppSpacing.p28.toPx()
                    val notch = AppSpacing.p8.toPx()
                    val stroke = AppDimensions.bw2.toPx()
                    val dash = PathEffect.dashPathEffect(
                        floatArrayOf(AppSpacing.p4.toPx(), AppSpacing.p4.toPx())
                    )

                    onDrawWithContent {
                        drawContent()
                        drawLine(
                            color = Palette.white,
                            start = Offset(0f, notch),
                            end = Offset(0f, header),
                            strokeWidth = stroke,
                            pathEffect = dash
                        )
                        drawLine(
                            color = Palette.lightBlack,
                            start = Offset(0f, header),
                            end = Offset(0f, size.height - if (expanded) 0f else notch),
                            strokeWidth = stroke,
                            pathEffect = dash
                        )
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppSpacing.p28)
                    .background(Palette.secondaryBlack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_flight_ticket),
                    contentDescription = null,
                    tint = Palette.white,
                    modifier = Modifier.size(AppDimensions.ic18)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.p8, vertical = AppSpacing.p12),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    Text(
                        text = flight.fare.cabinClassName.uppercase(locale),
                        fontSize = AppTextSizes.t12,
                        fontWeight = FontWeight.Bold,
                        color = Palette.white,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(fare.code.title).uppercase(locale),
                        fontSize = AppTextSizes.t12,
                        fontWeight = FontWeight.Bold,
                        color = Palette.primary,
                        modifier = Modifier
                            .background(Palette.white, AppShapes.b5)
                            .padding(
                                horizontal = AppSpacing.p8,
                                vertical = AppSpacing.p2
                            )
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (passengers > 1) {
                        Text(
                            text = stringResource(
                                R.string.flight_passenger_price,
                                passengers,
                                stringResource(R.string.price, fare.price)
                            ),
                            fontSize = AppTextSizes.t12,
                            color = Palette.white,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = stringResource(R.string.price, fare.totalPrice),
                        fontSize = AppTextSizes.t16,
                        fontWeight = FontWeight.Bold,
                        color = Palette.white,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun TicketRoute(flight: Flight) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = flight.departureTime,
                fontSize = AppTextSizes.t22,
                fontWeight = FontWeight.Bold
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = AppSpacing.p8),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FlightArc()
                Text(
                    text = stringResource(
                        R.string.flight_time,
                        flight.timeHour,
                        flight.timeMinuts
                    ),
                    fontSize = AppTextSizes.t10,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
            Text(
                text = flight.arrivalTime,
                fontSize = AppTextSizes.t22,
                fontWeight = FontWeight.Bold
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            TicketAirport(
                code = flight.originCode,
                city = flight.originCity,
                date = flight.departureDate,
                modifier = Modifier.weight(1f)
            )
            TicketAirport(
                code = flight.destinationCode,
                city = flight.destinationCity,
                date = flight.arrivalDate,
                alignment = Alignment.End,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TicketAirport(
    code: String,
    city: String,
    date: String,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        Text(
            text = stringResource(R.string.flight_airport_label, code, city),
            fontSize = AppTextSizes.t14,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = date,
            fontSize = AppTextSizes.t10,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FlightArc() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(AppSpacing.p24)
            .drawWithCache {
                val radius = AppSpacing.p4.toPx()
                val stroke = AppDimensions.bw1.toPx()
                val start = Offset(radius + stroke, size.height - radius)
                val end = Offset(size.width - radius - stroke, start.y)
                val path = Path().apply {
                    moveTo(start.x, start.y)
                    quadraticTo(size.width / 2f, 0f, end.x, end.y)
                }
                val dash = PathEffect.dashPathEffect(
                    floatArrayOf(AppSpacing.p4.toPx(), AppSpacing.p4.toPx())
                )

                onDrawBehind {
                    drawPath(
                        path = path,
                        color = Palette.black,
                        style = Stroke(
                            width = stroke,
                            cap = StrokeCap.Round,
                            pathEffect = dash
                        )
                    )
                    drawCircle(Palette.white, radius, start)
                    drawCircle(Palette.black, radius, start, style = Stroke(stroke))
                    drawCircle(Palette.primary, radius, end)
                }
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_aircraft),
            contentDescription = null,
            tint = Palette.primary,
            modifier = Modifier
                .background(Palette.white, CircleShape)
                .size(AppDimensions.ic18)
                .rotate(90f)
        )
    }
}

@Composable
private fun FareSelectionContent(
    flight: Flight,
    fares: List<CommercialFareOptionResponse>,
    selectedFare: CommercialFareOptionResponse,
    passengers: Int,
    onFareSelected: (Long) -> Unit,
    onConfirm: () -> Unit
) {
    val cabinClassCode = flight.fare.cabinClassCode
    val fareName = stringResource(R.string.flight_fare_name, cabinClassCode, selectedFare.code.name)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .ticketSurface(TicketShape.FARES)
            .padding(AppSpacing.p12),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        Text(
            text = stringResource(R.string.flight_choose_fare),
            fontSize = AppTextSizes.t14,
            fontWeight = FontWeight.Bold
        )
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            fares.forEach { fare ->
                FareOption(
                    fare = fare,
                    fareName = stringResource(R.string.flight_fare_name, cabinClassCode, fare.code.name),
                    baggageAllowance = flight.fare.baggageAllowance,
                    passengers = passengers,
                    selected = fare.id == selectedFare.id,
                    onClick = { onFareSelected(fare.id) }
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            Separator(color = Palette.black)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.total),
                    fontSize = AppTextSizes.t18,
                    color = Palette.dark
                )
                Text(
                    text = stringResource(R.string.price, selectedFare.totalPrice),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.Bold,
                    color = Palette.dark
                )
            }
            AppButton(
                label = stringResource(R.string.select),
                onClick = onConfirm
            )
        }
    }
}

@Composable
private fun FareOption(
    fare: CommercialFareOptionResponse,
    fareName: String,
    baggageAllowance: Double,
    passengers: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    val baggageWeight = remember(baggageAllowance, locale) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 1
        }.format(baggageAllowance)
    }

    val perks = listOf(
        stringResource(R.string.flight_fare_baggage, baggageWeight) to true,
        stringResource(R.string.flight_fare_refundable) to fare.refundable,
        stringResource(R.string.flight_fare_changeable) to fare.changeable,
        stringResource(R.string.flight_fare_free_seat) to fare.freeSeatSelection,
        stringResource(R.string.flight_fare_free_meal) to fare.freeMeal,
        stringResource(R.string.flight_fare_starlink) to fare.starlink
    ).sortedByDescending { it.second }

    val accent = if (selected) Palette.primary else Palette.black

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(AppDimensions.shadow, AppShapes.b10)
            .clip(AppShapes.b10)
            .border(AppDimensions.bw2, if (selected) Palette.primary else Palette.transparent, AppShapes.b10)
            .background(
                if (selected) Palette.transparentSecondary.compositeOver(Palette.white)
                else Palette.white
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(AppSpacing.p12),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            Box(
                modifier = Modifier
                    .size(AppDimensions.ic18)
                    .border(AppDimensions.bw1, accent, CircleShape)
                    .background(
                        if (selected) Palette.primary else Palette.white,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = Palette.white,
                        modifier = Modifier.size(AppDimensions.ic14)
                    )
                }
            }
            Text(
                text = fareName,
                fontSize = AppTextSizes.t14,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = stringResource(R.string.price_added, fare.surcharge) +
                            if (passengers > 1 && fare.surcharge > 0.0) {
                                stringResource(R.string.flight_fare_per_passenger)
                            } else "",
                    fontSize = AppTextSizes.t16,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }

        perks.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                pair.forEach { [label, included] ->
                    FarePerk(
                        label = label,
                        included = included,
                        selected = selected,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FarePerk(
    label: String,
    included: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when {
        included -> Palette.primary
        selected -> Palette.secondaryBlack
        else -> Palette.lightGray
    }
    val contentColor = if (included || selected) Palette.white else Palette.blackGray

    Row(
        modifier = modifier
            .then(
                if (included) Modifier.dropShadow(
                    shape = AppShapes.b5,
                    shadow = Shadow(radius = AppSpacing.p8, color = Palette.black.copy(alpha = 0.10f), offset = DpOffset.Zero)
                ) else Modifier
            )
            .background(backgroundColor, AppShapes.b5)
            .padding(horizontal = AppSpacing.p8, vertical = AppSpacing.p4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Icon(
            painter = painterResource(if (included) R.drawable.ic_check else R.drawable.ic_close),
            contentDescription = stringResource(if (included) R.string.flight_fare_perk_included else R.string.flight_fare_perk_excluded),
            tint = contentColor,
            modifier = Modifier.size(AppDimensions.ic18)
        )
        Text(
            text = label,
            fontSize = AppTextSizes.t12,
            fontWeight = if (included) FontWeight.Bold else FontWeight.Normal,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1000)
@Composable
private fun FlightCardPreview() {
    val commercialFares = listOf(
        CommercialFareOptionResponse(
            id = 1L,
            code = CommercialFareType.BASIC,
            surcharge = 0.0,
            price = 649.99,
            totalPrice = 1949.97,
            refundable = false,
            changeable = false,
            starlink = false,
            freeSeatSelection = false,
            freeMeal = false
        ),
        CommercialFareOptionResponse(
            id = 2L,
            code = CommercialFareType.FLEX,
            surcharge = 100.0,
            price = 749.99,
            totalPrice = 2249.97,
            refundable = true,
            changeable = true,
            starlink = true,
            freeSeatSelection = false,
            freeMeal = false
        ),
        CommercialFareOptionResponse(
            id = 3L,
            code = CommercialFareType.PLUS,
            surcharge = 210.0,
            price = 859.99,
            totalPrice = 2579.97,
            refundable = true,
            changeable = true,
            starlink = true,
            freeSeatSelection = true,
            freeMeal = true
        )
    )

    val fare = FlightFareOptionResponse(
        id = 1L,
        cabinClassCode = "ECONOMY",
        cabinClassName = "Economy",
        availableSeats = 8,
        basePrice = 649.99,
        totalBasePrice = 1949.97,
        baggageAllowance = 7.0,
        commercialFares = commercialFares
    )

    val flight = Flight(
        option = FlightOptionResponse(
            id = 1L,
            flightNumber = "IL954",
            originIata = "ALC",
            destinationIata = "HND",
            departureTime = LocalDateTime.of(2027, 6, 9, 10, 30),
            arrivalTime = LocalDateTime.of(2027, 6, 10, 8, 15),
            durationMinutes = 825L,
            status = "SCHEDULED",
            aircraftModel = "Airbus A350-1000",
            fares = listOf(fare)
        ),
        fare = fare,
        originCity = "Alicante",
        destinationCity = "Tokio"
    )

    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            FlightCard(
                flight = flight,
                passengers = 3,
                onSelectFlight = {}
            )
            FlightCard(
                flight = flight,
                passengers = 3,
                initiallyExpanded = true,
                onSelectFlight = {}
            )
        }
    }
}