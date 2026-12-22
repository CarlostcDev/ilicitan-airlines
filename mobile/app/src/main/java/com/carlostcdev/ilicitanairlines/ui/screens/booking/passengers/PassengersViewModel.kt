package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository.UserAccountRepository
import com.carlostcdev.ilicitanairlines.model.BookingPassenger
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import com.carlostcdev.ilicitanairlines.ui.validation.PassengerValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class PassengersViewModel @Inject constructor(
    private val userAccountRepository: UserAccountRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PassengersUiState())
    val uiState = _uiState.asStateFlow()
    private val documentJobs = mutableMapOf<Int, Job>()

    private var loadPassengersJob: Job? = null

    fun loadPassengers(isLogged: Boolean) {
        loadPassengersJob?.cancel()
        if (!isLogged) {
            _uiState.update { it.copy(savedPassengersStatus = RequestStatus.Idle) }
            return
        }
        _uiState.update { it.copy(savedPassengersStatus = RequestStatus.Loading) }
        loadPassengersJob = viewModelScope.launch {
            val result: RequestStatus<List<UserPassengerResponse>> = try {
                RequestStatus.Success(userAccountRepository.getPassengers())
            } catch (_: IOException) {
                RequestStatus.Error
            } catch (_: HttpException) {
                RequestStatus.Error
            } catch (_: SerializationException) {
                RequestStatus.Error
            }
            ensureActive()
            _uiState.update { it.copy(savedPassengersStatus = result) }
        }
    }

    fun initializePassengers(count: Int, confirmedPassengers: List<BookingPassenger> = emptyList()) {
        if (_uiState.value.forms.size == count) return

        documentJobs.values.forEach { it.cancel() }
        documentJobs.clear()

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
        documentJobs.remove(index)?.cancel()
        updateForm(index) {
            PassengerFormState(
                savedPassengerId = passenger.id,
                firstName = TextFieldState(passenger.firstName),
                lastName = TextFieldState(passenger.lastName),
                gender = passenger.gender,
                birthDate = passenger.birthDate?.let(LocalDate::parse),
                nationalityCountry = passenger.nationalityCountry
            )
        }
        loadSavedDocuments(index)
    }

    fun onChangeGender(index: Int, gender: Gender) {
        updateForm(index) { it.copy(gender = gender) }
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

    fun loadSavedDocuments(index: Int) {
        val passengerId = _uiState.value.forms.getOrNull(index)?.savedPassengerId ?: return
        documentJobs.remove(index)?.cancel()
        updateForm(index) {
            it.copy(
                savedDocumentsStatus = RequestStatus.Loading,
                documentDetailsStatus = RequestStatus.Idle
            )
        }
        documentJobs[index] = viewModelScope.launch {
            val result: RequestStatus<List<UserPassengerDocumentResponse>> = try {
                RequestStatus.Success(userAccountRepository.getDocuments(passengerId))
            } catch (_: IOException) {
                RequestStatus.Error
            } catch (_: HttpException) {
                RequestStatus.Error
            } catch (_: SerializationException) {
                RequestStatus.Error
            }
            ensureActive()
            updateForm(index) {
                if (it.savedPassengerId == passengerId) {
                    it.copy(savedDocumentsStatus = result)
                } else it
            }
        }
    }

    fun selectSavedDocument(index: Int, documentId: Long) {
        val form = _uiState.value.forms.getOrNull(index) ?: return
        val passengerId = form.savedPassengerId ?: return
        if (form.savedDocuments.none { it.id == documentId }) return
        documentJobs.remove(index)?.cancel()
        updateForm(index) {
            it.copy(documentDetailsStatus = RequestStatus.Loading)
        }
        documentJobs[index] = viewModelScope.launch {
            val result: RequestStatus<PassengerDocumentFormState> = try {
                val document = userAccountRepository.getDocument(passengerId, documentId)
                RequestStatus.Success(
                    PassengerDocumentFormState(
                        documentType = document.documentType,
                        documentNumber = TextFieldState(document.documentNumber),
                        issuingCountry = document.issuingCountry,
                        documentExpiryDate = document.documentExpiryDate?.let(LocalDate::parse)
                    )
                )
            } catch (_: IOException) {
                RequestStatus.Error
            } catch (_: HttpException) {
                RequestStatus.Error
            } catch (_: SerializationException) {
                RequestStatus.Error
            } catch (_: DateTimeParseException) {
                RequestStatus.Error
            }
            ensureActive()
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
                gender = form.gender,
                nationalityCountry = requireNotNull(form.nationalityCountry),
                documentType = requireNotNull(form.document.documentType),
                documentNumber = form.document.documentNumber.text.toString().trim(),
                issuingCountry = requireNotNull(form.document.issuingCountry),
                documentExpiryDate = requireNotNull(form.document.documentExpiryDate)
            )
        }
    }
}