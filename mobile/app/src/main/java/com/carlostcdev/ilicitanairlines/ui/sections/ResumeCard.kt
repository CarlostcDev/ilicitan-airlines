package com.carlostcdev.ilicitanairlines.ui.sections

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.ui.components.FlightRouteTimeline
import com.carlostcdev.ilicitanairlines.ui.components.IataFlight
import com.carlostcdev.ilicitanairlines.ui.components.InformationBaggage
import com.carlostcdev.ilicitanairlines.ui.enums.BaggageType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.util.Locale

@Composable
fun ResumeCard(
    @DrawableRes icon: Int,
    aircraftModel: String,
    iataCode: String,
    originCode: String,
    originCity: String,
    destinationCode: String,
    destinationCity: String,
    duration: String,
    departureDate: String,
    departureTime: String,
    arrivalDate: String,
    arrivalTime: String,
    baggages: List<Baggage>,
    seat: Seat,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.b20,
        colors = CardDefaults.cardColors(containerColor = Palette.white),
        elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.p16)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Palette.lightGray, AppShapes.b15)
                    .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(AppDimensions.ic24)
                )
                Text(
                    text = stringResource(
                        R.string.section_title,
                        originCode.uppercase(Locale.ROOT),
                        destinationCode.uppercase(Locale.ROOT)
                    ),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.padding(vertical = AppSpacing.p4))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = aircraftModel
                )
                IataFlight(
                    iataCode = iataCode.uppercase(Locale.ROOT)
                )
            }
            FlightRouteTimeline(
                originCode = originCode,
                originCity = originCity,
                destinationCode = destinationCode,
                destinationCity = destinationCity,
                duration = duration
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = departureDate,
                        fontSize = AppTextSizes.t12
                    )
                    Text(
                        text = departureTime,
                        fontSize = AppTextSizes.t12
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = arrivalDate,
                        fontSize = AppTextSizes.t12
                    )
                    Text(
                        text = arrivalTime,
                        fontSize = AppTextSizes.t12
                    )
                }
            }
            HorizontalDivider(
                thickness = AppDimensions.secondaryBorderWidth,
                color = Palette.lightGray,
                modifier = Modifier.padding(vertical = AppSpacing.p8)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                baggages.forEach { baggage ->
                    InformationBaggage(
                        name = baggage.name,
                        type = baggage.type,
                        weight = baggage.weight,
                        height = baggage.height,
                        width = baggage.width,
                        length = baggage.length
                    )
                }
            }
            HorizontalDivider(
                thickness = AppDimensions.secondaryBorderWidth,
                color = Palette.lightGray,
                modifier = Modifier.padding(vertical = AppSpacing.p8)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_seat),
                    contentDescription = null,
                    tint = Palette.primary
                )
                Column {
                    Text(
                        text = stringResource(R.string.seat),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = AppTextSizes.t18
                    )
                    Text(
                        text = seat.cabinClass.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
                    )
                }
                Text(
                    text = seat.value,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = AppTextSizes.t20
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResumeCardPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            ResumeCard(
                icon = R.drawable.ic_flight_takeoff,
                aircraftModel = "Airbus A320neo",
                iataCode = "IL1001",
                originCode = "ALC",
                originCity = "Alicante",
                destinationCode = "MAD",
                destinationCity = "Madrid",
                duration = "1h 10m",
                departureDate = "Oct 10, 2027",
                departureTime = "08:30",
                arrivalDate = "Oct 10, 2027",
                arrivalTime = "09:40",
                baggages = listOf(
                    Baggage(
                        id = 1L,
                        name = "Maleta de mano",
                        type = BaggageType.PERSONAL_ITEM,
                        weight = 7.0,
                        height = 40,
                        width = 30,
                        length = 15,
                        price = 0.0,
                        included = true
                    ),
                    Baggage(
                        id = 2L,
                        name = "Maleta de cabina",
                        type = BaggageType.CABIN,
                        weight = 14.0,
                        height = 56,
                        width = 25,
                        length = 20,
                        price = 24.99,
                        included = false
                    )
                ),
                seat = Seat(
                    flightSeatId = 1L,
                    number = 12,
                    letter = 'A',
                    cabinClass = "ECONOMY"
                )
            )
            ResumeCard(
                icon = R.drawable.ic_flight_land,
                aircraftModel = "Airbus A380-800",
                iataCode = "IL894",
                originCode = "MAD",
                originCity = "Madrid",
                destinationCode = "HND",
                destinationCity = "Tokyo",
                duration = "11h 15m",
                departureDate = "Oct 10, 2027",
                departureTime = "13:30",
                arrivalDate = "Oct 11, 2027",
                arrivalTime = "09:45",
                baggages = listOf(
                    Baggage(
                        id = 1L,
                        name = "Maleta de mano",
                        type = BaggageType.PERSONAL_ITEM,
                        weight = 7.0,
                        height = 40,
                        width = 30,
                        length = 15,
                        price = 0.0,
                        included = true
                    ),
                    Baggage(
                        id = 3L,
                        name = "Maleta facturada",
                        type = BaggageType.CHECKED,
                        weight = 23.0,
                        height = 70,
                        width = 40,
                        length = 30,
                        price = 34.99,
                        included = false
                    )
                ),
                seat = Seat(
                    flightSeatId = 2L,
                    number = 38,
                    letter = 'A',
                    cabinClass = "ECONOMY"
                )
            )
        }
    }
}