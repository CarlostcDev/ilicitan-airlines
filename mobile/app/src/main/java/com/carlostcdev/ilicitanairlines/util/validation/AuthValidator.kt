package com.carlostcdev.ilicitanairlines.util.validation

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

    @StringRes
    fun validateVerificationCode(code: String): Int? = when {
        !code.matches(Regex("[0-9]{6}")) -> R.string.error_verification_code_invalid
        else -> null
    }

    @StringRes
    fun validateRegistrationPassword(password: String): Int? = when {
        password.isEmpty() -> R.string.error_password_required
        password.length !in 15..128 -> R.string.error_registration_password_length
        else -> null
    }
}