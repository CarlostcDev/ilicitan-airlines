package com.carlostcdev.ilicitanairlines.model.enums

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R
import kotlinx.serialization.Serializable

@Serializable
enum class DocumentType(@StringRes val documentName: Int) {
    PASSPORT(R.string.passport),
    ID_CARD(R.string.id_card),
    OTHER(R.string.other_document)
}