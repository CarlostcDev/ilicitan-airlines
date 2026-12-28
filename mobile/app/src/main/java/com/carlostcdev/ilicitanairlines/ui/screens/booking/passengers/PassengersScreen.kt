package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.model.BookingPassenger
import com.carlostcdev.ilicitanairlines.model.enums.PassengerType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.components.PassengerDocumentForm
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.components.PassengerForm
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun PassengersScreen(
    user: UserAccountResponse?,
    isLogged: Boolean,
    passengerTypes: List<PassengerType>,
    travelStartDate: LocalDate?,
    travelEndDate: LocalDate?,
    confirmedPassengers: List<BookingPassenger>,
    onConfirm: (List<BookingPassenger>) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PassengersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val passengerCount = passengerTypes.size
    val departureDate = travelStartDate ?: return
    val showSavedPassengersStatus = isLogged && (state.savedPassengersStatus == RequestStatus.Loading || state.savedPassengersStatus is RequestStatus.Error)

    LaunchedEffect(isLogged, user?.id) {
        viewModel.loadPassengers(isLogged)
    }

    LaunchedEffect(passengerCount, user?.email, isLogged) {
        viewModel.initializePassengers(passengerCount, confirmedPassengers, user?.email?.takeIf { isLogged })
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = AppSpacing.p12,
            top = AppSpacing.p0,
            end = AppSpacing.p12,
            bottom = AppSpacing.p12
        ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p20)
    ) {
        if (showSavedPassengersStatus) {
            item {
                when (val status = state.savedPassengersStatus) {
                    RequestStatus.Loading -> CircularProgressIndicator(color = Palette.primary)
                    is RequestStatus.Error -> {
                        Column {
                            Text(stringResource(status.messageRes))
                            if (status.isRetryable) {
                                AppButton(
                                    label = stringResource(R.string.retry),
                                    onClick = { viewModel.loadPassengers(isLogged) }
                                )
                            }
                        }
                    }
                    else -> Unit
                }
            }
        }

        itemsIndexed(state.forms) { index, form ->
            val passengerType = passengerTypes.getOrNull(index) ?: return@itemsIndexed

            PassengerForm(
                index = index,
                passengerType = passengerType,
                state = form,
                savedPassengers = state.savedPassengers.filter { passenger ->
                    state.forms.none { it != form && it.savedPassengerId == passenger.id }
                },
                onSelectPassenger = { viewModel.selectSavedPassenger(index, it, passengerType, departureDate) },
                onChangeGender = { viewModel.onChangeGender(index, it) },
                onClear = { viewModel.clearPassenger(index) },
                onChangeBirthDate = { viewModel.onChangeBirthDate(index, it, passengerType, departureDate) },
                onChangeNationality = { viewModel.onChangeNationality(index, it) },
                documentContent = {
                    PassengerDocumentForm(
                        state = form,
                        onSelectDocument = { viewModel.selectSavedDocument(index, it) },
                        onRetryDocuments = { viewModel.loadSavedDocuments(index) },
                        onChangeDocument = { viewModel.onChangeDocument(index, it) }
                    )
                }
            )
        }

        item {
            AppButton(
                label = stringResource(R.string.confirm),
                enabled = travelEndDate != null &&
                        state.forms.size == passengerCount &&
                        state.forms.none { it.documentDetailsStatus == RequestStatus.Loading },
                onClick = {
                    travelEndDate?.let { date ->
                        val passengers = viewModel.confirmPassengers(passengerTypes, departureDate, date)

                        if (passengers != null) {
                            onConfirm(passengers)
                        } else {
                            val invalidIndex = viewModel.uiState.value.forms.indexOfFirst { !it.errors.isValid }

                            if (invalidIndex >= 0) {
                                scope.launch {
                                    listState.animateScrollToItem(invalidIndex + if (showSavedPassengersStatus) 1 else 0)
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}