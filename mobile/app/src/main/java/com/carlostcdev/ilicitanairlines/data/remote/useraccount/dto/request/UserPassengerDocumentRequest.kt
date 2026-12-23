package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request

import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class UserPassengerDocumentRequest(
    val documentType: DocumentType,
    val documentNumber: String,
    val issuingCountry: String,
    @Serializable(with = LocalDateSerializer::class)
    val documentExpiryDate: LocalDate? = null
)