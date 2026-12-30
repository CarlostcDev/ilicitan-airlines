package com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.local.session.StoredSession
import com.carlostcdev.ilicitanairlines.data.remote.airport.repository.AirportRepository
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ApiDataRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.repository.ReservationAccess
import com.carlostcdev.ilicitanairlines.data.remote.reservation.repository.ReservationRepository
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.ui.enums.StatusSnackbarType
import com.carlostcdev.ilicitanairlines.util.state.RequestErrorType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.notifySnackbar
import com.carlostcdev.ilicitanairlines.util.state.request
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class ReservationDetailViewModel @Inject constructor(
    private val reservationRepository: ReservationRepository,
    private val sessionManager: SessionManager,
    private val airportRepository: AirportRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(ReservationDetailUiState())
    val uiState = _uiState.asStateFlow()

    private var operationJob: Job? = null
    private var access: ReservationAccess? = null
    private var openedId: Long? = null
    private var airportsJob: Job? = null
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

    fun openReservation(reservationId: Long) {
        if (openedId != reservationId) {
            reset()
            openedId = reservationId
        }

        loadAirports()
        refresh()
    }

    private fun loadAirports() {
        val reservationId = openedId ?: return
        if (_uiState.value.airports.isNotEmpty() || airportsJob?.isActive == true) return

        airportsJob = viewModelScope.launch {
            val result = request(onError = {}) { airportRepository.getDepartureAirports() }

            if (openedId == reservationId && result is RequestStatus.Success) {
                _uiState.update { state ->
                    state.copy(airports = result.data.associateBy { it.iataCode })
                }
            }
        }
    }

    fun refresh() {
        val id = openedId ?: return
        if (operationJob?.isActive == true) return
        val session = sessionManager.session.value ?: return
        if (session.sessionKey != sessionKey) return

        _uiState.update {
            it.copy(isRefreshing = true, refreshError = null,
                detailStatus = if (it.detail == null) RequestStatus.Loading else it.detailStatus)
        }
        operationJob = viewModelScope.launch {
            if (access == null) {
                val savedResult = request(onError = {}) { reservationRepository.getSavedReservations() }
                if (savedResult is RequestStatus.Error) {
                    _uiState.update { it.copy(detailStatus = savedResult, isRefreshing = false) }
                    return@launch
                }
                val saved = savedResult.dataOrNull().orEmpty().firstOrNull { it.reservationId == id }
                access = when {
                    saved != null -> ReservationAccess.Saved(saved)
                    session is StoredSession.Authenticated -> ReservationAccess.Account(id, session.sessionId)
                    else -> null
                }
                _uiState.update { it.copy(savedLocally = saved != null) }
            }

            val current = access
            if (current == null) {
                _uiState.update { it.copy(detailStatus = RequestStatus.Error(RequestErrorType.NOT_FOUND), isRefreshing = false) }
                return@launch
            }
            loadDetail(current)
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    private suspend fun loadDetail(current: ReservationAccess) {
        val result = request(onError = {}) { reservationRepository.getReservation(current) }
        if (access != current) return
        if (result is RequestStatus.Error) {
            _uiState.update {
                it.copy(detailStatus = if (it.detail == null) result else it.detailStatus, refreshError = result)
            }
            return
        }
        _uiState.update { state ->
            val updated = state.copy(detailStatus = result, now = Instant.now(), refreshError = null)
            val available = updated.flights.filterNot(updated::isUsed)
            val selected = if (updated.completed) null else
                available.firstOrNull { it.id == state.selectedSegmentId } ?: updated.nextFlight
            if (selected?.id == state.selectedSegmentId) updated
            else updated.copy(selectedSegmentId = selected?.id, checkinStatus = RequestStatus.Idle,
                apiDataStatus = RequestStatus.Idle, apiUpdateStatus = RequestStatus.Idle, reviewStatus = RequestStatus.Idle)
        }
        val state = _uiState.value
        if (!state.completed && state.reservation?.status == ReservationStatus.CONFIRMED) {
            state.selectedSegmentId?.let { loadCheckin(current, it) }
        }
    }

    private suspend fun loadCheckin(current: ReservationAccess, segmentId: Long) {
        val result = request(onError = {}) { reservationRepository.getCheckin(current, segmentId) }
        if (access == current && _uiState.value.selectedSegmentId == segmentId) {
            _uiState.update { it.copy(checkinStatus = result, now = Instant.now()) }
        }
    }

    fun tick() {
        val previous = _uiState.value
        val updated = previous.copy(now = Instant.now())
        if (previous.checkinWindow != updated.checkinWindow ||
            previous.cancellable != updated.cancellable ||
            previous.flightTickets.any { previous.canEditApiData(it) != updated.canEditApiData(it) } ||
            previous.now.epochSecond / 86400 != updated.now.epochSecond / 86400) {
            _uiState.value = updated
            if (previous.checkinWindow != updated.checkinWindow && updated.checkinWindow == CheckinWindow.OPEN) refresh()
        }
    }

    fun selectFlight(segmentId: Long) {
        val current = access ?: return
        val state = _uiState.value
        if (operationJob?.isActive == true || state.selectedSegmentId == segmentId || state.completed ||
            state.flights.none { it.id == segmentId && !state.isUsed(it) }) return
        _uiState.update { it.copy(selectedSegmentId = segmentId, checkinStatus = RequestStatus.Loading,
            apiDataStatus = RequestStatus.Idle, apiUpdateStatus = RequestStatus.Idle, reviewStatus = RequestStatus.Idle) }
        operationJob = viewModelScope.launch { loadCheckin(current, segmentId) }
    }

    fun getApiData(ticketId: Long): Boolean {
        val current = access ?: return false
        if (operationJob?.isActive == true || _uiState.value.flightTickets.none { it.id == ticketId }) return false
        _uiState.update { it.copy(apiDataStatus = RequestStatus.Loading, apiUpdateStatus = RequestStatus.Idle) }
        operationJob = viewModelScope.launch {
            val result = request(onError = {}) { reservationRepository.getApiData(current, ticketId) }
            if (access == current) _uiState.update { it.copy(apiDataStatus = result) }
        }
        return true
    }

    fun updateApiData(ticketId: Long, data: ApiDataRequest) {
        val current = access ?: return
        val state = _uiState.value
        val original = state.apiData ?: return
        val flight = state.selectedFlight ?: return
        val ticket = state.flightTickets.firstOrNull { it.id == ticketId } ?: return
        val now = Instant.now()
        if (operationJob?.isActive == true || !original.editable || original.ticketId != ticketId ||
            !state.canEditApiData(ticket, now) || !isValidApiData(data, original, flight, now)) return
        _uiState.update { it.copy(apiUpdateStatus = RequestStatus.Loading) }
        operationJob = viewModelScope.launch {
            val result = request(onError = {}) { reservationRepository.updateApiData(current, ticketId, data) }
            if (access != current) return@launch
            _uiState.update {
                it.copy(apiUpdateStatus = result, apiDataStatus = if (result is RequestStatus.Success) result else it.apiDataStatus,
                    reviewStatus = RequestStatus.Idle)
            }
            if (result is RequestStatus.Success) notifySnackbar(R.string.reservation_data_saved, StatusSnackbarType.SUCCESS)
        }
    }

    fun reviewCheckin(): Boolean {
        val current = access ?: return false
        val state = _uiState.value.copy(now = Instant.now())
        if (operationJob?.isActive == true || !state.canCheckIn) return false
        _uiState.update { it.copy(reviewStatus = RequestStatus.Loading) }
        operationJob = viewModelScope.launch {
            val result = request(onError = {}) {
                coroutineScope {
                    state.flightTickets.map { ticket -> async { reservationRepository.getApiData(current, ticket.id) } }.awaitAll()
                }
            }
            if (access == current) _uiState.update { it.copy(reviewStatus = result, now = Instant.now()) }
        }
        return true
    }

    fun checkIn() {
        val current = access ?: return
        val state = _uiState.value.copy(now = Instant.now())
        val flight = state.selectedFlight ?: return
        if (operationJob?.isActive == true || !state.canConfirmCheckin) return
        _uiState.update { it.copy(checkinStatus = RequestStatus.Loading, now = state.now) }
        operationJob = viewModelScope.launch {
            val latest = request(onError = {}) { reservationRepository.getCheckin(current, flight.id) }
            val fresh = latest.dataOrNull()
            if (access != current) return@launch
            if (fresh == null || !fresh.available || !Instant.now().isBefore(fresh.closesAtUtc.toInstant()) ||
                Instant.now().isBefore(fresh.opensAtUtc.toInstant())) {
                _uiState.update { it.copy(checkinStatus = latest, now = Instant.now()) }
                if (fresh?.completed == true) loadDetail(current)
                return@launch
            }
            val result = request(onError = {}) { reservationRepository.checkIn(current, flight.id) }
            _uiState.update { it.copy(checkinStatus = result, now = Instant.now()) }
            if (result.dataOrNull()?.completed == true) {
                notifySnackbar(R.string.reservation_checkin_done, StatusSnackbarType.SUCCESS)
                loadDetail(current)
            }
        }
    }

    fun cancelReservation() {
        val current = access ?: return
        if (operationJob?.isActive == true || !_uiState.value.copy(now = Instant.now()).cancellable) return
        _uiState.update { it.copy(cancellationStatus = RequestStatus.Loading) }
        operationJob = viewModelScope.launch {
            val result = request(onError = {}) { reservationRepository.cancelReservation(current) }
            if (access != current) return@launch
            _uiState.update { it.copy(cancellationStatus = result) }
            if (result is RequestStatus.Success) {
                notifySnackbar(R.string.reservation_cancelled, StatusSnackbarType.SUCCESS)
                _uiState.update { state ->
                    val old = state.detail ?: return@update state
                    val cancelled = result.data
                    state.copy(detailStatus = RequestStatus.Success(old.copy(
                        reservation = old.reservation.copy(status = cancelled.status),
                        cancellable = false, refund = cancelled.refund
                    )), checkinStatus = RequestStatus.Idle, reviewStatus = RequestStatus.Idle, apiDataStatus = RequestStatus.Idle)
                }
                loadDetail(current)
            }
        }
    }

    fun removeReservation() {
        val id = openedId ?: return
        if (operationJob?.isActive == true || !_uiState.value.savedLocally) return
        _uiState.update { it.copy(removeStatus = RequestStatus.Loading) }
        operationJob = viewModelScope.launch {
            val result = request(onError = {}) { reservationRepository.removeReservation(id) }
            _uiState.update { it.copy(removeStatus = result, savedLocally = if (result is RequestStatus.Success) false else it.savedLocally) }
            if (result is RequestStatus.Success) notifySnackbar(R.string.reservation_removed, StatusSnackbarType.SUCCESS)
        }
    }

    private fun reset() {
        operationJob?.cancel()
        airportsJob?.cancel()
        operationJob = null
        airportsJob = null
        access = null
        openedId = null
        _uiState.value = ReservationDetailUiState()
    }
}
