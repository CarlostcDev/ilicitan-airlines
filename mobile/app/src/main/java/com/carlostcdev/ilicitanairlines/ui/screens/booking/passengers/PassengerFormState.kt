package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.text.input.TextFieldState
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentResponse
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import com.carlostcdev.ilicitanairlines.ui.state.dataOrEmpty
import java.time.LocalDate

data class PassengerFormState(
    val savedPassengerId: Long? = null,
    val firstName: TextFieldState = TextFieldState(),
    val lastName: TextFieldState = TextFieldState(),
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