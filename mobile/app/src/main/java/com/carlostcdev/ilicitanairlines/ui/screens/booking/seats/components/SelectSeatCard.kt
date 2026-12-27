package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.components

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.buttons.ActionButton
import com.carlostcdev.ilicitanairlines.ui.components.buttons.ActionButtonType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun SelectSeatCard(
    @DrawableRes icon: Int,
    originCity: String,
    destinationCity: String,
    onSelectSeat: () -> Unit,
    onSelectRandomSeat: (FlightType) -> Unit,
    onDeleteSeat: (FlightType) -> Unit,
    seatSelected: Seat?,
    flightType: FlightType,
    modifier: Modifier = Modifier,
    description: String = stringResource(R.string.seat_description),
    isRandomSeat: Boolean = false
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.b20,
        colors = CardDefaults.cardColors(containerColor = Palette.white),
        elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.p16),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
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
                        originCity,
                        destinationCity
                    ),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.Bold
                )
            }
            if (seatSelected == null && !isRandomSeat) {
                Text(
                    text = description,
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.Medium
                )
                AppButton(
                    stringResource(R.string.seat_select),
                    onClick = onSelectSeat
                )
                AppButton(
                    stringResource(R.string.select_random_seat),
                    onClick = { onSelectRandomSeat(flightType) },
                    buttonType = AppButtonType.SECONDARY
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppShapes.b10)
                        .background(Palette.primary)
                        .border(AppDimensions.bw2, Palette.primary, AppShapes.b10),
                    verticalArrangement = Arrangement.spacedBy(AppDimensions.bw2)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                    ) {
                        Text(
                            text = stringResource(R.string.seat_selected_description),
                            color = Palette.white,
                            fontSize = AppTextSizes.t18,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .weight(1.4f)
                                .padding(start = AppSpacing.p8)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Palette.white)
                                .padding(vertical = AppSpacing.p12, horizontal = AppSpacing.p16),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = seatSelected?.value ?: stringResource(R.string.random),
                                color = Palette.black,
                                fontSize = AppTextSizes.t18,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                    ) {
                        Text(
                            text = stringResource(R.string.class_selected_description),
                            color = Palette.white,
                            fontSize = AppTextSizes.t18,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .weight(1.4f)
                                .padding(start = AppSpacing.p8)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Palette.white)
                                .padding(vertical = AppSpacing.p12, horizontal = AppSpacing.p16),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(CabinClassType.fromCode(seatSelected?.cabinClass ?: "ECONOMY")?.title ?: R.string.cabin_economy).uppercase(LocalConfiguration.current.locales[0]),                                color = Palette.black,
                                fontSize = AppTextSizes.t18,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                ActionButton(
                    text = stringResource(R.string.delete_selected_seat),
                    icon = R.drawable.ic_delete,
                    onClick = { onDeleteSeat(flightType) },
                    actionButtonType = ActionButtonType.WARNING
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectSeatCardPreview() {
    val description = "Selecciona un asiento preferente o elige asiento aleatorio para asignar un asiento al azar al realizar el check-in."

    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            SelectSeatCard(
                icon = R.drawable.ic_flight_takeoff,
                originCity = "MAD",
                destinationCity = "HND",
                description = description,
                onSelectSeat = {},
                onSelectRandomSeat = {},
                seatSelected = Seat(flightSeatId = 1L, number = 47, letter = 'A', cabinClass = "ECONOMY"),
                onDeleteSeat = {},
                flightType = FlightType.OUTBOUND
            )
            SelectSeatCard(
                icon = R.drawable.ic_flight_land,
                originCity = "HND",
                destinationCity = "MAD",
                description = description,
                onSelectSeat = {},
                onSelectRandomSeat = {},
                seatSelected = null,
                onDeleteSeat = {},
                flightType = FlightType.OUTBOUND
            )
            SelectSeatCard(
                icon = R.drawable.ic_flight_land,
                originCity = "HND",
                destinationCity = "MAD",
                description = description,
                onSelectSeat = {},
                onSelectRandomSeat = {},
                seatSelected = null,
                onDeleteSeat = {},
                isRandomSeat = true,
                flightType = FlightType.INBOUND
            )
        }
    }
}