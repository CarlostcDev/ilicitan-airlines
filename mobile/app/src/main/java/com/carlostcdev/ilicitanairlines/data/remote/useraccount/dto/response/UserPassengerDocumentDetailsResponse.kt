package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class UserPassengerDocumentDetailsResponse(
    val id: Long,
    val documentType: DocumentType,
    val documentNumber: String,
    val issuingCountry: String,
    @Serializable(with = LocalDateSerializer::class)
    val documentExpiryDate: LocalDate? = null
)