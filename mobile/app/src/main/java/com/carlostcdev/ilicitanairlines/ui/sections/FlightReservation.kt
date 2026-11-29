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
import com.carlostcdev.ilicitanairlines.model.Passenger
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.ui.components.ActionButton
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.enums.ActionButtonType
import com.carlostcdev.ilicitanairlines.ui.enums.BaggageType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun FlightReservation(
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
    seat: Seat?,
    passenger: Passenger,
    onClick: () -> Unit,
    enabled: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = AppShapes.b20,
        colors = CardDefaults.cardColors(containerColor = Palette.white),
        elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.p12)
        ) {
            InformationCard(
                aircraftModel = aircraftModel,
                iataCode = iataCode,
                originCode = originCode,
                originCity = originCity,
                destinationCode = destinationCode,
                destinationCity = destinationCity,
                duration = duration,
                departureDate = departureDate,
                departureTime = departureTime,
                arrivalDate = arrivalDate,
                arrivalTime = arrivalTime,
                baggages = baggages,
                seat = seat
            )
            Separator()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_user),
                    contentDescription = null,
                    modifier = Modifier.size(AppDimensions.ic40)
                )
                Column {
                    Text(
                        text = passenger.fullName,
                        fontSize = AppTextSizes.t18,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = passenger.fullDocument,
                        fontSize = AppTextSizes.t14
                    )
                }
            }
            Separator()
            ActionButton(
                text = stringResource(R.string.checkin),
                icon = R.drawable.ic_flight_ticket,
                onClick = onClick,
                actionButtonType = ActionButtonType.SECONDARY,
                enabled = enabled
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FlightReservationPreview() {
    IlicitanAirlinesTheme {
        FlightReservation(
            aircraftModel = "Airbus A380-800",
            iataCode = "IL894",
            originCode = "MAD",
            originCity = "Madrid",
            destinationCode = "HND",
            destinationCity = "Tokyo",
            duration = stringResource(R.string.flight_time, 11, 15),
            departureDate = "Oct 10, 2027",
            departureTime = "13:30",
            arrivalDate = "Oct 11, 2027",
            arrivalTime = "09:45",
            baggages = listOf(
                Baggage(1L, "Maleta de mano", BaggageType.PERSONAL_ITEM, 7.0, 40, 30, 15, 0.0, true),
                Baggage(2L, "Maleta de cabina", BaggageType.CABIN, 14.0, 56, 25, 20, 24.99, false)
            ),
            seat = Seat(1L, 38, 'A', "ECONOMY"),
            passenger = Passenger(
                id = 1L,
                firstName = "Paco",
                lastName = "García Sánchez",
                documentNumber = "PAA482731",
                documentExpiration = "12/06/2028"
            ),
            onClick = {},
            enabled = true,
            modifier = Modifier.padding(AppSpacing.p12)
        )
    }
}