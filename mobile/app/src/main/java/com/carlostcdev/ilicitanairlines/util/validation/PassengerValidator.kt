package com.carlostcdev.ilicitanairlines.util.validation

import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.PassengerType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerFormErrors
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerFormState
import java.time.LocalDate
import java.util.Locale

object PassengerValidator {
    private val countries = Locale.getISOCountries().toSet()

    fun validate(
        form: PassengerFormState,
        passengerType: PassengerType,
        travelStartDate: LocalDate,
        travelEndDate: LocalDate,
        accountEmail: String? = null,
        requireEmail: Boolean = true
    ): PassengerFormErrors {
        val firstName = form.firstName.text.toString().trim()
        val lastName = form.lastName.text.toString().trim()
        val email = accountEmail ?: form.email.text.toString().trim()
        val document = form.document
        val documentNumber = document.documentNumber.text.toString().trim()

        return PassengerFormErrors(
            firstName = AuthValidator.validateFirstName(firstName),
            lastName = AuthValidator.validateLastName(lastName),
            email = if (requireEmail) AuthValidator.validateEmail(email) else null,
            birthDate = validateBirthDate(form.birthDate, passengerType, travelStartDate),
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

    fun validateAll(
        forms: List<PassengerFormState>,
        passengerTypes: List<PassengerType>,
        travelStartDate: LocalDate,
        travelEndDate: LocalDate,
        accountEmail: String? = null
    ): List<PassengerFormErrors> {
        require(forms.size == passengerTypes.size)

        val documentKeys = forms.map {
            Triple(
                it.document.issuingCountry,
                it.document.documentType,
                it.document.documentNumber.text.toString().trim().uppercase(Locale.ROOT)
            )
        }
        val documentCounts = documentKeys.groupingBy { it }.eachCount()

        return forms.mapIndexed { index, form ->
            val errors = validate(
                form = form,
                passengerType = passengerTypes[index],
                travelStartDate = travelStartDate,
                travelEndDate = travelEndDate,
                accountEmail = if (index == 0) accountEmail else null,
                requireEmail = index == 0
            )
            val duplicated = documentCounts.getValue(documentKeys[index]) > 1

            if (duplicated && errors.documentNumber == null && errors.documentType == null && errors.issuingCountry == null) {
                errors.copy(documentNumber = R.string.error_document_duplicated)
            } else errors
        }
    }

    fun validateBirthDate(birthDate: LocalDate?, passengerType: PassengerType, travelStartDate: LocalDate): Int? = when {
        birthDate == null -> R.string.error_birth_date_required
        birthDate.isAfter(LocalDate.now()) -> R.string.error_birth_date_invalid
        !passengerType.matchesAge(birthDate, travelStartDate) -> R.string.error_passenger_age_category
        else -> null
    }
}