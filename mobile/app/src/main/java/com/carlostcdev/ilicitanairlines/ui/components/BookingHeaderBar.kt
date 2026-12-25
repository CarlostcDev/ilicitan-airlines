package com.carlostcdev.ilicitanairlines.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.navigation.Baggages
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.navigation.Passengers
import com.carlostcdev.ilicitanairlines.ui.navigation.Payment
import com.carlostcdev.ilicitanairlines.ui.navigation.SeatMap
import com.carlostcdev.ilicitanairlines.ui.navigation.Seats
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun BookingHeaderBar(
    onBack: () -> Unit,
    title: String,
    currentKey: NavKey?,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
) {
    val steps = listOf(
        "Vuelos" to (currentKey is Flights),
        "Equipaje" to (currentKey is Baggages),
        "Asientos" to (currentKey is Seats || currentKey is SeatMap),
        "Pasajeros" to (currentKey is Passengers),
        "Pago" to (currentKey is Payment)
    )

    TopAppBar(
        modifier = modifier
            .fillMaxWidth()
            .shadow(AppDimensions.shadow),
        title = {
            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
            ) {
                Text(
                    text = title,
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.Bold,
                    color = Palette.lightBlack
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    steps.forEach { [label, selected] ->
                        Row(
                            modifier = modifier.drawBehind {
                                val strokeWidth = 3.dp.toPx()
                                drawLine(
                                    color = if(selected) Palette.primary else Palette.lightGray,
                                    start = Offset(0f, size.height - strokeWidth / 2),
                                    end = Offset(size.width, size.height - strokeWidth / 2),
                                    strokeWidth = strokeWidth
                                )
                            },
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = AppTextSizes.t12,
                                color = Palette.lightBlack,
                                modifier = Modifier.padding(bottom = AppSpacing.p4)
                            )
                        }
                    }
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(icon ?: R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back),
                    modifier = Modifier.size(AppDimensions.ic24),
                    tint = Palette.lightBlack
                )
            }
        }
    )
}