package com.carlostcdev.ilicitanairlines.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.local.session.StoredSession
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerDocumentRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentDetailsResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository.UserAccountRepository
import com.carlostcdev.ilicitanairlines.ui.enums.StatusSnackbarType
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
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: UserAccountRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    private var operation: Job? = null

    private val sessionId: String?
        get() = (sessionManager.session.value as? StoredSession.Authenticated)?.sessionId

    init {
        viewModelScope.launch {
            sessionManager.session.map { it?.sessionKey }.distinctUntilChanged().collect {
                operation?.cancel()
                operation = null
                _uiState.value = ProfileUiState()
                loadPassengers()
            }
        }
    }

    private fun execute(action: suspend (String) -> Unit) {
        val session = sessionId ?: return
        if (_uiState.value.isLoading) return

        _uiState.update { it.copy(isLoading = true) }

        operation = viewModelScope.launch {
            try {
                action(session)
            } finally {
                if (sessionId == session) {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    private suspend fun refreshPassengers(session: String) {
        val result = request { repository.getPassengers(session) }

        if (sessionId == session) {
            _uiState.update { it.copy(passengersStatus = result) }
        }
    }

    private suspend fun refreshDocuments(passengerId: Long, session: String) {
        val result = request { repository.getDocuments(passengerId, session) }

        if (sessionId == session) {
            _uiState.update { it.copy(documentsStatus = result) }
        }
    }

    fun loadPassengers() = execute { session ->
        refreshPassengers(session)
    }

    fun loadDocuments(passengerId: Long) = execute { session ->
        _uiState.update { it.copy(documentsStatus = RequestStatus.Loading) }
        refreshDocuments(passengerId, session)
    }

    fun savePassenger(id: Long?, data: UserPassengerRequest, onSuccess: () -> Unit) = execute { session ->
        val result = request {
            if (id == null) repository.createPassenger(data, session)
            else repository.updatePassenger(id, data, session)
        }

        if (result is RequestStatus.Success && sessionId == session) {
            refreshPassengers(session)
            notifySnackbar(R.string.profile_saved, StatusSnackbarType.SUCCESS)
            onSuccess()
        }
    }

    fun deletePassenger(id: Long) = execute { session ->
        val result = request { repository.deletePassenger(id, session) }

        if (result is RequestStatus.Success && sessionId == session) {
            refreshPassengers(session)
            notifySnackbar(R.string.profile_deleted, StatusSnackbarType.SUCCESS)
        }
    }

    fun loadDocument(passengerId: Long, documentId: Long, onSuccess: (UserPassengerDocumentDetailsResponse) -> Unit) = execute { session ->
        val result = request { repository.getDocument(passengerId, documentId, session) }

        if (result is RequestStatus.Success && sessionId == session) {
            onSuccess(result.data)
        }
    }

    fun saveDocument(passengerId: Long, documentId: Long?, data: UserPassengerDocumentRequest, onSuccess: () -> Unit) = execute { session ->
        val result = request {
            if (documentId == null) repository.createDocument(passengerId, data, session)
            else repository.updateDocument(passengerId, documentId, data, session)
        }

        if (result is RequestStatus.Success && sessionId == session) {
            refreshDocuments(passengerId, session)
            notifySnackbar(R.string.profile_saved, StatusSnackbarType.SUCCESS)
            onSuccess()
        }
    }

    fun deleteDocument(passengerId: Long, documentId: Long) = execute { session ->
        val result = request { repository.deleteDocument(passengerId, documentId, session) }

        if (result is RequestStatus.Success && sessionId == session) {
            refreshDocuments(passengerId, session)
            notifySnackbar(R.string.profile_deleted, StatusSnackbarType.SUCCESS)
        }
    }
}