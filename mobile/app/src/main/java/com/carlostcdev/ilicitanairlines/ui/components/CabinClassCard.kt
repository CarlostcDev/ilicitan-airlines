package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.CabinClassResponse
import com.carlostcdev.ilicitanairlines.ui.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.util.Locale

@Composable
fun CabinClassCard(
    classes: List<CabinClassResponse>,
    colorMapper: (CabinClassType) -> Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.b15,
        colors = CardDefaults.cardColors(containerColor = Palette.white),
        elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .padding(AppSpacing.p12)
                .fillMaxWidth()
        ) {
            classes.forEach { cabinClass ->
                CabinClassItem(
                    cabinClass = cabinClass,
                    color = colorMapper(cabinClass.type)
                )
            }
        }
    }
}

@Composable
private fun CabinClassItem(
    cabinClass: CabinClassResponse,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
    ) {
        Surface(
            shape = AppShapes.b5,
            color = color,
            modifier = Modifier.size(AppDimensions.ic28)
        ) {}
        Column {
            Text(
                text = cabinClass.name.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) },
                fontWeight = FontWeight.Medium
            )
            Text(
                text = stringResource(R.string.price, cabinClass.price),
                fontSize = AppTextSizes.t12
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CabinClassCardPreview() {
    IlicitanAirlinesTheme {
        CabinClassCard(
            classes = listOf(
                CabinClassResponse("Economy", CabinClassType.ECONOMY, 24.99),
                CabinClassResponse("Premium", CabinClassType.PREMIUM, 99.99),
                CabinClassResponse("Business", CabinClassType.BUSINESS, 499.99)
            ),
            colorMapper = { classType ->
                when (classType) {
                    CabinClassType.ECONOMY -> Palette.primary
                    CabinClassType.PREMIUM -> Palette.yellow
                    CabinClassType.BUSINESS -> Palette.orange
                    else -> Palette.darkGray
                }
            },
            modifier = Modifier.padding(AppSpacing.p12)
        )
    }
}