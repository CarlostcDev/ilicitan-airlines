package com.carlostcdev.ilicitanairlines.ui.screens.booking.flights.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.CommercialFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightOptionResponse
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.CommercialFareType
import com.carlostcdev.ilicitanairlines.model.enums.FlightStatus
import com.carlostcdev.ilicitanairlines.ui.components.containers.FlightRouteTimeline
import com.carlostcdev.ilicitanairlines.ui.components.containers.IataFlight
import com.carlostcdev.ilicitanairlines.ui.components.containers.StatusText
import com.carlostcdev.ilicitanairlines.ui.enums.StatusTextType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.time.LocalDateTime

@Composable
fun FlightCard(
    flight: Flight,
    passengers: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
    ) {
        Row(
            modifier = Modifier
                .background(Palette.white)
                .height(IntrinsicSize.Min)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                modifier = Modifier
                    .padding(AppSpacing.p12)
                    .weight(3f)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatusText(
                        text = stringResource(FlightStatus.entries.firstOrNull { it.name == flight.status }?.title ?: R.string.flight_status_unknown),
                        status = StatusTextType.fromStatus(flight.status)
                    )
                    IataFlight(
                        iataCode = flight.iataCode
                    )
                }
                FlightRouteTimeline(
                    originCode = flight.originCode,
                    originCity = flight.originCity,
                    destinationCode = flight.destinationCode,
                    destinationCity = flight.destinationCity,
                    duration = stringResource(R.string.flight_time, flight.timeHour, flight.timeMinuts),
                    modifier = Modifier.padding(bottom = AppSpacing.p4)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = flight.departureDate,
                            fontSize = AppTextSizes.t12
                        )
                        Text(
                            text = flight.departureTime,
                            fontSize = AppTextSizes.t12
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = flight.arrivalDate,
                            fontSize = AppTextSizes.t12
                        )
                        Text(
                            text = flight.arrivalTime,
                            fontSize = AppTextSizes.t12
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Palette.primary)
                    .drawBehind {
                        drawLine(
                            color = Palette.black,
                            start = Offset(2.dp.toPx(), 0f),
                            end = Offset(2.dp.toPx(), size.height),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Butt,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))
                        )
                    }
                    .padding(vertical = AppSpacing.p8),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceAround
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_flight_ticket),
                    contentDescription = null,
                    tint = Palette.white
                )
                Text(
                    text = (CabinClassType.fromCode(flight.fare.cabinClassCode)?.let { stringResource(it.title) } ?: flight.cabinClass).trim().replace(" ", "\n").uppercase(LocalConfiguration.current.locales[0]),                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.Bold,
                    color = Palette.white,
                    textAlign = TextAlign.Center,
                    softWrap = false
                )
                if (passengers > 1) {
                    Text(
                        text = "${stringResource(R.string.quantity, passengers)}${stringResource(R.string.price, flight.price)}",
                        fontSize = AppTextSizes.t14,
                        fontWeight = FontWeight.Medium,
                        color = Palette.white,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = stringResource(R.string.price, flight.totalPrice),
                    fontSize = AppTextSizes.t18,
                    fontWeight = FontWeight.Bold,
                    color = Palette.white,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Preview(showBackground = true, device = Devices.PIXEL_9_PRO_XL)
@Composable
private fun FlightCardPreview() {
    val fare = FlightFareOptionResponse(
        id = 1,
        cabinClassCode = "ECONOMY",
        cabinClassName = "Economy",
        availableSeats = 8,
        basePrice = 649.99,
        totalBasePrice = 1949.97,
        baggageAllowance = 7.0,
        commercialFares = listOf(CommercialFareOptionResponse(1L, CommercialFareType.BASIC, 0.0, 649.99, 1949.97, false, false, false, false, false))
    )

    val sampleFlight = Flight(
        option = FlightOptionResponse(
            id = 1,
            flightNumber = "IL954",
            originIata = "ALC",
            destinationIata = "HND",
            departureTime = LocalDateTime.of(2026, 12, 9, 10, 30),
            arrivalTime = LocalDateTime.of(2026, 12, 10, 8, 15),
            durationMinutes = 825,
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
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16),
            modifier = Modifier.padding(AppSpacing.p16)
        ) {
            FlightCard(flight = sampleFlight, onClick = {}, passengers = 3)
            FlightCard(flight = sampleFlight, onClick = {}, passengers = 3)
            FlightCard(flight = sampleFlight, onClick = {}, passengers = 3)
        }
    }
}