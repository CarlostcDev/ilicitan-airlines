package com.carlostcdev.ilicitanairlines.ui.sections

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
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
import com.carlostcdev.ilicitanairlines.ui.components.ActionButton
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.enums.ActionButtonType
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.util.Locale

@Composable
fun SelectSeatCard(
    @DrawableRes icon: Int,
    originIataCode: String,
    destinationIataCode: String,
    description: String,
    onSelectSeat: () -> Unit,
    onSelectRandomSeat: () -> Unit,
    onDeleteSeat: () -> Unit,
    seatSelected: String?,
    classSelected: String?,
    modifier: Modifier = Modifier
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
                        originIataCode.uppercase(Locale.ROOT),
                        destinationIataCode.uppercase(Locale.ROOT)
                    ),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.Bold
                )
            }
            if (seatSelected == null || classSelected == null) {
                Text(
                    text = description,
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.Medium
                )
                AppButton(
                    "Seleccionar asiento",
                    onClick = onSelectSeat
                )
                AppButton(
                    "Asiento aleatorio",
                    onClick = onSelectRandomSeat,
                    buttonType = AppButtonType.SECONDARY
                )
            } else {
                Text(
                    text = stringResource(R.string.seat_selected_description, seatSelected),
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = stringResource(R.string.class_selected_description, classSelected),
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.Medium
                )
                ActionButton(
                    text = "Eliminar asiento seleccionado",
                    icon = R.drawable.ic_delete,
                    onClick = onDeleteSeat,
                    actionButtonType = ActionButtonType.SECONDARY,
                    enabled = seatSelected.isNotEmpty() && classSelected.isNotEmpty()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectSeatCardPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            SelectSeatCard(
                icon = R.drawable.ic_flight_takeoff,
                originIataCode = "MAD",
                destinationIataCode = "HND",
                description = "Selecciona un asiento preferente o elige asiento aleatorio para asignar un asiento al azar al realizar el check-in.",
                onSelectSeat = {},
                onSelectRandomSeat = {},
                seatSelected = "47A",
                classSelected = "Economy",
                onDeleteSeat = {}
            )
            SelectSeatCard(
                icon = R.drawable.ic_flight_land,
                originIataCode = "HND",
                destinationIataCode = "MAD",
                description = "Selecciona un asiento preferente o elige asiento aleatorio para asignar un asiento al azar al realizar el check-in.",
                onSelectSeat = {},
                onSelectRandomSeat = {},
                seatSelected = null,
                classSelected = null,
                onDeleteSeat = {}
            )
        }
    }
}