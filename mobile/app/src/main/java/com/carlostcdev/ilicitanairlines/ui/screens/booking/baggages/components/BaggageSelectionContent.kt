package com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.model.enums.BaggageType
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.containers.weightDescription
import com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages.BaggageSelection
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
internal fun BaggageSelectionContent(
    selection: BaggageSelection,
    totalPassengers: Int,
    isRoundTrip: Boolean,
    onToggle: (FlightType, Set<Int>) -> Unit,
    onClose: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baggage = selection.baggage
    val passengers = remember(totalPassengers) { (1..totalPassengers).toSet() }
    val flights = if (isRoundTrip) FlightType.entries else listOf(FlightType.OUTBOUND)
    val columnWidth = AppDimensions.s80
    val outbound = stringResource(R.string.outbound)
    val inbound = stringResource(R.string.inbound)
    val colors = CheckboxDefaults.colors(
        checkedColor = Palette.primary,
        uncheckedColor = Palette.gray,
        checkmarkColor = Palette.white
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.p12)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.p12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Image(
                    painter = painterResource(baggage.type.icon),
                    contentDescription = null,
                    modifier = Modifier.size(AppDimensions.ic48)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    Text(
                        text = stringResource(baggage.type.title),
                        fontSize = AppTextSizes.t18,
                        fontWeight = FontWeight.Bold,
                        color = Palette.black
                    )
                    Text(
                        text = baggage.weightDescription(
                            stringResource(R.string.baggage_sheet_price, stringResource(R.string.baggage_price, baggage.price))
                        ),
                        fontSize = AppTextSizes.t14,
                        color = Palette.lightBlack
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.close),
                        tint = Palette.black,
                        modifier = Modifier.size(AppSpacing.p32).background(Palette.lightGray, CircleShape)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.p8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.passengers),
                    modifier = Modifier.weight(1f).padding(start = AppSpacing.p8),
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.lightBlack
                )
                flights.forEach { flight ->
                    Text(
                        text = if (flight == FlightType.OUTBOUND) outbound else inbound,
                        modifier = Modifier.width(columnWidth),
                        textAlign = TextAlign.Center,
                        fontSize = AppTextSizes.t14,
                        fontWeight = FontWeight.SemiBold,
                        color = Palette.lightBlack
                    )
                }
            }

            for (number in 0..totalPassengers) {
                val all = number == 0
                val label = if (all) stringResource(R.string.baggage_all) else stringResource(R.string.passenger_number, number)
                val targets = if (all) passengers else setOf(number)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (all) Palette.secondaryBlack.copy(alpha = 0.065f).compositeOver(Palette.white) else Palette.white,
                            AppShapes.b10
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f).padding(start = AppSpacing.p12),
                        fontSize = AppTextSizes.t16,
                        fontWeight = if (all) FontWeight.SemiBold else FontWeight.Normal,
                        color = Palette.black
                    )
                    flights.forEach { flight ->
                        val selected = selection[flight]
                        val description = stringResource(
                            R.string.baggage_checkbox, label, if (flight == FlightType.OUTBOUND) outbound else inbound
                        )
                        TriStateCheckbox(
                            state = when {
                                selected.containsAll(targets) -> ToggleableState.On
                                all && selected.isNotEmpty() -> ToggleableState.Indeterminate
                                else -> ToggleableState.Off
                            },
                            onClick = { onToggle(flight, targets) },
                            colors = colors,
                            modifier = Modifier
                                .width(columnWidth)
                                .wrapContentWidth()
                                .semantics { contentDescription = description }
                        )
                    }
                }
                if (!all && number < totalPassengers) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = AppSpacing.p8),
                        color = Palette.silverGray
                    )
                }
            }
        }
        HorizontalDivider(color = Palette.silverGray)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Palette.white)
                .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isRoundTrip) {
                        stringResource(R.string.baggage_summary_round_trip, selection.outbound.size, selection.inbound.size)
                    } else stringResource(R.string.baggage_summary_outbound, selection.outbound.size),
                    modifier = Modifier.weight(1f),
                    fontSize = AppTextSizes.t14,
                    fontWeight = FontWeight.Medium,
                    color = Palette.lightBlack
                )
                Text(
                    text = stringResource(R.string.baggage_price, selection.subtotal),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.Bold,
                    color = Palette.secondaryBlack
                )
            }
            AppButton(
                label = stringResource(R.string.baggage_save),
                onClick = onSave
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 660, locale = "es")
@Composable
private fun BaggageSelectionContentPreview() {
    IlicitanAirlinesTheme {
        BaggageSelectionContent(
            selection = BaggageSelection(
                baggage = Baggage(3L, "", BaggageType.CHECKED, 23.0, 30, 50, 75, 34.99),
                outbound = setOf(1, 2),
                inbound = setOf(1, 3)
            ),
            totalPassengers = 8,
            isRoundTrip = true,
            onToggle = { _, _ -> },
            onClose = {},
            onSave = {}
        )
    }
}