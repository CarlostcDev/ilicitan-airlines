package com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail

import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ApiDataResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.BoardingPassResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.CheckinResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCancellationResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationDetailResponse
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

data class ReservationDetailUiState(
    val detailStatus: RequestStatus<ReservationDetailResponse> = RequestStatus.Idle,
    val apiDataStatus: RequestStatus<ApiDataResponse> = RequestStatus.Idle,
    val checkinStatus: RequestStatus<CheckinResponse> = RequestStatus.Idle,
    val boardingPassesStatus: RequestStatus<List<BoardingPassResponse>> = RequestStatus.Idle,
    val cancellationStatus: RequestStatus<ReservationCancellationResponse> = RequestStatus.Idle
) {
    val detail get() = detailStatus.dataOrNull()
    val flights get() = detail?.reservation?.flights.orEmpty()
    val passengers get() = detail?.passengers.orEmpty()
    val tickets get() = detail?.tickets.orEmpty()
    val apiData get() = apiDataStatus.dataOrNull()
    val checkin get() = checkinStatus.dataOrNull()
    val boardingPasses get() = boardingPassesStatus.dataOrNull().orEmpty()
    val cancellable: Boolean get() = detail?.cancellable == true && cancellationStatus != RequestStatus.Loading
    val isLoading: Boolean get() = detailStatus == RequestStatus.Loading || apiDataStatus == RequestStatus.Loading ||
            checkinStatus == RequestStatus.Loading || boardingPassesStatus == RequestStatus.Loading ||
            cancellationStatus == RequestStatus.Loading
}
