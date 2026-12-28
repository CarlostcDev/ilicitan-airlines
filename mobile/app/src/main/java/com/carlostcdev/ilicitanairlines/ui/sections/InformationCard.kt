package com.carlostcdev.ilicitanairlines.ui.sections

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.enums.BaggageType
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.ui.components.containers.FlightRouteTimeline
import com.carlostcdev.ilicitanairlines.ui.components.containers.IataFlight
import com.carlostcdev.ilicitanairlines.ui.components.containers.InformationBaggage
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.util.Locale

@Composable
fun InformationCard(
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
    baggages: Map<Int, Set<Baggage>>,
    seats: List<Seat?>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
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
                    fontSize = AppTextSizes.t12,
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
        Separator()
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            baggages.toSortedMap().forEach { [passengerNumber, selectedBaggages] ->
                if (baggages.size > 1) {
                    Text(stringResource(R.string.passenger_number, passengerNumber))
                }
                selectedBaggages.forEach { baggage ->
                    InformationBaggage(
                        baggage = baggage
                    )
                }
            }
        }
        Separator()
        seats.forEachIndexed { index, seat ->
            if (seats.size > 1) {
                Text(stringResource(R.string.passenger_number, index + 1))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_seat),
                    contentDescription = null,
                    tint = if (seat != null) Palette.primary else Palette.darkGray,
                    modifier = Modifier.size(AppDimensions.ic40)
                )
                Column {
                    Text(
                        text = if (seat != null) stringResource(R.string.seat) else stringResource(R.string.select_random_seat),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = AppTextSizes.t18
                    )
                    seat?.cabinClass?.let {
                        Text(text = CabinClassType.fromCode(it)?.let { cabinClass -> stringResource(cabinClass.title) } ?: it)
                    }
                }
                if (seat != null) {
                    Text(
                        text = seat.value,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = AppTextSizes.t20
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InformationCardPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.b20,
                colors = CardDefaults.cardColors(containerColor = Palette.white),
                elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
            ) {
                InformationCard(
                    aircraftModel = "Airbus A320neo",
                    iataCode = "IL1001",
                    originCode = "ALC",
                    originCity = "Alicante",
                    destinationCode = "MAD",
                    destinationCity = "Madrid",
                    duration = stringResource(R.string.flight_time, 1, 10),
                    departureDate = "Oct 10, 2027",
                    departureTime = "08:30",
                    arrivalDate = "Oct 10, 2027",
                    arrivalTime = "09:40",
                    baggages = mapOf(
                        1 to setOf(
                            Baggage(
                                id = 1L, name = "Maleta de mano", type = BaggageType.PERSONAL_ITEM, weight = 7.0,
                                height = 40, width = 30, length = 15, price = 0.0, included = true
                            )
                        )
                    ),
                    seats = emptyList(),
                    modifier = Modifier.padding(AppSpacing.p16)
                )
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.b20,
                colors = CardDefaults.cardColors(containerColor = Palette.white),
                elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
            ) {
                InformationCard(
                    aircraftModel = "Airbus A320neo",
                    iataCode = "IL1002",
                    originCode = "MAD",
                    originCity = "Madrid",
                    destinationCode = "ALC",
                    destinationCity = "Alicante",
                    duration = stringResource(R.string.flight_time, 1, 10),
                    departureDate = "Oct 15, 2027",
                    departureTime = "19:15",
                    arrivalDate = "Oct 15, 2027",
                    arrivalTime = "20:25",
                    baggages = mapOf(
                        1 to setOf(
                            Baggage(
                                id = 1L, name = "Maleta de mano", type = BaggageType.PERSONAL_ITEM, weight = 7.0,
                                height = 40, width = 30, length = 15, price = 0.0, included = true
                            )
                        )
                    ),
                    seats = emptyList(),
                    modifier = Modifier.padding(AppSpacing.p16)
                )
            }
        }
    }
}