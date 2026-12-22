package com.carlostcdev.ilicitanairlines.model.enums

import kotlinx.serialization.Serializable

@Serializable
enum class DocumentType {
    PASSPORT,
    ID_CARD,
    OTHER
}