package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.DateRangePicker
import com.carlostcdev.ilicitanairlines.ui.components.TextField
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.time.LocalDate

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .padding(AppSpacing.p12)
            .fillMaxSize()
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
                    placeholder = stringResource(R.string.origin_input_placeholder),
                    errorMsg = state.originError?.let { stringResource(it, 3) }.orEmpty(),
                    icon = R.drawable.ic_flight_takeoff
                )
                TextField(
                    title = stringResource(R.string.destination_input_title),
                    value = state.destination,
                    onValueChange = viewModel::onDestinationChange,
                    placeholder = stringResource(R.string.destination_input_placeholder),
                    errorMsg = state.destinationError?.let { stringResource(it, 3) }.orEmpty(),
                    icon = R.drawable.ic_flight_land
                )
                DateRangePicker(
                    startDate = null,
                    endDate = null,
                    onDatesSelected = { _, _ -> }
                )
                AppButton(
                    label = stringResource(R.string.search_flights),
                    onClick = {},
                    buttonType = AppButtonType.PRIMARY,
                    enabled = state.originError != null && state.destinationError != null
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    IlicitanAirlinesTheme {
        HomeScreen()
    }
}