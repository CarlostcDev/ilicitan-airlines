package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun PassengersScreen(
    user: UserAccountResponse?,
    isLogged: Boolean,
    modifier: Modifier = Modifier,
    viewModel: PassengersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(isLogged, user?.id) {
        viewModel.loadPassengers(isLogged)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AppSpacing.p12),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        if (isLogged) {
            Text(text = stringResource(R.string.saved_passengers))

            when (state.savedPassengersStatus) {
                RequestStatus.Idle -> Unit

                RequestStatus.Loading -> CircularProgressIndicator(color = Palette.primary)

                RequestStatus.Error -> {
                    Text(text = stringResource(R.string.passengers_load_error))
                    AppButton(
                        label = stringResource(R.string.retry),
                        onClick = { viewModel.loadPassengers(isLogged) }
                    )
                }

                is RequestStatus.Success -> {
                    if (state.savedPassengers.isEmpty()) {
                        Text(text = stringResource(R.string.no_saved_passengers))
                    } else {
                        state.savedPassengers.forEach { passenger ->
                            Text(text = "${passenger.firstName} ${passenger.lastName}")
                        }
                    }
                }
            }
        }
    }
}