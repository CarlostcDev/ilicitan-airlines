package com.carlostcdev.ilicitanairlines.ui.screens.booking.flights.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightOptionResponse
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.components.ShimmerPlaceholder
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.ui.screens.booking.flights.FlightSearchResult
import com.carlostcdev.ilicitanairlines.ui.screens.booking.flights.FlightsUiState
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.state.RequestErrorType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import java.time.LocalDateTime

@Composable
fun FlightsContent(
    state: FlightsUiState,
    booking: BookingUiState,
    isReturn: Boolean,
    headerHeight: Dp,
    onRetry: () -> Unit,
    onFlightSelected: (Flight) -> Unit,
    modifier: Modifier = Modifier
) {
    val destination = if (isReturn) booking.originAirport else booking.destinationAirport
    val flights = if (isReturn) state.returnFlights else state.outboundFlights
    val noFlightsAvailable = state.outboundFlights.isEmpty() || (booking.isRoundTrip && state.returnFlights.isEmpty())
    var hasImageError by remember(destination?.cityBannerUrl) { mutableStateOf(false) }
    val flightsStatus = state.flightsStatus

    when {
        state.flightsStatus == RequestStatus.Idle || state.flightsStatus == RequestStatus.Loading -> {
            Box(
                modifier = modifier.padding(top = headerHeight).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    CircularProgressIndicator(
                        color = Palette.primary,
                        modifier = Modifier.size(64.dp),
                        strokeWidth = AppDimensions.bw5
                    )
                    Text(
                        text = stringResource(R.string.list_loading, stringResource(R.string.flights)),
                        color = Palette.black,
                        fontWeight = FontWeight.Medium,
                        fontSize = AppTextSizes.t14
                    )
                }
            }
        }

        flightsStatus is RequestStatus.Error -> {
            Box(
                modifier = modifier.padding(top = headerHeight).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_error_found),
                            contentDescription = null,
                            modifier = Modifier.size(160.dp)
                        )
                        Text(
                            text = stringResource(flightsStatus.messageRes),
                            color = Palette.error,
                            fontWeight = FontWeight.Medium,
                            fontSize = AppTextSizes.t14
                        )
                    }
                    if (flightsStatus.isRetryable) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                        ) {
                            Text(
                                text = stringResource(R.string.retry_again),
                                color = Palette.warn,
                                fontWeight = FontWeight.Medium,
                                fontSize = AppTextSizes.t14
                            )
                            Text(
                                text = stringResource(R.string.retry),
                                color = Palette.warn,
                                fontWeight = FontWeight.Medium,
                                fontSize = AppTextSizes.t14,
                                modifier = Modifier.clickable(onClick = onRetry),
                                textDecoration = TextDecoration.Underline
                            )
                        }
                    }
                }
            }
        }

        noFlightsAvailable -> {
            Box(
                modifier = modifier.padding(top = headerHeight).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_not_found),
                        contentDescription = null,
                        modifier = Modifier.size(160.dp)
                    )
                    Text(
                        text = stringResource(R.string.not_found),
                        color = Palette.black,
                        fontWeight = FontWeight.Medium,
                        fontSize = AppTextSizes.t14
                    )
                }
            }
        }

        else -> {
            LazyColumn(
                modifier = modifier
                    .padding(top = if (destination != null && !hasImageError) 0.dp else headerHeight)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Palette.secondary, Palette.darkBlack),
                            startY = with(LocalDensity.current) {
                                if (destination != null && !hasImageError) 230.dp.toPx() else 0f
                            }
                        )
                    )
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                contentPadding = PaddingValues(
                    top = if (destination != null && !hasImageError) 0.dp else AppSpacing.p12,
                    bottom = AppSpacing.p12
                )
            ) {
                if (destination != null && !hasImageError) {
                    item(key = "destination-banner") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                        ) {
                            SubcomposeAsyncImage(
                                model = destination.cityBannerUrl,
                                contentDescription = destination.cityName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize(),
                                onError = { hasImageError = true },
                                loading = {
                                    ShimmerPlaceholder(
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Palette.transparentPrimary,
                                            0.3f to Palette.transparent,
                                            0.7f to Palette.transparent,
                                            0.9f to Palette.transparentPrimary,
                                            1.0f to Palette.secondary
                                        )
                                    )
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = headerHeight)
                            ) {
                                Text(
                                    text = destination.locationInformation,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Palette.white,
                                    fontSize = AppTextSizes.t24,
                                    style = TextStyle(shadow = Shadow(color = Palette.black, offset = Offset(2f, 2f), blurRadius = 8f))
                                )
                                Text(
                                    text = destination.airportName,
                                    fontWeight = FontWeight.Medium,
                                    color = Palette.white,
                                    fontSize = AppTextSizes.t12,
                                    style = TextStyle(shadow = Shadow(color = Palette.black, offset = Offset(2f, 2f), blurRadius = 8f))
                                )
                            }
                        }
                    }
                }
                items(flights, key = { it.fareId }) { flight ->
                    FlightCard(
                        flight = flight,
                        onClick = { onFlightSelected(flight) },
                        passengers = booking.totalPassengers,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.p8)
                    )
                }
            }
        }
    }
}

