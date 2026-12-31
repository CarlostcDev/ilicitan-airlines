package com.carlostcdev.ilicitanairlines.ui.components.containers

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.carlostcdev.ilicitanairlines.util.extensions.formatDimensions

@Composable
fun BaggageCard(
    baggage: Baggage,
    outboundCount: Int,
    inboundCount: Int?,
    directSelection: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSelected = !baggage.isIncluded && (outboundCount > 0 || (inboundCount ?: 0) > 0)
    val action = stringResource(
        when {
            !isSelected -> R.string.baggage_add
            directSelection -> R.string.baggage_remove
            else -> R.string.baggage_edit
        }
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = AppDimensions.shadow, shape = AppShapes.b15)
            .clip(AppShapes.b15)
            .background(if (isSelected) Palette.transparentSecondary.compositeOver(Palette.white) else Palette.white)
            .border(
                width = if (isSelected) AppDimensions.bw2 else AppDimensions.bw1,
                color = if (isSelected) Palette.primary else Palette.white,
                shape = AppShapes.b15
            )
            .then(
                if (baggage.isIncluded) Modifier
                else Modifier
                    .semantics { selected = isSelected }
                    .clickable(role = Role.Button, onClickLabel = action, onClick = onClick)
            )
            .padding(start = AppSpacing.p8, end = AppSpacing.p12, top = AppSpacing.p12, bottom = AppSpacing.p12),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(baggage.type.icon),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth(0.28f).height(AppSpacing.p96)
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
                text = baggage.formatDimensions(),
                fontSize = AppTextSizes.t14,
                color = Palette.lightBlack
            )
            if (baggage.isIncluded) {
                Row(
                    modifier = Modifier.padding(top = AppSpacing.p12),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = Palette.primary,
                        modifier = Modifier.size(AppDimensions.ic18)
                    )
                    Text(
                        text = stringResource(if (directSelection) R.string.baggage_included_single else R.string.baggage_included),
                        color = Palette.primary,
                        fontSize = AppTextSizes.t14,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.p4),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.padding(end = AppSpacing.p8)) {
                        Text(
                            text = stringResource(R.string.baggage_price, baggage.price),
                            fontSize = AppTextSizes.t18,
                            fontWeight = FontWeight.Bold,
                            color = Palette.black
                        )
                        Text(
                            text = when {
                                !isSelected || directSelection -> stringResource(R.string.baggage_unit_price)
                                inboundCount == null -> stringResource(R.string.baggage_count_outbound, outboundCount)
                                else -> stringResource(R.string.baggage_count_round_trip, outboundCount, inboundCount)
                            },
                            fontSize = AppTextSizes.t12,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) Palette.primary else Palette.lightBlack
                        )
                    }
                    Text(
                        text = action,
                        modifier = Modifier
                            .widthIn(min = AppDimensions.s80)
                            .background(if (isSelected) Palette.primary else Palette.white, AppShapes.b10)
                            .border(AppDimensions.bw1, Palette.primary, AppShapes.b10)
                            .padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p10),
                        textAlign = TextAlign.Center,
                        fontSize = AppTextSizes.t14,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Palette.white else Palette.primary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400)
@Composable
private fun BaggageCardPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p16),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
        ) {
            BaggageCard(
                baggage = Baggage(1L, "Artículo personal", BaggageType.PERSONAL_ITEM, 7.0, 40, 30, 15, 0.0, true),
                outboundCount = 0,
                inboundCount = null,
                directSelection = true,
                onClick = {}
            )
            BaggageCard(
                baggage = Baggage(2L, "Maleta de cabina", BaggageType.CABIN, 10.0, 55, 40, 20, 24.99),
                outboundCount = 0,
                inboundCount = 0,
                directSelection = false,
                onClick = {}
            )
            BaggageCard(
                baggage = Baggage(3L, "Maleta facturada", BaggageType.CHECKED, 23.0, 75, 50, 30, 39.99),
                outboundCount = 2,
                inboundCount = 1,
                directSelection = false,
                onClick = {}
            )
            BaggageCard(
                baggage = Baggage(4L, "Maleta de cabina", BaggageType.CABIN, 10.0, 55, 40, 20, 24.99),
                outboundCount = 1,
                inboundCount = null,
                directSelection = true,
                onClick = {}
            )
        }
    }
}