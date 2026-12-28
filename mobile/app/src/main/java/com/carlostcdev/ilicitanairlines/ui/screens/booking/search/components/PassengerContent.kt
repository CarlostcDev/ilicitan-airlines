package com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.PassengerType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.fields.NumberField
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.rules.BookingRules

@Composable
fun PassengerContent(
    passengers: Int,
    minorPassengers: Int,
    selectedCabinClass: CabinClassType,
    onAddPassenger: (PassengerType) -> Unit,
    onRemovePassenger: (PassengerType) -> Unit,
    onChangeCabinClass: (CabinClassType) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPassengers = passengers + minorPassengers

    Column(
        modifier = modifier.padding(AppSpacing.p12),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Palette.lightGray, AppShapes.b15)
                    .padding(
                        horizontal = AppSpacing.p12,
                        vertical = AppSpacing.p8
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.passengers),
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.dark
                )
                Icon(
                    painter = painterResource(R.drawable.ic_user),
                    contentDescription = null
                )
            }
            NumberField(
                label = stringResource(R.string.adult),
                value = passengers,
                minValue = BookingRules.MIN_ADULT_PASSENGERS,
                maxValue = passengers + (BookingRules.MAX_PASSENGERS - totalPassengers),
                onIncrement = { onAddPassenger(PassengerType.ADULT) },
                onDecrement = { onRemovePassenger(PassengerType.ADULT) }
            )
            NumberField(
                label = stringResource(R.string.minor, PassengerType.MIN_ADULT_AGE),
                value = minorPassengers,
                minValue = BookingRules.MIN_MINOR_PASSENGERS,
                maxValue = minorPassengers + (BookingRules.MAX_PASSENGERS - totalPassengers),
                onIncrement = { onAddPassenger(PassengerType.MINOR) },
                onDecrement = { onRemovePassenger(PassengerType.MINOR) }
            )
        }
        Separator()
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Palette.lightGray, AppShapes.b15)
                    .padding(
                        horizontal = AppSpacing.p12,
                        vertical = AppSpacing.p8
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.cabin_class),
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.dark
                )
                Icon(
                    painter = painterResource(R.drawable.ic_cabin_class),
                    contentDescription = null
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                CabinClassType.entries.forEach { cabinClass ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(AppShapes.b5)
                            .clickable { onChangeCabinClass(cabinClass) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(cabinClass.title),
                            fontSize = AppTextSizes.t20,
                            color = if (cabinClass == selectedCabinClass) Palette.primary else Palette.black,
                            modifier = Modifier.weight(1f)
                        )
                        RadioButton(
                            selected = cabinClass == selectedCabinClass,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Palette.primary,
                                unselectedColor = Palette.gray
                            )
                        )
                    }
                }
            }
        }
        Separator()
        AppButton(
            label = stringResource(R.string.confirm),
            onClick = onConfirm
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PassengerContentPreview() {
    IlicitanAirlinesTheme {
        PassengerContent(
            passengers = 2,
            minorPassengers = 1,
            selectedCabinClass = CabinClassType.ECONOMY,
            onAddPassenger = {},
            onRemovePassenger = {},
            onChangeCabinClass = {},
            onConfirm = {}
        )
    }
}