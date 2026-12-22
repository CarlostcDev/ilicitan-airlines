package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class UserPassengerDocumentResponse(
    val id: Long,
    val documentType: String,
    val maskedDocumentNumber: String,
    val issuingCountry: String,
    val documentExpiryDate: String? = null
)