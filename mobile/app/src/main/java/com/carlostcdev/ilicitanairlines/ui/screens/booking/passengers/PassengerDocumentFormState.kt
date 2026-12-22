package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.text.input.TextFieldState
import java.time.LocalDate

data class PassengerDocumentFormState(
    val documentType: String? = null,
    val documentNumber: TextFieldState = TextFieldState(),
    val issuingCountry: String? = null,
    val documentExpiryDate: LocalDate? = null
)