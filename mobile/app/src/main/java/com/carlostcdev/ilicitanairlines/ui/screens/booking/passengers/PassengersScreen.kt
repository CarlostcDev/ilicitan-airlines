package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.model.BookingPassenger
import com.carlostcdev.ilicitanairlines.model.enums.PassengerType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.containers.PassengerContainer
import com.carlostcdev.ilicitanairlines.ui.components.others.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.components.PassengerDocumentForm
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.components.PassengerForm
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.rules.BookingRules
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
    val focusManager = LocalFocusManager.current
    val passengerCount = passengerTypes.size
    val departureDate = travelStartDate ?: return
    val accountEmail = user?.email?.takeIf { isLogged }

    var expandedIndex by rememberSaveable(passengerCount) { mutableIntStateOf(0) }

    LaunchedEffect(isLogged, user?.id) {
        viewModel.loadPassengers(isLogged)
    }

    LaunchedEffect(passengerCount, accountEmail, isLogged) {
        viewModel.initializePassengers(passengerCount, confirmedPassengers, accountEmail)
    }

    if (state.forms.size != passengerCount) {
        LoadingOverlay()
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.white)
            .imePadding()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                    ) {
                        Text(
                            text = stringResource(R.string.passenger_travel_data),
                            modifier = Modifier.weight(1f),
                            fontSize = AppTextSizes.t18,
                            fontWeight = FontWeight.Bold,
                            color = Palette.black
                        )
                        Text(
                            text = pluralStringResource(
                                R.plurals.baggage_passengers,
                                passengerCount,
                                passengerCount
                            ),
                            modifier = Modifier
                                .background(Palette.transparentSecondary, AppShapes.b5)
                                .padding(horizontal = AppSpacing.p8, vertical = AppSpacing.p4),
                            fontSize = AppTextSizes.t14,
                            fontWeight = FontWeight.SemiBold,
                            color = Palette.secondary
                        )
                    }

                    Text(
                        text = stringResource(R.string.passenger_travel_description),
                        fontSize = AppTextSizes.t14,
                        color = Palette.lightBlack
                    )

                    val status = state.savedPassengersStatus

                    if (isLogged && status is RequestStatus.Error) {
                        Text(
                            text = stringResource(status.messageRes),
                            fontSize = AppTextSizes.t14,
                            color = Palette.error
                        )
                        if (status.isRetryable) {
                            AppButton(
                                label = stringResource(R.string.retry),
                                onClick = { viewModel.loadPassengers(isLogged) }
                            )
                        }
                    }
                }
            }

            itemsIndexed(
                items = state.forms,
                key = { index, _ -> index }
            ) { index, form ->
                val passengerType = passengerTypes[index]
                val fullName = "${form.firstName.text} ${form.lastName.text}".trim()

                val typeName = when (passengerType) {
                    PassengerType.ADULT -> stringResource(R.string.adult)
                    PassengerType.MINOR -> stringResource(R.string.minor, BookingRules.MIN_ADULT_AGE)
                }

                val title = if (fullName.isNotBlank()) {
                    fullName
                } else {
                    stringResource(
                        R.string.comparation,
                        stringResource(R.string.passenger_number, index + 1),
                        typeName
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    PassengerContainer(
                        title = title,
                        leftIcon = R.drawable.ic_user,
                        isExpanded = expandedIndex == index,
                        onExpandedChange = { expanded ->
                            focusManager.clearFocus()
                            expandedIndex = if (expanded) index else -1

                            if (expanded) {
                                scope.launch {
                                    listState.animateScrollToItem(index + 1)
                                }
                            }
                        }
                    ) {
                        PassengerForm(
                            index = index,
                            state = form,
                            hasAccountEmail = accountEmail != null,
                            savedPassengers = state.savedPassengers.filter { passenger ->
                                state.forms.withIndex().none {
                                    it.index != index && it.value.savedPassengerId == passenger.id
                                }
                            },
                            onSelectPassenger = {
                                viewModel.selectSavedPassenger(index, it, passengerType, departureDate)
                            },
                            onChangeGender = { viewModel.onChangeGender(index, it) },
                            onClear = { viewModel.clearPassenger(index) },
                            onChangeBirthDate = {
                                viewModel.onChangeBirthDate(index, it, passengerType, departureDate)
                            },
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

                    if (!form.errors.isValid && expandedIndex != index) {
                        Text(
                            text = stringResource(R.string.passenger_review_data),
                            fontSize = AppTextSizes.t14,
                            color = Palette.error,
                            modifier = Modifier.padding(start = AppSpacing.p8)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Palette.silverGray)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p12)
        ) {
            AppButton(
                label = stringResource(R.string.passenger_continue_payment),
                enabled = travelEndDate != null &&
                        passengerCount > 0 &&
                        (!isLogged || accountEmail != null) &&
                        state.forms.none { it.documentDetailsStatus == RequestStatus.Loading },
                onClick = {
                    focusManager.clearFocus()

                    travelEndDate?.let { date ->
                        val passengers = viewModel.confirmPassengers(passengerTypes, departureDate, date)

                        if (passengers != null) {
                            onConfirm(passengers)
                        } else {
                            val invalidIndex = viewModel.uiState.value.forms.indexOfFirst {
                                !it.errors.isValid
                            }

                            if (invalidIndex >= 0) {
                                expandedIndex = invalidIndex

                                scope.launch {
                                    listState.animateScrollToItem(invalidIndex + 1)
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}