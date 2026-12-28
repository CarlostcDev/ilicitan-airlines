package com.carlostcdev.ilicitanairlines.ui.components.containers

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.enums.BaggageType
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.util.Locale

@Composable
fun FareSummaryCard(
    @DrawableRes icon: Int,
    title: String,
    originIataCode: String,
    originCity: String,
    destinationIataCode: String,
    destinationCity: String,
    duration: String,
    departureDate: String,
    arrivalTimeOrigin: String,
    arrivalTimeDestination: String,
    baseFare: Double,
    baggagesSelected: List<Baggage>,
    seatSelected: Seat?,
    seatPrice: Double,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = true
) {
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    val rotation by animateFloatAsState(targetValue = if (expanded) 90f else -90f, label = "fare_arrow_rotation")
    val totalLegPrice = remember(baseFare, baggagesSelected, seatSelected, seatPrice) {
        baseFare + baggagesSelected.sumOf { if (it.included) 0.0 else it.price } + if (seatSelected != null) seatPrice else 0.0
    }
    val originCodeUpper = remember(originIataCode) { originIataCode.uppercase(Locale.ROOT) }
    val destinationCodeUpper = remember(destinationIataCode) { destinationIataCode.uppercase(Locale.ROOT) }

    Card(
        onClick = { expanded = !expanded },
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.b20,
        colors = CardDefaults.cardColors(containerColor = Palette.white),
        elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.p16),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Palette.lightGray, AppShapes.b15)
                    .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p10),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p10)
                ) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = Palette.black,
                        modifier = Modifier.size(AppDimensions.ic24)
                    )
                    Text(
                        text = title,
                        fontSize = AppTextSizes.t18,
                        fontWeight = FontWeight.Bold,
                        color = Palette.black
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Palette.primary, AppShapes.b5)
                            .padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p4)
                    ) {
                        Text(
                            text = stringResource(R.string.price, totalLegPrice),
                            fontSize = AppTextSizes.t18,
                            fontWeight = FontWeight.Bold,
                            color = Palette.white
                        )
                    }
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = null,
                        tint = Palette.black,
                        modifier = Modifier
                            .size(AppDimensions.ic24)
                            .rotate(rotation)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = departureDate,
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.Medium,
                    color = Palette.blackGray
                )
                Text(
                    text = stringResource(R.string.comparation, arrivalTimeOrigin, arrivalTimeDestination),
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.Bold,
                    color = Palette.black
                )
            }

            FlightRouteTimeline(
                originCode = originCodeUpper,
                originCity = originCity,
                destinationCode = destinationCodeUpper,
                destinationCity = destinationCity,
                duration = duration
            )

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)) {
                    Separator()
                    FareConceptRow(label = stringResource(R.string.flight_fare, originIataCode, destinationIataCode), price = baseFare)
                    Separator()
                    baggagesSelected.forEach { baggage ->
                        FareConceptRow(label = baggage.name, price = if (baggage.included) 0.0 else baggage.price)
                    }
                    Separator()
                    FareConceptRow(
                        label = if (seatSelected != null) stringResource(R.string.seat_selected, seatSelected.value) else stringResource(R.string.select_random_seat),
                        price = if (seatSelected != null) seatPrice else 0.0
                    )
                }
            }
        }
    }
}

@Composable
private fun FareConceptRow(
    label: String,
    price: Double,
    quantity: Int = 1
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            Box(
                modifier = Modifier
                    .background(Palette.lightGray, AppShapes.b5)
                    .padding(horizontal = AppSpacing.p8, vertical = AppSpacing.p4)
            ) {
                Text(
                    text = stringResource(R.string.quantity, quantity),
                    fontSize = AppTextSizes.t12,
                    fontWeight = FontWeight.Bold,
                    color = Palette.black
                )
            }
            Text(
                text = label,
                fontSize = AppTextSizes.t14,
                fontWeight = FontWeight.Medium,
                color = Palette.dark
            )
        }
        if (price == 0.0) {
            Box(
                modifier = Modifier
                    .background(Palette.white, AppShapes.b5)
                    .border(AppDimensions.bw1, Palette.primary, AppShapes.b5)
                    .padding(horizontal = AppSpacing.p8, vertical = AppSpacing.p4)
            ) {
                Text(
                    text = stringResource(R.string.free),
                    fontSize = AppTextSizes.t12,
                    fontWeight = FontWeight.Bold,
                    color = Palette.primary
                )
            }
        } else {
            Text(
                text = stringResource(R.string.price, price),
                fontSize = AppTextSizes.t14,
                fontWeight = FontWeight.Bold,
                color = Palette.black
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FareSummaryCardPreview() {
    val baseBaggages = listOf(
        Baggage(1L, "Maleta de mano", BaggageType.PERSONAL_ITEM, 7.0, 40, 30, 15, 0.0, true),
        Baggage(2L, "Maleta de cabina", BaggageType.CABIN, 14.0, 56, 25, 20, 24.99, false)
    )
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            FareSummaryCard(
                icon = R.drawable.ic_flight_takeoff,
                title = "Ida",
                originIataCode = "MAD",
                originCity = "Madrid",
                destinationIataCode = "HND",
                destinationCity = "Tokyo",
                duration = stringResource(R.string.flight_time, 13, 15),
                departureDate = "Oct 10, 2027",
                arrivalTimeOrigin = "13:30",
                arrivalTimeDestination = "09:45",
                baseFare = 935.99,
                baggagesSelected = baseBaggages,
                seatSelected = Seat(1L, 38, 'A', "ECONOMY"),
                seatPrice = 24.99
            )
            FareSummaryCard(
                icon = R.drawable.ic_flight_land,
                title = "Vuelta",
                originIataCode = "HND",
                originCity = "Tokyo",
                destinationIataCode = "MAD",
                destinationCity = "Madrid",
                duration = stringResource(R.string.flight_time, 15, 30),
                departureDate = "Oct 24, 2027",
                arrivalTimeOrigin = "12:45",
                arrivalTimeDestination = "22:15",
                baseFare = 790.95,
                baggagesSelected = baseBaggages + Baggage(3L, "Maleta facturada", BaggageType.CHECKED, 23.0, 70, 40, 30, 34.99, false),
                seatSelected = null,
                seatPrice = 0.0
            )
        }
    }
}