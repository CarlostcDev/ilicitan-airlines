package com.carlostcdev.ilicitanairlines.ui.screens.reservations

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.containers.ReservationCard
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.components.sheets.SheetTemplate
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightDate
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

@Composable
fun ReservationsScreen(
    onReservationClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReservationsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    var showAddReservation by rememberSaveable { mutableStateOf(false) }

    val reservations = state.reservations
        .filter { state.selectedTab.matches(it.status) }
        .sortedBy { reservation ->
            reservation.flights.firstOrNull()?.let {
                it.estimatedDepartureUtc ?: it.scheduledDepartureUtc
            }
        }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Palette.white)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup()
                    .padding(AppSpacing.p12),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                ReservationTabType.entries.forEach { tab ->
                    val selected = state.selectedTab == tab
                    val backgroundColor by animateColorAsState(if (selected) Palette.transparentSecondary else Palette.lightGray)
                    val contentColor by animateColorAsState(if (selected) Palette.primary else Palette.black)

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(backgroundColor)
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = { viewModel.onChangeTab(tab) }
                            )
                            .padding(horizontal = AppSpacing.p28, vertical = AppSpacing.p8),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(tab.tabName),
                            fontSize = AppTextSizes.t14,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            LazyColumn(
                state = remember(state.selectedTab, reservations.map { it.id }) { LazyListState() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = AppSpacing.p12,
                    end = AppSpacing.p12,
                    bottom = AppDimensions.s56 + AppSpacing.p32
                ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                items(
                    items = reservations,
                    key = { it.id }
                ) { reservation ->
                    val flight = reservation.flights.firstOrNull() ?: return@items

                    ReservationCard(
                        url = "https://assets.ilicitan-airlines.com/backgrounds/cities/${flight.destinationIata}-background.webp",
                        city = flight.destinationIata,
                        departureDate = (flight.estimatedDepartureUtc ?: flight.scheduledDepartureUtc).formatFlightDate(flight.originTimezone),
                        onClickReservation = { onReservationClick(reservation.id) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                viewModel.resetAddReservationStatus()
                showAddReservation = true
            },
            containerColor = Palette.primary,
            contentColor = Palette.white,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(AppSpacing.p16)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = stringResource(R.string.add_reservation)
            )
        }
    }

    if (showAddReservation) {
        SheetTemplate(
            onDismiss = { showAddReservation = false }
        ) { closeSheet ->
            val bookingReference = rememberTextFieldState()
            val passengerName = rememberTextFieldState()
            val status = state.addReservationStatus
            val isLoading = status is RequestStatus.Loading

            LaunchedEffect(status) {
                if (status is RequestStatus.Success) closeSheet()
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(AppSpacing.p16),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                Text(
                    text = stringResource(R.string.add_reservation),
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.Bold,
                    color = Palette.black
                )
                AppTextField(
                    state = bookingReference,
                    title = stringResource(R.string.reservation_reference),
                    placeholder = stringResource(R.string.reservation_reference_placeholder),
                    writable = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Next
                    )
                )
                AppTextField(
                    state = passengerName,
                    title = stringResource(R.string.reservation_passenger_name),
                    placeholder = stringResource(R.string.reservation_passenger_name_placeholder),
                    leftIcon = R.drawable.ic_user,
                    writable = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done
                    )
                )

                if (status is RequestStatus.Error) {
                    Text(
                        text = stringResource(status.messageRes),
                        color = Palette.error,
                        fontSize = AppTextSizes.t14
                    )
                }

                AppButton(
                    label = stringResource(if (isLoading) R.string.loading else R.string.add_reservation),
                    enabled = !isLoading && bookingReference.text.length == 6 && passengerName.text.isNotBlank(),
                    onClick = {
                        viewModel.addReservation(
                            bookingReference.text.toString(),
                            passengerName.text.toString()
                        )
                    }
                )
            }
        }
    }
}

enum class ReservationTabType(
    @param:StringRes val tabName: Int,
    private vararg val statuses: ReservationStatus
) {
    ALL(R.string.reservations_all),
    ACTIVE(
        R.string.reservations_active,
        ReservationStatus.CONFIRMED,
        ReservationStatus.PENDING
    ),
    PREVIOUS(
        R.string.reservations_previous,
        ReservationStatus.COMPLETED
    );

    fun matches(status: ReservationStatus): Boolean = statuses.isEmpty() || status in statuses
}
