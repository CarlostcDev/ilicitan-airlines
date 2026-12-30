package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.local.session.StoredSession
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository.UserAccountRepository
import com.carlostcdev.ilicitanairlines.model.BookingPassenger
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.model.enums.PassengerType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.request
import com.carlostcdev.ilicitanairlines.util.validation.PassengerValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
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

    private var observedSessionKey = sessionManager.session.value?.sessionKey
    private var accountEmail: String? = null

    init {
        viewModelScope.launch {
            sessionManager.session
                .map { it?.sessionKey }
                .distinctUntilChanged()
                .collect { key ->
                    if (observedSessionKey != key) {
                        val clearForms = observedSessionKey != null
                        observedSessionKey = key
                        accountEmail = null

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

                    if (currentSessionId != null) loadPassengers(true)
                }
        }
    }

    private fun activeSessionId(): String? =
        currentSessionId?.takeIf { it == observedSessionKey }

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
                userAccountRepository.getPassengers(sessionId)
            }
            if (sessionId == currentSessionId) {
                _uiState.update { it.copy(savedPassengersStatus = result) }
            }
        }
    }

    fun initializePassengers(count: Int, confirmedPassengers: List<BookingPassenger> = emptyList(), email: String? = null) {
        accountEmail = email

        if (_uiState.value.forms.size == count) {
            _uiState.update { state ->
                state.copy(
                    forms = state.forms.mapIndexed { index, form ->
                        when {
                            index == 0 && email != null && form.email.text.toString() != email ->
                                form.copy(email = TextFieldState(email))

                            index != 0 && form.email.text.isNotEmpty() ->
                                form.copy(email = TextFieldState())

                            else -> form
                        }
                    }
                )
            }
            return
        }

        cancelDocumentJobs()

        val forms = if (confirmedPassengers.size == count) {
            confirmedPassengers.mapIndexed { index, passenger ->
                PassengerFormState(
                    firstName = TextFieldState(passenger.firstName),
                    lastName = TextFieldState(passenger.lastName),
                    email = TextFieldState(
                        if (index == 0) email ?: passenger.email.orEmpty() else ""
                    ),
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
            List(count) { index ->
                PassengerFormState(
                    email = TextFieldState(if (index == 0) email.orEmpty() else "")
                )
            }
        }

        _uiState.update { it.copy(forms = forms) }
    }

    fun selectSavedPassenger(index: Int, passenger: UserPassengerResponse, passengerType: PassengerType, travelStartDate: LocalDate) {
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
                email = it.email,
                gender = savedPassenger.gender,
                birthDate = savedPassenger.birthDate,
                nationalityCountry = savedPassenger.nationalityCountry,
                errors = PassengerFormErrors(
                    birthDate = PassengerValidator.validateBirthDate(savedPassenger.birthDate, passengerType, travelStartDate)
                )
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

        updateForm(index) {
            PassengerFormState(
                email = TextFieldState(if (index == 0) accountEmail.orEmpty() else "")
            )
        }
    }

    fun onChangeBirthDate(index: Int, date: LocalDate?, passengerType: PassengerType, travelStartDate: LocalDate) {
        updateForm(index) {
            it.copy(
                birthDate = date,
                errors = it.errors.copy(
                    birthDate = PassengerValidator.validateBirthDate(date, passengerType, travelStartDate)
                )
            )
        }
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
                userAccountRepository.getDocuments(passengerId, sessionId)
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
                val document = userAccountRepository.getDocument(passengerId, documentId, sessionId)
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
                } else if (result is RequestStatus.Error) {
                    it.copy(documentDetailsStatus = result)
                } else it
            }
        }
    }

    fun onChangeDocument(index: Int, document: PassengerDocumentFormState) {
        updateForm(index) {
            if (it.documentDetailsStatus == RequestStatus.Loading) it
            else it.copy(document = document, savedDocumentId = null, errors = it.errors.copy(
                documentType = null, documentNumber = null, issuingCountry = null, documentExpiryDate = null
            ))
        }
    }

    fun confirmPassengers(
        passengerTypes: List<PassengerType>,
        travelStartDate: LocalDate,
        travelEndDate: LocalDate
    ): List<BookingPassenger>? {
        if (sessionManager.session.value?.sessionKey != observedSessionKey) return null

        val forms = _uiState.value.forms

        if (forms.size != passengerTypes.size || forms.isEmpty()) return null
        if (forms.any { it.documentDetailsStatus == RequestStatus.Loading }) return null

        val errors = PassengerValidator.validateAll(
            forms,
            passengerTypes,
            travelStartDate,
            travelEndDate,
            accountEmail
        )

        val validatedForms = forms.zip(errors) { form, error ->
            form.copy(errors = error)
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
                documentExpiryDate = requireNotNull(form.document.documentExpiryDate),
                email = if (index == 0) accountEmail ?: form.email.text.toString().trim() else null
            )
        }
    }
}