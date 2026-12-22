package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.text.input.TextFieldState
import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import java.time.LocalDate

data class PassengerDocumentFormState(
    val documentType: DocumentType? = null,
    val documentNumber: TextFieldState = TextFieldState(),
    val issuingCountry: String? = null,
    val documentExpiryDate: LocalDate? = null
)