package com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.model.enums.BaggageType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun BaggageListCard(
    @DrawableRes icon: Int,
    originCity: String,
    destinationCity: String,
    description: String,
    baggages: List<Baggage>,
    selectedBaggageIds: Set<Long>,
    onBaggageToggle: (Baggage, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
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
                text = stringResource(R.string.section_title, originCity, destinationCity),
                fontSize = AppTextSizes.t20,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = description,
            fontSize = AppTextSizes.t18
        )

        baggages.forEach { baggage ->
            val isIncluded = baggage.included || baggage.price == 0.0
            val isChecked = isIncluded || baggage.id in selectedBaggageIds
            val isEnabled = !isIncluded

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(AppDimensions.shadow, AppShapes.b10)
                    .clip(AppShapes.b10)
                    .background(Palette.white)
                    .toggleable(
                        value = isChecked,
                        enabled = isEnabled,
                        role = Role.Checkbox,
                        onValueChange = { checked -> onBaggageToggle(baggage, checked) }
                    )
                    .border(
                        width = AppDimensions.bw2,
                        color = if (isIncluded) Palette.blackGray
                        else if (isChecked) Palette.primary
                        else Palette.white,
                        shape = AppShapes.b10
                    )
                    .padding(AppSpacing.p8)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(end = AppSpacing.p28),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    Image(
                        painter = painterResource(when(baggage.type) {
                            BaggageType.PERSONAL_ITEM -> R.drawable.ic_baggage_personal_item
                            BaggageType.CABIN -> R.drawable.ic_baggage_cabin
                            BaggageType.CHECKED -> R.drawable.ic_baggage_checked
                        }),
                        contentDescription = null,
                        modifier = Modifier.size(AppDimensions.ic100)
                    )
                    Column(
                        modifier = Modifier.fillMaxHeight().padding(vertical = AppSpacing.p8),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = baggage.name,
                                fontSize = AppTextSizes.t20
                            )
                            Text(
                                text = stringResource(R.string.baggage_dimensions_weight, baggage.length, baggage.width, baggage.height, baggage.weight),
                                fontSize = AppTextSizes.t14
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = if (isIncluded) stringResource(R.string.free) else stringResource(R.string.price_added, baggage.price),
                                fontSize = AppTextSizes.t18,
                                fontWeight = FontWeight.Medium,
                                color = Palette.dark
                            )
                            if (isIncluded) {
                                Text(
                                    text = stringResource(R.string.included),
                                    fontSize = AppTextSizes.t16
                                )
                            }
                        }
                    }
                }
                if (isChecked) {
                    Checkbox(
                        modifier = Modifier.align(Alignment.TopEnd),
                        checked = true,
                        onCheckedChange = null,
                        enabled = isEnabled,
                        colors = CheckboxDefaults.colors(
                            checkedColor = Palette.primary,
                            uncheckedColor = Palette.blackGray,
                            checkmarkColor = Palette.white,
                            disabledCheckedColor = Palette.blackGray,
                            disabledUncheckedColor = Palette.silverGray
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, device = Devices.PIXEL_9_PRO_XL)
@Composable
private fun BaggageListCardPreview() {
    IlicitanAirlinesTheme {
        val baggages = listOf(
            Baggage(
                id = 1L, name = "Maleta de mano", type = BaggageType.PERSONAL_ITEM, weight = 7.0,
                height = 40, width = 30, length = 15, price = 0.0, included = true
            ),
            Baggage(
                id = 2L, name = "Maleta de cabina", type = BaggageType.CABIN, weight = 14.0,
                height = 56, width = 25, length = 20, price = 24.99
            ),
            Baggage(
                id = 3L, name = "Maleta facturada", type = BaggageType.CHECKED, weight = 23.0,
                height = 70, width = 40, length = 30, price = 34.99
            )
        )

        BaggageListCard(
            icon = R.drawable.ic_flight_takeoff,
            originCity = "Madrid",
            destinationCity = "Tokio",
            description = stringResource(R.string.baggage_description),
            baggages = baggages,
            selectedBaggageIds = emptySet(),
            onBaggageToggle = { _, _ -> },
            modifier = Modifier.padding(AppSpacing.p16)
        )
    }
}