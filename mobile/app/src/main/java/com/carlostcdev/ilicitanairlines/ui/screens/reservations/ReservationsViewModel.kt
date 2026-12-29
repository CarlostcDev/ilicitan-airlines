package com.carlostcdev.ilicitanairlines.ui.screens.reservations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.local.session.StoredSession
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ReservationAccessRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.repository.ReservationAccess
import com.carlostcdev.ilicitanairlines.data.remote.reservation.repository.ReservationRepository
import com.carlostcdev.ilicitanairlines.ui.enums.StatusSnackbarType
import com.carlostcdev.ilicitanairlines.util.state.RequestErrorType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.notifySnackbar
import com.carlostcdev.ilicitanairlines.util.state.request
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ReservationsViewModel @Inject constructor(
    private val reservationRepository: ReservationRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReservationsUiState())
    val uiState = _uiState.asStateFlow()

    private var accountJob: Job? = null
    private var savedJob: Job? = null
    private var mutationJob: Job? = null
    private var sessionKey: String? = null

    init {
        viewModelScope.launch {
            sessionManager.session.map { it?.sessionKey }.distinctUntilChanged().collect {
                accountJob?.cancel()
                savedJob?.cancel()
                mutationJob?.cancel()
                _uiState.value = ReservationsUiState()
                sessionKey = it
                if (it != null) refresh()
            }
        }
    }

    fun refresh(page: Int = 0, size: Int = 20) {
        loadAccountReservations(page, size)
        loadSavedReservations()
    }

    fun loadAccountReservations(page: Int = 0, size: Int = 20) {
        val session = sessionManager.session.value as? StoredSession.Authenticated ?: return
        if (session.sessionKey != sessionKey || page < 0 || size !in 1..100) return
        accountJob?.cancel()
        _uiState.update { it.copy(accountReservationsStatus = RequestStatus.Loading) }

        accountJob = viewModelScope.launch {
            val result = request { reservationRepository.getReservations(session.sessionId, page, size) }
            if (sessionManager.session.value?.sessionKey == session.sessionKey) {
                _uiState.update { it.copy(accountReservationsStatus = result) }
            }
        }
    }

    fun loadSavedReservations() {
        val key = sessionKey ?: return
        savedJob?.cancel()
        _uiState.update { it.copy(savedReservationsStatus = RequestStatus.Loading, savedReservationDetails = emptyMap()) }
        savedJob = viewModelScope.launch {
            val result = request { reservationRepository.getSavedReservations() }
            if (sessionManager.session.value?.sessionKey != key) return@launch
            _uiState.update { it.copy(savedReservationsStatus = result) }

            result.dataOrNull().orEmpty().forEach { reservation ->
                _uiState.update { it.copy(savedReservationDetails = it.savedReservationDetails + (reservation.reservationId to RequestStatus.Loading)) }
                val detail = request(onError = {}) {
                    reservationRepository.getReservation(ReservationAccess.Saved(reservation)).reservation
                }
                if (sessionManager.session.value?.sessionKey != key) return@launch
                _uiState.update { it.copy(savedReservationDetails = it.savedReservationDetails + (reservation.reservationId to detail)) }
            }
        }
    }

    fun addReservation(bookingReference: String, passengerName: String) {
        val key = sessionKey ?: return
        if (mutationJob?.isActive == true) return
        val reference = bookingReference.trim().uppercase(Locale.ROOT)
        val name = passengerName.trim()
        if (!reference.matches(Regex("[A-Z0-9]{6}")) || name.length !in 3..160 ||
            name.split(',').let { it.size != 2 || it.any(String::isBlank) }
        ) {
            _uiState.update { it.copy(addReservationStatus = RequestStatus.Error(RequestErrorType.INVALID_REQUEST)) }
            return
        }
        savedJob?.cancel()
        _uiState.update { it.copy(addReservationStatus = RequestStatus.Loading) }
        mutationJob = viewModelScope.launch {
            val result = request { reservationRepository.addReservation(ReservationAccessRequest(reference, name)) }
            if (sessionManager.session.value?.sessionKey == key) {
                _uiState.update { it.copy(addReservationStatus = result) }
                if (result is RequestStatus.Success) {
                    notifySnackbar(R.string.reservation_added, StatusSnackbarType.SUCCESS)
                }
                loadSavedReservations()
            }
        }
    }

    fun removeReservation(reservationId: Long) {
        val key = sessionKey ?: return
        if (mutationJob?.isActive == true) return
        savedJob?.cancel()
        _uiState.update { it.copy(removeReservationStatus = RequestStatus.Loading) }
        mutationJob = viewModelScope.launch {
            val result = request { reservationRepository.removeReservation(reservationId) }
            if (sessionManager.session.value?.sessionKey == key) {
                _uiState.update { it.copy(removeReservationStatus = result) }
                loadSavedReservations()
            }
        }
    }

    fun getAccess(reservationId: Long): ReservationAccess? {
        val session = sessionManager.session.value
        if (session?.sessionKey != sessionKey) return null
        val saved = _uiState.value.savedReservations.firstOrNull { it.reservationId == reservationId }
        return when {
            session is StoredSession.Authenticated && _uiState.value.accountReservations.any { it.id == reservationId } ->
                ReservationAccess.Account(reservationId, session.sessionId)
            saved != null -> ReservationAccess.Saved(saved)
            else -> null
        }
    }

    fun onChangeTab(reservationTabType: ReservationTabType) {
        _uiState.update { state ->
            state.copy(selectedTab = reservationTabType)
        }
    }

    fun resetAddReservationStatus() {
        _uiState.update {
            if (it.addReservationStatus is RequestStatus.Loading) it
            else it.copy(addReservationStatus = RequestStatus.Idle)
        }
    }
}
