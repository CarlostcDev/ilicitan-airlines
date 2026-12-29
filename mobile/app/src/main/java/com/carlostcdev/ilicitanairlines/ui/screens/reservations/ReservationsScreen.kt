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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.ui.components.containers.ReservationCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightDate

@Composable
fun ReservationsScreen(
    modifier: Modifier = Modifier,
    viewModel: ReservationsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val reservations = state.reservations.filter { state.selectedTab.matches(it.status) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.white)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.p12)
                .clip(AppShapes.b15)
                .background(Palette.lightGray)
                .selectableGroup()
                .padding(AppSpacing.p4),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
        ) {
            ReservationTabType.entries.forEach { tab ->
                val selected = state.selectedTab == tab
                val backgroundColor by animateColorAsState(
                    if (selected) Palette.primary else Palette.lightGray
                )
                val contentColor by animateColorAsState(
                    if (selected) Palette.white else Palette.lightBlack
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = AppDimensions.s48)
                        .clip(AppShapes.b10)
                        .background(backgroundColor)
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { viewModel.onChangeTab(tab) }
                        )
                        .padding(AppSpacing.p8),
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
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = AppSpacing.p12,
                end = AppSpacing.p12,
                bottom = AppSpacing.p16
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
                    onClickReservation = {}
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