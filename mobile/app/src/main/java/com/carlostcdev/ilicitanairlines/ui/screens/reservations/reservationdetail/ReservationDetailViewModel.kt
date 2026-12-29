package com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ApiDataRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.repository.ReservationAccess
import com.carlostcdev.ilicitanairlines.data.remote.reservation.repository.ReservationRepository
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.request
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReservationDetailViewModel @Inject constructor(
    private val reservationRepository: ReservationRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReservationDetailUiState())
    val uiState = _uiState.asStateFlow()

    private var operationJob: Job? = null
    private var access: ReservationAccess? = null
    private var sessionKey = sessionManager.session.value?.sessionKey

    init {
        viewModelScope.launch {
            sessionManager.session.map { it?.sessionKey }.distinctUntilChanged().collect { key ->
                if (sessionKey != key) {
                    sessionKey = key
                    reset()
                }
            }
        }
    }

    fun openReservation(access: ReservationAccess) {
        if (sessionManager.session.value?.sessionKey != sessionKey || sessionKey == null) return
        reset()
        this.access = access
        refresh()
    }

    fun refresh() {
        val current = access ?: return
        if (operationJob?.isActive == true) return
        _uiState.update { it.copy(detailStatus = RequestStatus.Loading) }
        operationJob = viewModelScope.launch {
            val result = request { reservationRepository.getReservation(current) }
            if (access == current) _uiState.update { it.copy(detailStatus = result) }
        }
    }

    fun getApiData(ticketId: Long) {
        val current = access ?: return
        if (operationJob?.isActive == true || _uiState.value.tickets.none { it.id == ticketId }) return
        _uiState.update { it.copy(apiDataStatus = RequestStatus.Loading) }
        operationJob = viewModelScope.launch {
            val result = request { reservationRepository.getApiData(current, ticketId) }
            if (access == current) _uiState.update { it.copy(apiDataStatus = result) }
        }
    }

    fun updateApiData(ticketId: Long, data: ApiDataRequest) {
        val current = access ?: return
        val apiData = _uiState.value.apiData ?: return
        if (operationJob?.isActive == true || !apiData.editable || apiData.ticketId != ticketId) return
        _uiState.update { it.copy(apiDataStatus = RequestStatus.Loading) }
        operationJob = viewModelScope.launch {
            val result = request { reservationRepository.updateApiData(current, ticketId, data) }
            if (access == current) _uiState.update { it.copy(apiDataStatus = result) }
        }
    }

    fun getCheckin(segmentId: Long) = loadCheckin(segmentId, confirm = false)

    fun checkIn(segmentId: Long) = loadCheckin(segmentId, confirm = true)

    private fun loadCheckin(segmentId: Long, confirm: Boolean) {
        val current = access ?: return
        val state = _uiState.value
        if (operationJob?.isActive == true || state.flights.none { it.id == segmentId }) return
        if (confirm && (state.checkin?.reservationFlightId != segmentId || state.checkin?.available != true)) return
        _uiState.update { it.copy(checkinStatus = RequestStatus.Loading, boardingPassesStatus = RequestStatus.Idle) }

        operationJob = viewModelScope.launch {
            val result = request {
                if (confirm) reservationRepository.checkIn(current, segmentId)
                else reservationRepository.getCheckin(current, segmentId)
            }
            if (access != current) return@launch
            _uiState.update { it.copy(checkinStatus = result) }
            if (result.dataOrNull()?.completed == true) {
                val detail = request { reservationRepository.getReservation(current) }
                if (access == current) _uiState.update {
                    it.copy(
                        detailStatus = detail,
                        apiDataStatus = RequestStatus.Idle,
                        boardingPassesStatus = RequestStatus.Success(result.dataOrNull()?.boardingPasses.orEmpty())
                    )
                }
            }
        }
    }

    fun getBoardingPasses(segmentId: Long) {
        val current = access ?: return
        if (operationJob?.isActive == true || _uiState.value.flights.none { it.id == segmentId }) return
        _uiState.update { it.copy(boardingPassesStatus = RequestStatus.Loading) }
        operationJob = viewModelScope.launch {
            val result = request { reservationRepository.getBoardingPasses(current, segmentId) }
            if (access == current) _uiState.update { it.copy(boardingPassesStatus = result) }
        }
    }

    fun cancelReservation() {
        val current = access ?: return
        if (operationJob?.isActive == true || !_uiState.value.cancellable) return
        _uiState.update { it.copy(cancellationStatus = RequestStatus.Loading) }
        operationJob = viewModelScope.launch {
            val result = request { reservationRepository.cancelReservation(current) }
            if (access != current) return@launch
            _uiState.update { it.copy(cancellationStatus = result) }
            if (result is RequestStatus.Success) {
                val detail = request { reservationRepository.getReservation(current) }
                if (access == current) _uiState.update {
                    it.copy(detailStatus = detail, checkinStatus = RequestStatus.Idle,
                        apiDataStatus = RequestStatus.Idle, boardingPassesStatus = RequestStatus.Idle)
                }
            }
        }
    }

    fun reset() {
        operationJob?.cancel()
        operationJob = null
        access = null
        _uiState.value = ReservationDetailUiState()
    }
}
