package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import coil3.compose.AsyncImage
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.HeaderBar
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun ScreenHeaderBar(currentKey: NavKey?, onBack: () -> Unit) = when (currentKey) {
    is Reservations -> HeaderBar(onBack = onBack, title = stringResource(R.string.reservations), icon = R.drawable.ic_aircraft)
    is Search -> HeaderBar(onBack = onBack, title = stringResource(R.string.search), icon = R.drawable.ic_search)
    is Profile -> HeaderBar(onBack = onBack, title = stringResource(R.string.profile), icon = R.drawable.ic_user)
    is Flights -> {
        val origin = if (currentKey.isReturn) currentKey.destinationAirport else currentKey.originAirport
        val destination = if (currentKey.isReturn) currentKey.originAirport else currentKey.destinationAirport
        var hasImageError by remember(destination.cityBannerUrl) { mutableStateOf(false) }

        if (!hasImageError) {
            Box {
                AsyncImage(
                    model = destination.cityBannerUrl,
                    contentDescription = destination.cityName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp),
                    onError = { hasImageError = true }
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Palette.transparentGreen,
                                0.3f to Palette.transparent,
                                0.7f to Palette.transparent,
                                1.0f to Palette.white
                            )
                        )
                )
                Column(
                    modifier = Modifier.height(230.dp),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p4),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HeaderBar(
                        onBack = onBack,
                        title = stringResource(R.string.section_title, origin.iataCode, destination.iataCode),
                        icon = if (currentKey.isReturn) R.drawable.ic_flight_land else R.drawable.ic_flight_takeoff
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = destination.locationInformation,
                            fontWeight = FontWeight.SemiBold,
                            color = Palette.white,
                            fontSize = AppTextSizes.t24,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Palette.black,
                                    offset = Offset(2f, 2f),
                                    blurRadius = 8f
                                )
                            )
                        )
                        Text(
                            text = destination.airportName,
                            fontWeight = FontWeight.Medium,
                            color = Palette.white,
                            fontSize = AppTextSizes.t12,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Palette.black,
                                    offset = Offset(2f, 2f),
                                    blurRadius = 8f
                                )
                            )
                        )
                    }
                }
            }
        } else {
            HeaderBar(
                onBack = onBack,
                title = stringResource(R.string.section_title, origin.iataCode, destination.iataCode),
                icon = if (currentKey.isReturn) R.drawable.ic_flight_land else R.drawable.ic_flight_takeoff
            )
        }
    }
    is Baggages -> HeaderBar(onBack = onBack, title = stringResource(R.string.baggage_title), icon = R.drawable.ic_baggage)
    else -> {}
}