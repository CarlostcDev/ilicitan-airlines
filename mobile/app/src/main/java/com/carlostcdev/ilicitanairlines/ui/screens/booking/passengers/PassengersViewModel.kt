package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository.UserAccountRepository
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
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

    fun initializePassengers(count: Int) {
        if (_uiState.value.forms.size == count) return
        documentJobs.values.forEach { it.cancel() }
        documentJobs.clear()
        _uiState.update {
            it.copy(forms = List(count) { PassengerFormState() })
        }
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

    fun onChangeGender(index: Int, gender: String) {
        _uiState.update { state ->
            state.copy(
                forms = state.forms.mapIndexed { position, form ->
                    if (position == index) form.copy(gender = gender)
                    else form
                }
            )
        }
    }

    fun clearPassenger(index: Int) {
        documentJobs.remove(index)?.cancel()
        updateForm(index) { PassengerFormState() }
    }

    fun onChangeBirthDate(index: Int, date: LocalDate?) {
        _uiState.update { state ->
            state.copy(
                forms = state.forms.mapIndexed { position, form ->
                    if (position == index) form.copy(birthDate = date)
                    else form
                }
            )
        }
    }

    fun onChangeNationality(index: Int, countryCode: String) {
        _uiState.update { state ->
            state.copy(
                forms = state.forms.mapIndexed { position, form ->
                    if (position == index) form.copy(nationalityCountry = countryCode)
                    else form
                }
            )
        }
    }

    private fun updateForm(index: Int, transform: (PassengerFormState) -> PassengerFormState) {
        _uiState.update { state ->
            state.copy(
                forms = state.forms.mapIndexed { position, form ->
                    if (position == index) transform(form)
                    else form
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
}