package com.carlostcdev.ilicitanairlines.ui.screens.reservations

import com.carlostcdev.ilicitanairlines.data.local.reservation.SavedReservation
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationPageResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationSummaryResponse
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

data class ReservationsUiState(
    val accountReservationsStatus: RequestStatus<ReservationPageResponse> = RequestStatus.Idle,
    val savedReservationsStatus: RequestStatus<List<SavedReservation>> = RequestStatus.Idle,
    val savedReservationDetails: Map<Long, RequestStatus<ReservationSummaryResponse>> = emptyMap(),
    val addReservationStatus: RequestStatus<SavedReservation> = RequestStatus.Idle,
    val removeReservationStatus: RequestStatus<Unit> = RequestStatus.Idle,
    val selectedTab: ReservationTabType = ReservationTabType.ALL
) {
    val accountReservations: List<ReservationSummaryResponse> get() = accountReservationsStatus.dataOrNull()?.reservations.orEmpty()
    val savedReservations: List<SavedReservation> get() = savedReservationsStatus.dataOrNull().orEmpty()
    val reservations: List<ReservationSummaryResponse> get() =
        (accountReservations + savedReservationDetails.values.mapNotNull { it.dataOrNull() }).distinctBy { it.id }
}
