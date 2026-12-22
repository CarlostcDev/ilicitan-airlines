package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.local.session.StoredSession
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository.UserAccountRepository
import com.carlostcdev.ilicitanairlines.model.BookingPassenger
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import com.carlostcdev.ilicitanairlines.ui.validation.PassengerValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class PassengersViewModel @Inject constructor(
    private val userAccountRepository: UserAccountRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(PassengersUiState())
    val uiState = _uiState.asStateFlow()
    private val documentJobs = mutableMapOf<Int, Job>()

    private var loadPassengersJob: Job? = null

    private val currentSessionId: String?
        get() = (sessionManager.session.value as? StoredSession.Authenticated)?.sessionId

    private var observedSessionId = currentSessionId

    init {
        viewModelScope.launch {
            sessionManager.session
                .map { (it as? StoredSession.Authenticated)?.sessionId }
                .distinctUntilChanged()
                .collect { sessionId ->
                    if (observedSessionId != sessionId) {
                        val clearForms = observedSessionId != null
                        observedSessionId = sessionId

                        loadPassengersJob?.cancel()
                        cancelDocumentJobs()

                        _uiState.update {
                            it.copy(
                                savedPassengersStatus = RequestStatus.Idle,
                                forms = if (clearForms) {
                                    List(it.forms.size) { PassengerFormState() }
                                } else it.forms
                            )
                        }
                    }

                    if (sessionId != null) loadPassengers(true)
                }
        }
    }

    private fun activeSessionId(): String? =
        currentSessionId?.takeIf { it == observedSessionId }

    fun loadPassengers(isLogged: Boolean) {
        if (!isLogged) return
        val sessionId = activeSessionId() ?: return

        when (_uiState.value.savedPassengersStatus) {
            RequestStatus.Loading, is RequestStatus.Success -> return
            else -> Unit
        }

        loadPassengersJob?.cancel()
        _uiState.update { it.copy(savedPassengersStatus = RequestStatus.Loading) }

        loadPassengersJob = viewModelScope.launch {
            val result = request {
                userAccountRepository.getPassengers()
            }
            if (sessionId == currentSessionId) {
                _uiState.update { it.copy(savedPassengersStatus = result) }
            }
        }
    }

    fun initializePassengers(count: Int, confirmedPassengers: List<BookingPassenger> = emptyList()) {
        if (_uiState.value.forms.size == count) return

        cancelDocumentJobs()

        val forms = if (confirmedPassengers.size == count) {
            confirmedPassengers.map { passenger ->
                PassengerFormState(
                    firstName = TextFieldState(passenger.firstName),
                    lastName = TextFieldState(passenger.lastName),
                    birthDate = passenger.birthDate,
                    gender = passenger.gender,
                    nationalityCountry = passenger.nationalityCountry,
                    document = PassengerDocumentFormState(
                        documentType = passenger.documentType,
                        documentNumber = TextFieldState(passenger.documentNumber),
                        issuingCountry = passenger.issuingCountry,
                        documentExpiryDate = passenger.documentExpiryDate
                    )
                )
            }
        } else {
            List(count) { PassengerFormState() }
        }

        _uiState.update { it.copy(forms = forms) }
    }

    fun selectSavedPassenger(index: Int, passenger: UserPassengerResponse) {
        if (activeSessionId() == null) return

        val savedPassenger = _uiState.value.savedPassengers.firstOrNull {
            it.id == passenger.id
        } ?: return

        documentJobs.remove(index)?.cancel()
        updateForm(index) {
            PassengerFormState(
                savedPassengerId = savedPassenger.id,
                firstName = TextFieldState(savedPassenger.firstName),
                lastName = TextFieldState(savedPassenger.lastName),
                gender = savedPassenger.gender,
                birthDate = savedPassenger.birthDate,
                nationalityCountry = savedPassenger.nationalityCountry
            )
        }
        loadSavedDocuments(index)
    }

    fun onChangeGender(index: Int, gender: Gender) {
        updateForm(index) {
            it.copy(
                gender = gender,
                errors = it.errors.copy(gender = null)
            )
        }
    }

    fun clearPassenger(index: Int) {
        documentJobs.remove(index)?.cancel()
        updateForm(index) { PassengerFormState() }
    }

    fun onChangeBirthDate(index: Int, date: LocalDate?) {
        updateForm(index) { it.copy(birthDate = date) }
    }

    fun onChangeNationality(index: Int, countryCode: String) {
        updateForm(index) { it.copy(nationalityCountry = countryCode) }
    }

    private fun updateForm(index: Int, transform: (PassengerFormState) -> PassengerFormState) {
        _uiState.update { state ->
            val form = state.forms.getOrNull(index) ?: return@update state
            state.copy(
                forms = state.forms.toMutableList().apply {
                    this[index] = transform(form)
                }
            )
        }
    }

    private fun cancelDocumentJobs() {
        documentJobs.values.forEach { it.cancel() }
        documentJobs.clear()
    }

    fun loadSavedDocuments(index: Int) {
        val sessionId = activeSessionId() ?: return
        val passengerId = _uiState.value.forms.getOrNull(index)?.savedPassengerId ?: return

        documentJobs.remove(index)?.cancel()
        updateForm(index) {
            it.copy(
                savedDocumentsStatus = RequestStatus.Loading,
                documentDetailsStatus = RequestStatus.Idle
            )
        }

        documentJobs[index] = viewModelScope.launch {
            val result = request {
                userAccountRepository.getDocuments(passengerId)
            }
            if (sessionId != currentSessionId) return@launch

            updateForm(index) {
                if (it.savedPassengerId == passengerId) {
                    it.copy(savedDocumentsStatus = result)
                } else it
            }
        }
    }

    fun selectSavedDocument(index: Int, documentId: Long) {
        val sessionId = activeSessionId() ?: return
        val form = _uiState.value.forms.getOrNull(index) ?: return
        val passengerId = form.savedPassengerId ?: return

        if (form.savedDocuments.none { it.id == documentId }) return

        documentJobs.remove(index)?.cancel()
        updateForm(index) {
            it.copy(documentDetailsStatus = RequestStatus.Loading)
        }

        documentJobs[index] = viewModelScope.launch {
            val result = request {
                val document = userAccountRepository.getDocument(passengerId, documentId)
                PassengerDocumentFormState(
                    documentType = document.documentType,
                    documentNumber = TextFieldState(document.documentNumber),
                    issuingCountry = document.issuingCountry,
                    documentExpiryDate = document.documentExpiryDate
                )
            }
            if (sessionId != currentSessionId) return@launch

            updateForm(index) {
                if (it.savedPassengerId != passengerId) it
                else if (result is RequestStatus.Success) {
                    it.copy(
                        document = result.data,
                        savedDocumentId = documentId,
                        documentDetailsStatus = RequestStatus.Success(Unit)
                    )
                } else {
                    it.copy(documentDetailsStatus = RequestStatus.Error)
                }
            }
        }
    }

    fun onChangeDocument(index: Int, document: PassengerDocumentFormState) {
        updateForm(index) {
            if (it.documentDetailsStatus == RequestStatus.Loading) it
            else it.copy(document = document)
        }
    }

    fun confirmPassengers(expectedCount: Int, travelEndDate: LocalDate): List<BookingPassenger>? {
        if (currentSessionId != observedSessionId) return null

        val forms = _uiState.value.forms
        if (forms.size != expectedCount || forms.isEmpty()) return null
        if (forms.any { it.documentDetailsStatus == RequestStatus.Loading }) return null

        val documentKeys = forms.map {
            Triple(
                it.document.issuingCountry,
                it.document.documentType,
                it.document.documentNumber.text.toString().trim().uppercase(Locale.ROOT)
            )
        }

        val validatedForms = forms.mapIndexed { index, form ->
            val errors = PassengerValidator.validate(form, travelEndDate)
            val duplicated = documentKeys.count { it == documentKeys[index] } > 1

            form.copy(
                errors = if (duplicated && errors.documentNumber == null && errors.documentType == null && errors.issuingCountry == null) {
                    errors.copy(documentNumber = R.string.error_document_duplicated)
                } else errors
            )
        }

        _uiState.update { it.copy(forms = validatedForms) }

        if (validatedForms.any { !it.errors.isValid }) return null

        return validatedForms.mapIndexed { index, form ->
            BookingPassenger(
                passengerNumber = index + 1,
                firstName = form.firstName.text.toString().trim(),
                lastName = form.lastName.text.toString().trim(),
                birthDate = requireNotNull(form.birthDate),
                gender = requireNotNull(form.gender),
                nationalityCountry = requireNotNull(form.nationalityCountry),
                documentType = requireNotNull(form.document.documentType),
                documentNumber = form.document.documentNumber.text.toString().trim(),
                issuingCountry = requireNotNull(form.document.issuingCountry),
                documentExpiryDate = requireNotNull(form.document.documentExpiryDate)
            )
        }
    }

    private suspend fun <T> request(block: suspend () -> T): RequestStatus<T> {
        val result: RequestStatus<T> = try {
            RequestStatus.Success(block())
        } catch (_: IOException) {
            RequestStatus.Error
        } catch (_: HttpException) {
            RequestStatus.Error
        } catch (_: SerializationException) {
            RequestStatus.Error
        }
        currentCoroutineContext().ensureActive()
        return result
    }
}