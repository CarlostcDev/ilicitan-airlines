package com.carlostcdev.ilicitanairlines.ui.validation

import android.util.Patterns
import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R

object AuthValidator {
    @StringRes
    fun validateFirstName(firstName: String): Int? = when {
        firstName.isBlank() -> R.string.error_first_name_required
        !firstName.matches(Regex("[a-zA-Z]+(?: [a-zA-Z]+)*")) -> R.string.error_first_name_invalid
        else -> null
    }

    @StringRes
    fun validateLastName(lastName: String): Int? = when {
        lastName.isBlank() -> R.string.error_last_name_required
        !lastName.matches(Regex("[a-zA-Z]+(?: [a-zA-Z]+)*")) -> R.string.error_last_name_invalid
        else -> null
    }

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

    @StringRes
    fun validateAccept(accepted: Boolean): Int? = if (!accepted) R.string.error_accept_unchecked else null
}