package com.carlostcdev.ilicitanairlines.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.BirthDatePicker
import com.carlostcdev.ilicitanairlines.ui.components.CountryPicker
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.TextField
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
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
    onChangeGender: (String) -> Unit,
    onChangeBirthDate: (LocalDate) -> Unit,
    onChangeNationality: (String) -> Unit,
    onClear: () -> Unit,
    documentContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }

    val genders = mapOf(
        "MALE" to stringResource(R.string.gender_male),
        "FEMALE" to stringResource(R.string.gender_female),
        "UNSPECIFIED" to stringResource(R.string.gender_unspecified)
    )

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
            Box {
                AppButton(
                    label = stringResource(R.string.select_saved_passenger),
                    buttonType = AppButtonType.SECONDARY,
                    onClick = { expanded = true }
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    savedPassengers.forEach { passenger ->
                        DropdownMenuItem(
                            text = { Text("${passenger.firstName} ${passenger.lastName}") },
                            onClick = {
                                expanded = false
                                onSelectPassenger(passenger)
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.clear_passenger_form)) },
                        onClick = {
                            expanded = false
                            onClear()
                        }
                    )
                }
            }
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
        Box {
            AppButton(
                label = "${stringResource(R.string.gender)}: ${genders[state.gender].orEmpty()}",
                buttonType = AppButtonType.SECONDARY,
                onClick = { genderExpanded = true }
            )
            DropdownMenu(
                expanded = genderExpanded,
                onDismissRequest = { genderExpanded = false }
            ) {
                genders.forEach { [gender, label] ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            genderExpanded = false
                            onChangeGender(gender)
                        }
                    )
                }
            }
        }
        Separator()
        documentContent()
    }
}