@Preview(name = "Vuelos disponibles", showBackground = true, showSystemUi = true)
@Composable
private fun FlightsContentPreview() {
    val fare = FlightFareOptionResponse(
        id = 1, fareCode = "ECONOMY", cabinClassCode = "ECONOMY",
        cabinClassName = "Economy", availableSeats = 8, basePrice = 434.99,
        totalBasePrice = 434.99, currency = "EUR", baggageAllowance = 7.0,
        refundable = false, changeable = true
    )

    val flight = Flight(
        option = FlightOptionResponse(
            id = 1, flightNumber = "IL613", originIata = "ALC", destinationIata = "JFK",
            departureTime = LocalDateTime.of(2027, 6, 3, 8, 30),
            arrivalTime = LocalDateTime.of(2027, 6, 3, 10, 25),
            durationMinutes = 475, status = "SCHEDULED", aircraftModel = "Airbus A350-1000", fares = listOf(fare)
        ),
        fare = fare,
        originCity = "Alicante",
        destinationCity = "Nueva York"
    )

    IlicitanAirlinesTheme {
        FlightsContent(
            state = FlightsUiState(
                flightsStatus = RequestStatus.Success(
                    FlightSearchResult(
                        outboundFlights = List(12) { index ->
                            flight.copy(
                                option = flight.option.copy(id = index.toLong() + 1),
                                fare = flight.fare.copy(id = index.toLong() + 1)
                            )
                        },
                        returnFlights = emptyList()
                    )
                )
            ),
            booking = BookingUiState(travelType = TravelType.ONE_WAY),
            isReturn = false,
            headerHeight = AppSpacing.p0,
            onRetry = {},
            onFlightSelected = {}
        )
    }
}

@Preview(name = "Cargando vuelos", showBackground = true, showSystemUi = true)
@Composable
private fun FlightsContentLoadingPreview() {
    IlicitanAirlinesTheme {
        FlightsContent(
            state = FlightsUiState(flightsStatus = RequestStatus.Loading),
            booking = BookingUiState(),
            isReturn = false,
            headerHeight = AppSpacing.p0,
            onRetry = {},
            onFlightSelected = {}
        )
    }
}

@Preview(name = "Error de búsqueda", showBackground = true, showSystemUi = true)
@Composable
private fun FlightsContentErrorPreview() {
    IlicitanAirlinesTheme {
        FlightsContent(
            state = FlightsUiState(flightsStatus = RequestStatus.Error(RequestErrorType.SERVER)),
            booking = BookingUiState(),
            isReturn = false,
            headerHeight = AppSpacing.p0,
            onRetry = {},
            onFlightSelected = {}
        )
    }
}

@Preview(name = "Sin vuelos disponibles", showBackground = true, showSystemUi = true)
@Composable
private fun FlightsContentEmptyPreview() {
    IlicitanAirlinesTheme {
        FlightsContent(
            state = FlightsUiState(
                flightsStatus = RequestStatus.Success(
                    FlightSearchResult(
                        outboundFlights = emptyList(),
                        returnFlights = emptyList()
                    )
                )
            ),
            booking = BookingUiState(),
            isReturn = false,
            headerHeight = AppSpacing.p0,
            onRetry = {},
            onFlightSelected = {}
        )
    }
}