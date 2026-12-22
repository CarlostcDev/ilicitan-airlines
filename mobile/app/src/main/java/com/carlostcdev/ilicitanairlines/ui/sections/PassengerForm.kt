package com.carlostcdev.ilicitanairlines.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.ui.components.AppSelector
import com.carlostcdev.ilicitanairlines.ui.components.AppTextButton
import com.carlostcdev.ilicitanairlines.ui.components.BirthDatePicker
import com.carlostcdev.ilicitanairlines.ui.components.CountryPicker
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.TextField
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerFormState
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.time.LocalDate

@Composable
fun PassengerForm(
    index: Int,
    state: PassengerFormState,
    savedPassengers: List<UserPassengerResponse>,
    onSelectPassenger: (UserPassengerResponse) -> Unit,
    onChangeGender: (Gender) -> Unit,
    onChangeBirthDate: (LocalDate) -> Unit,
    onChangeNationality: (String) -> Unit,
    onClear: () -> Unit,
    documentContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        Text(
            text = stringResource(R.string.passenger_number, index + 1),
            fontSize = AppTextSizes.t20,
            fontWeight = FontWeight.SemiBold
        )

        if (savedPassengers.isNotEmpty() || state.savedPassengerId != null) {
            AppSelector(
                title = stringResource(R.string.select_saved_passenger),
                options = savedPassengers,
                selectedOption = savedPassengers.firstOrNull { it.id == state.savedPassengerId },
                optionLabel = { "${it.firstName} ${it.lastName}" },
                onOptionSelected = onSelectPassenger,
                footer = { onDismiss ->
                    AppTextButton(
                        text = stringResource(R.string.clear_passenger_form),
                        color = Palette.error,
                        fontSize = AppTextSizes.t14,
                        onClick = {
                            onClear()
                            onDismiss()
                        }
                    )
                }
            )
        }

        TextField(
            state = state.firstName,
            title = stringResource(R.string.first_name),
            placeholder = stringResource(R.string.first_name),
            errorMsg = state.errors.firstName?.let { stringResource(it) }.orEmpty()
        )

        TextField(
            state = state.lastName,
            title = stringResource(R.string.last_name),
            placeholder = stringResource(R.string.last_name),
            errorMsg = state.errors.lastName?.let { stringResource(it) }.orEmpty()
        )

        BirthDatePicker(
            date = state.birthDate,
            onDateSelected = onChangeBirthDate,
            errorMsg = state.errors.birthDate?.let { stringResource(it) }.orEmpty()
        )

        CountryPicker(
            countryCode = state.nationalityCountry,
            onCountrySelected = onChangeNationality
        )

        state.errors.nationalityCountry?.let {
            Text(
                text = stringResource(it),
                color = Palette.error
            )
        }

        AppSelector(
            title = stringResource(R.string.gender),
            options = Gender.entries,
            selectedOption = state.gender,
            optionLabel = {
                stringResource(
                    when (it) {
                        Gender.MALE -> R.string.gender_male
                        Gender.FEMALE -> R.string.gender_female
                        Gender.UNSPECIFIED -> R.string.gender_unspecified
                    }
                )
            },
            onOptionSelected = onChangeGender
        )

        Separator()
        documentContent()
    }
}