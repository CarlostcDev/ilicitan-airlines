package com.carlostcdev.ilicitanairlines.ui.components.layouts

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
        stringResource(R.string.booking_step_flights) to (currentKey is Flights),
        stringResource(R.string.baggage_title) to (currentKey is Baggages),
        stringResource(R.string.seats) to (currentKey is Seats || currentKey is SeatMap),
        stringResource(R.string.passengers) to (currentKey is Passengers),
        stringResource(R.string.booking_step_payment) to (currentKey is Payment)
    )

    TopAppBar(
        modifier = modifier
            .fillMaxWidth()
            .shadow(AppDimensions.shadow),
        title = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = AppSpacing.p12),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p16),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p2)
                ) {
                    Text(
                        text = title,
                        fontSize = AppTextSizes.t24,
                        fontWeight = FontWeight.Bold,
                        color = Palette.lightBlack
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                    ) {
                        steps.forEach { [label, selected] ->
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .drawBehind {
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
                                    maxLines = 1,
                                    modifier = Modifier.padding(bottom = AppSpacing.p8)
                                )
                            }
                        }
                    }
                }
                if (icon != null) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        modifier = Modifier.size(AppDimensions.ic24)
                    )
                } else {
                    Box(
                        modifier = Modifier.size(AppDimensions.ic24)
                    ) {}
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back),
                    modifier = Modifier.size(AppDimensions.ic24),
                    tint = Palette.lightBlack
                )
            }
        }
    )
}