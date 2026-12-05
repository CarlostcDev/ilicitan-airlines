package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.DateRangePicker
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.TextField
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
    onSearchFlights: (Flights) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val departureAirports = when (val status = state.departureAirportsStatus) {
        is AirportRequestStatus.Success -> status.airports
        else -> emptyList()
    }
    val arrivalAirports = (state.arrivalAirportsStatus as? AirportRequestStatus.Success)?.airports.orEmpty()

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier.matchParentSize()
        ) {
            Image(
                painter = painterResource(R.drawable.bg_home),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1489f / 1056f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Brush.verticalGradient(colors = listOf(Palette.secondaryBlack, Palette.darkBlack)))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.p12)
                .padding(top = AppSpacing.p96),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Card(
                shape = AppShapes.b20,
                colors = CardDefaults.cardColors(containerColor = Palette.white),
                elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
            ) {
                Column(
                    modifier = Modifier.padding(AppSpacing.p20),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    TextField(
                        title = stringResource(R.string.origin_input_title),
                        value = state.origin,
                        onValueChange = viewModel::onOriginChange,
                        onAirportSelected = viewModel::onOriginSelected,
                        isLoadingAirports = state.departureAirportsStatus is AirportRequestStatus.Loading,
                        placeholder = stringResource(R.string.origin_input_placeholder),
                        errorMsg = state.originError?.let { stringResource(it, 3) }.orEmpty(),
                        icon = R.drawable.ic_flight_takeoff,
                        airports = departureAirports.filter {
                            it.iataCode.contains(state.origin, ignoreCase = true) ||
                            it.cityName.contains(state.origin, ignoreCase = true) ||
                            it.airportName.contains(state.origin, ignoreCase = true)
                        }
                    )
                    TextField(
                        title = stringResource(R.string.destination_input_title),
                        value = state.destination,
                        placeholder = stringResource(R.string.destination_input_placeholder),
                        errorMsg = state.destinationError?.let { stringResource(it, 3) }.orEmpty(),
                        icon = R.drawable.ic_flight_land,
                        onValueChange = viewModel::onDestinationChange,
                        onAirportSelected = viewModel::onDestinationSelected,
                        isLoadingAirports = state.arrivalAirportsStatus is AirportRequestStatus.Loading,
                        writable = state.selectedOrigin != null,
                        airports = arrivalAirports.filter {
                            it.iataCode.contains(state.destination, ignoreCase = true) ||
                            it.cityName.contains(state.destination, ignoreCase = true) ||
                            it.airportName.contains(state.destination, ignoreCase = true)
                        }
                    )
                    Separator()
                    DateRangePicker(
                        startDate = state.departureDate,
                        endDate = state.arrivalDate,
                        onDatesSelected = viewModel::onDatesSelected,
                        startError = state.departureError?.let { stringResource(it) }.orEmpty(),
                        endError = state.arrivalError?.let { stringResource(it) }.orEmpty(),
                        maxBookingMonths = 12
                    )
                    AppButton(
                        label = stringResource(R.string.search_flights),
                        onClick = {
                            if (viewModel.validate()) {
                                val origin = state.selectedOrigin ?: return@AppButton
                                val destination = state.selectedDestination ?: return@AppButton
                                val departureDate = state.departureDate ?: return@AppButton
                                onSearchFlights(
                                    Flights(
                                        originIataCode = origin.iataCode,
                                        destinationIataCode = destination.iataCode,
                                        originCity = origin.cityName,
                                        destinationCity = destination.cityName,
                                        startDate = departureDate,
                                        endDate = state.arrivalDate
                                    )
                                )
                            }
                        },
                        buttonType = AppButtonType.PRIMARY
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    IlicitanAirlinesTheme {
        HomeScreen()
    }
}