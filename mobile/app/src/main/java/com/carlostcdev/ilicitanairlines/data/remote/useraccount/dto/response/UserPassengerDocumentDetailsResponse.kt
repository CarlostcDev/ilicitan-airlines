package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class UserPassengerDocumentDetailsResponse(
    val id: Long,
    val documentType: String,
    val documentNumber: String,
    val issuingCountry: String,
    val documentExpiryDate: String? = null
)