package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.dataOrEmpty
import java.time.LocalDate

data class PassengersUiState(
    val savedPassengersStatus: RequestStatus<List<UserPassengerResponse>> = RequestStatus.Idle,
    val forms: List<PassengerFormState> = emptyList()
) {
    val savedPassengers: List<UserPassengerResponse> get() = savedPassengersStatus.dataOrEmpty()
}

data class PassengerFormState(
    val savedPassengerId: Long? = null,
    val firstName: TextFieldState = TextFieldState(),
    val lastName: TextFieldState = TextFieldState(),
    val email: TextFieldState = TextFieldState(),
    val birthDate: LocalDate? = null,
    val gender: Gender? = null,
    val nationalityCountry: String? = null,
    val document: PassengerDocumentFormState = PassengerDocumentFormState(),
    val savedDocumentId: Long? = null,
    val savedDocumentsStatus: RequestStatus<List<UserPassengerDocumentResponse>> = RequestStatus.Idle,
    val documentDetailsStatus: RequestStatus<Unit> = RequestStatus.Idle,
    val errors: PassengerFormErrors = PassengerFormErrors()
) {
    val savedDocuments: List<UserPassengerDocumentResponse> get() = savedDocumentsStatus.dataOrEmpty()
    val selectedSavedDocument: UserPassengerDocumentResponse? get() = savedDocuments.firstOrNull { it.id == savedDocumentId }
}

data class PassengerFormErrors(
    @param:StringRes val firstName: Int? = null,
    @param:StringRes val lastName: Int? = null,
    @param:StringRes val email: Int? = null,
    @param:StringRes val birthDate: Int? = null,
    @param:StringRes val nationalityCountry: Int? = null,
    @param:StringRes val gender: Int? = null,
    @param:StringRes val documentType: Int? = null,
    @param:StringRes val documentNumber: Int? = null,
    @param:StringRes val issuingCountry: Int? = null,
    @param:StringRes val documentExpiryDate: Int? = null
) {
    val isValid: Boolean get() = listOf(
        firstName, lastName, email, birthDate, nationalityCountry, gender,
        documentType, documentNumber, issuingCountry, documentExpiryDate
    ).all { it == null }
}

data class PassengerDocumentFormState(
    val documentType: DocumentType? = null,
    val documentNumber: TextFieldState = TextFieldState(),
    val issuingCountry: String? = null,
    val documentExpiryDate: LocalDate? = null
)