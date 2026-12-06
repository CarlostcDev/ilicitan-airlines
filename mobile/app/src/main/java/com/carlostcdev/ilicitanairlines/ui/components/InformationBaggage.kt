package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.ui.enums.BaggageType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme

@Composable
fun InformationBaggage(
    baggage: Baggage,
    modifier: Modifier = Modifier
) {
    val icon = when(baggage.type) {
        BaggageType.PERSONAL_ITEM -> R.drawable.ic_baggage_personal_item
        BaggageType.CABIN -> R.drawable.ic_baggage_cabin
        BaggageType.CHECKED -> R.drawable.ic_baggage_checked
    }

    Row(
        modifier = modifier.height(IntrinsicSize.Min).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            contentScale = ContentScale.FillHeight,
            modifier = Modifier.fillMaxHeight().size(AppDimensions.ic28)
        )
        Column {
            Text(
                text = baggage.name,
                fontSize = AppTextSizes.t20,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.baggage_dimensions_weight, baggage.height, baggage.width, baggage.length, baggage.weight),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InformationBaggagePreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            InformationBaggage(
                baggage = Baggage(
                    id = 1L,
                    name = "Artículo personal",
                    type = BaggageType.PERSONAL_ITEM,
                    weight = 5.0,
                    height = 15,
                    width = 30,
                    length = 40,
                    price = 0.0,
                    included = true
                )
            )
            InformationBaggage(
                baggage = Baggage(
                    id = 2L,
                    name = "Equipaje de cabina",
                    type = BaggageType.CABIN,
                    weight = 10.0,
                    height = 23,
                    width = 40,
                    length = 55,
                    price = 45.0
                )
            )
            InformationBaggage(
                baggage = Baggage(
                    id = 3L,
                    name = "Equipaje facturado",
                    type = BaggageType.CHECKED,
                    weight = 23.0,
                    height = 30,
                    width = 50,
                    length = 75,
                    price = 64.99
                )
            )
        }
    }
}