package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import kotlinx.serialization.Serializable

@Serializable
data class UserPassengerDocumentDetailsResponse(
    val id: Long,
    val documentType: DocumentType,
    val documentNumber: String,
    val issuingCountry: String,
    val documentExpiryDate: String? = null
)