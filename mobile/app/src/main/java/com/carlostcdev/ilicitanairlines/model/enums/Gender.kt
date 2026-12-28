package com.carlostcdev.ilicitanairlines.model.enums

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R
import kotlinx.serialization.Serializable

@Serializable
enum class Gender(@StringRes val genderName: Int) {
    MALE(R.string.gender_male),
    FEMALE(R.string.gender_female),
    UNSPECIFIED(R.string.gender_unspecified)
}