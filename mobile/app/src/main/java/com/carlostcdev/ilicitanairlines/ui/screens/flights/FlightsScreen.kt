package com.carlostcdev.ilicitanairlines.ui.screens.flights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.sections.FlightCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun FlightsScreen(
    search: Flights,
    modifier: Modifier = Modifier,
    viewModel: FlightsViewModel = hiltViewModel(),
    onReturnStepChanged: (Boolean) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isRoundTrip = search.endDate != null
    val showReturnFlights = state.selectedOutbound != null && isRoundTrip
    val flights = if (showReturnFlights) state.returnFlights else state.outboundFlights
    val noFlightsAvailable = state.outboundFlights.isEmpty() || (isRoundTrip && state.returnFlights.isEmpty())

    LaunchedEffect(search) { viewModel.searchFlights(search) }
    LaunchedEffect(showReturnFlights) { onReturnStepChanged(showReturnFlights) }

    when {
        state.isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    CircularProgressIndicator(color = Palette.primary)
                    Text(
                        text = stringResource(R.string.list_loading, "vuelos"),
                        color = Palette.black
                    )
                }
            }
        }

        state.isError -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No se pudieron cargar los vuelos",
                        color = Palette.error
                    )
                    TextButton(onClick = { viewModel.searchFlights(search) }) {
                        Text(
                            text = "Reintentar",
                            color = Palette.primary
                        )
                    }
                }
            }
        }

        noFlightsAvailable -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se encontraron vuelos disponibles",
                    color = Palette.darkGray
                )
            }
        }

        else -> {
            key(showReturnFlights) {
                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(AppSpacing.p16),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    items(flights, key = { it.fareId }) { flight ->
                        FlightCard(
                            flight = flight,
                            onClick = {
                                if (showReturnFlights) viewModel.setReturnFlight(flight)
                                else viewModel.setOutboundFlight(flight)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}