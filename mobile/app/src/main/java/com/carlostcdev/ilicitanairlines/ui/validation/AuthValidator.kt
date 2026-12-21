package com.carlostcdev.ilicitanairlines.ui.validation

import android.util.Patterns
import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R

object AuthValidator {
    @StringRes
    fun validateEmail(email: String): Int? = when {
        email.isBlank() -> R.string.error_email_required
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> R.string.error_email_invalid
        else -> null
    }

    @StringRes
    fun validatePassword(password: String): Int? = when {
        password.isEmpty() -> R.string.error_password_required
        else -> null
    }
}