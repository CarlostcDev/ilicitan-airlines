package com.carlostcdev.ilicitanairlines.util.validation

import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerFormErrors
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerFormState
import java.time.LocalDate
import java.util.Locale

object PassengerValidator {
    private val countries = Locale.getISOCountries().toSet()

    fun validate(form: PassengerFormState, travelEndDate: LocalDate): PassengerFormErrors {
        val firstName = form.firstName.text.toString().trim()
        val lastName = form.lastName.text.toString().trim()
        val document = form.document
        val documentNumber = document.documentNumber.text.toString().trim()

        return PassengerFormErrors(
            firstName = if (firstName.length > 50) R.string.error_first_name_invalid else AuthValidator.validateFirstName(firstName),
            lastName = if (lastName.length > 100) R.string.error_last_name_invalid else AuthValidator.validateLastName(lastName),
            birthDate = when {
                form.birthDate == null -> R.string.error_birth_date_required
                form.birthDate.isAfter(LocalDate.now()) -> R.string.error_birth_date_invalid
                else -> null
            },
            nationalityCountry = if (form.nationalityCountry !in countries) R.string.error_nationality_required else null,
            gender = if (form.gender == null) R.string.error_gender_invalid else null,
            documentType = if (document.documentType == null) R.string.error_document_type_required else null,
            documentNumber = when {
                documentNumber.isBlank() -> R.string.error_document_number_required
                documentNumber.length > 50 -> R.string.error_document_number_invalid
                else -> null
            },
            issuingCountry = if (document.issuingCountry !in countries) R.string.error_issuing_country_required else null,
            documentExpiryDate = when {
                document.documentExpiryDate == null -> R.string.error_document_expiry_required
                document.documentExpiryDate.isBefore(travelEndDate) -> R.string.error_document_expired
                else -> null
            }
        )
    }

    fun validateAll(forms: List<PassengerFormState>, travelEndDate: LocalDate): List<PassengerFormErrors> {
        val documentKeys = forms.map {
            Triple(
                it.document.issuingCountry,
                it.document.documentType,
                it.document.documentNumber.text.toString().trim().uppercase(Locale.ROOT)
            )
        }
        val documentCounts = documentKeys.groupingBy { it }.eachCount()

        return forms.mapIndexed { index, form ->
            val errors = validate(form, travelEndDate)
            val duplicated = documentCounts.getValue(documentKeys[index]) > 1

            if (duplicated && errors.documentNumber == null && errors.documentType == null && errors.issuingCountry == null) {
                errors.copy(documentNumber = R.string.error_document_duplicated)
            } else errors
        }
    }
}