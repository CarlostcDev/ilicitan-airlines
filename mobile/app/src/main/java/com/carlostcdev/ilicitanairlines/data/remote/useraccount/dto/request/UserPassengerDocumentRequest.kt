package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class UserPassengerDocumentRequest(
    val documentType: String,
    val documentNumber: String,
    val issuingCountry: String,
    val documentExpiryDate: String? = null
)