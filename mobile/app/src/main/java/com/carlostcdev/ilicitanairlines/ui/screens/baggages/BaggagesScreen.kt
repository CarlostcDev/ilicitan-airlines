package com.carlostcdev.ilicitanairlines.ui.screens.baggages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.ui.navigation.Baggages
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus

@Composable
fun BaggagesScreen(
    baggages: Baggages,
    modifier: Modifier = Modifier,
    viewModel: BaggagesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val baggageOptions = (state.baggageOptionsStatus as? RequestStatus.Success)?.data.orEmpty()
    val originIataCode = baggages.originIataCode
    val destinationIataCode = baggages.destinationIataCode


}