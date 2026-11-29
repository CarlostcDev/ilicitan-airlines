package com.carlostcdev.ilicitanairlines.ui.screens.flights

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carlostcdev.ilicitanairlines.ui.sections.FlightCard
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme

@Composable
fun FlightsScreen(
    modifier: Modifier = Modifier,
    viewModel: FlightsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
    ) {
        state.returnFlights.forEach { flight ->
            FlightCard(
                flight = flight,
                onClick = { viewModel.setOutboundFlight(flight) }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FlightsScreenPreview() {
    IlicitanAirlinesTheme {
        FlightsScreen()
    }
}