package com.carlostcdev.ilicitanairlines.ui.screens.flights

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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightOptionResponse
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.ui.navigation.Baggages
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.sections.FlightCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.time.LocalDateTime

@Composable
fun FlightsScreen(
    search: Flights,
    viewModel: FlightsViewModel,
    modifier: Modifier = Modifier,
    headerHeight: Dp = 0.dp,
    onNavigateToReturn: (Flights) -> Unit = {},
    onNavigateToBaggages: (Baggages) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isRoundTrip = search.endDate != null
    val destination = if (search.isReturn) search.originAirportResponse else search.destinationAirportResponse

    LaunchedEffect(search) { viewModel.ensureSearch(search) }

    FlightsScreenContent(
        state = state,
        isRoundTrip = isRoundTrip,
        showReturnFlights = search.isReturn,
        destination = destination,
        headerHeight = headerHeight,
        onOutboundSelected = { flight ->
            viewModel.setOutboundFlight(flight)
            if (isRoundTrip) {
                onNavigateToReturn(search.copy(isReturn = true))
            } else {
                onNavigateToBaggages(Baggages(search.originAirportResponse.cityName, search.destinationAirportResponse.cityName, false))
            }
        },
        onReturnSelected = { flight ->
            viewModel.setReturnFlight(flight)
            onNavigateToBaggages(Baggages(search.originAirportResponse.cityName, search.destinationAirportResponse.cityName, true))
        },
        onRetry = { viewModel.searchFlights(search.copy(isReturn = false)) },
        modifier = modifier
    )
}

@Composable
private fun FlightsScreenContent(
    state: FlightsUiState,
    isRoundTrip: Boolean,
    onOutboundSelected: (Flight) -> Unit,
    onReturnSelected: (Flight) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    showReturnFlights: Boolean = false,
    destination: AirportResponse? = null,
    headerHeight: Dp = 0.dp
) {
    val flights = if (showReturnFlights) state.returnFlights else state.outboundFlights
    val noFlightsAvailable = state.outboundFlights.isEmpty() || (isRoundTrip && state.returnFlights.isEmpty())
    var hasImageError by remember(destination?.cityBannerUrl) { mutableStateOf(false) }

    when {
        state.isLoading -> {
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
                        text = stringResource(R.string.list_loading, "vuelos"),
                        color = Palette.black,
                        fontWeight = FontWeight.Medium,
                        fontSize = AppTextSizes.t14
                    )
                }
            }
        }

        state.isError -> {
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
                            text = stringResource(R.string.flight_error_found),
                            color = Palette.error,
                            fontWeight = FontWeight.Medium,
                            fontSize = AppTextSizes.t14
                        )
                    }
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
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                contentPadding = PaddingValues(
                    top = if (destination != null && !hasImageError) 0.dp else AppSpacing.p12,
                    bottom = AppSpacing.p12
                )
            ) {
                if (destination != null && !hasImageError) {
                    item(key = "destination-banner") {
                        FlightDestinationBanner(
                            destination = destination,
                            headerHeight = headerHeight,
                            onError = { hasImageError = true }
                        )
                    }
                }
                items(flights, key = { it.fareId }) { flight ->
                    FlightCard(
                        flight = flight,
                        onClick = { if (showReturnFlights) onReturnSelected(flight) else onOutboundSelected(flight) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.p8)
                    )
                }
            }
        }
    }
}

@Composable
private fun FlightDestinationBanner(
    destination: AirportResponse,
    onError: () -> Unit,
    modifier: Modifier = Modifier,
    headerHeight: Dp = 0.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
    ) {
        AsyncImage(
            model = destination.cityBannerUrl,
            contentDescription = destination.cityName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
            onError = { onError() }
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

@Preview(name = "Vuelos disponibles", showBackground = true, showSystemUi = true)
@Composable
private fun FlightsScreenPreview() {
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
            durationMinutes = 475, status = "SCHEDULED", fares = listOf(fare)
        ),
        fare = fare,
        originCity = "Alicante",
        destinationCity = "Nueva York"
    )

    IlicitanAirlinesTheme {
        FlightsScreenContent(
            state = FlightsUiState(
                outboundFlights = List(12) { index ->
                    flight.copy(
                        option = flight.option.copy(id = index.toLong() + 1),
                        fare = flight.fare.copy(id = index.toLong() + 1)
                    )
                },
                isLoading = false
            ),
            isRoundTrip = false,
            onOutboundSelected = {},
            onReturnSelected = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Sin vuelos disponibles", showBackground = true, showSystemUi = true)
@Composable
private fun FlightsScreenEmptyPreview() {
    IlicitanAirlinesTheme {
        FlightsScreenContent(
            state = FlightsUiState(isLoading = false),
            isRoundTrip = false,
            onOutboundSelected = {},
            onReturnSelected = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Error", showBackground = true, showSystemUi = true)
@Composable
private fun FlightsScreenErrorPreview() {
    IlicitanAirlinesTheme {
        FlightsScreenContent(
            state = FlightsUiState(isLoading = false, isError = true),
            isRoundTrip = false,
            onOutboundSelected = {},
            onReturnSelected = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Cargando vuelos", showBackground = true, showSystemUi = true)
@Composable
private fun FlightsScreenLoadingPreview() {
    IlicitanAirlinesTheme {
        FlightsScreenContent(
            state = FlightsUiState(isLoading = true),
            isRoundTrip = false,
            onOutboundSelected = {},
            onReturnSelected = {},
            onRetry = {}
        )
    }
}