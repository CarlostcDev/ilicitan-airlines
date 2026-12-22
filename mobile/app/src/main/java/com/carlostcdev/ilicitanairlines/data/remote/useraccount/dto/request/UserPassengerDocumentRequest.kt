package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request

import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import kotlinx.serialization.Serializable

@Serializable
data class UserPassengerDocumentRequest(
    val documentType: DocumentType,
    val documentNumber: String,
    val issuingCountry: String,
    val documentExpiryDate: String? = null
)