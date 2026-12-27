package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.model.enums.PassengerType
import com.carlostcdev.ilicitanairlines.ui.components.AppSelector
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppTextButton
import com.carlostcdev.ilicitanairlines.ui.components.BirthDatePicker
import com.carlostcdev.ilicitanairlines.ui.components.CountryPicker
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerFormState
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.time.LocalDate

@Composable
fun PassengerForm(
    index: Int,
    state: PassengerFormState,
    passengerType: PassengerType,
    savedPassengers: List<UserPassengerResponse>,
    onSelectPassenger: (UserPassengerResponse) -> Unit,
    onChangeGender: (Gender) -> Unit,
    onChangeBirthDate: (LocalDate) -> Unit,
    onChangeNationality: (String) -> Unit,
    onClear: () -> Unit,
    documentContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.b10,
        color = Palette.white,
        shadowElevation = AppDimensions.shadow
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppDimensions.s56)
                    .background(Palette.primary)
                    .padding(horizontal = AppSpacing.p12),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_user),
                    contentDescription = null,
                    tint = Palette.white,
                    modifier = Modifier.size(AppDimensions.ic24)
                )

                Text(
                    text = stringResource(
                        R.string.comparation,
                        stringResource(R.string.passenger_number, index + 1),
                        when (passengerType) {
                            PassengerType.ADULT -> stringResource(R.string.adult)
                            PassengerType.MINOR -> stringResource(R.string.minor, PassengerType.MIN_ADULT_AGE)
                        }
                    ),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.white
                )
            }

            Column(
                modifier = Modifier.padding(AppSpacing.p12),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                if (savedPassengers.isNotEmpty() || state.savedPassengerId != null) {
                    AppSelector(
                        title = stringResource(R.string.select_saved_passenger),
                        options = savedPassengers,
                        selectedOption = savedPassengers.firstOrNull { it.id == state.savedPassengerId },
                        optionLabel = { "${it.firstName} ${it.lastName}" },
                        onOptionSelected = onSelectPassenger,
                        actionIcon = R.drawable.ic_user,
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

                Text(
                    text = stringResource(R.string.personal_data),
                    fontSize = AppTextSizes.t18,
                    fontWeight = FontWeight.SemiBold
                )

                AppTextField(
                    state = state.firstName,
                    title = stringResource(R.string.first_name),
                    placeholder = stringResource(R.string.first_name),
                    errorMsg = state.errors.firstName?.let { stringResource(it) }.orEmpty()
                )

                AppTextField(
                    state = state.lastName,
                    title = stringResource(R.string.last_name),
                    placeholder = stringResource(R.string.last_name),
                    errorMsg = state.errors.lastName?.let { stringResource(it) }.orEmpty()
                )

                AppTextField(
                    state = state.email,
                    title = stringResource(R.string.email_adress),
                    placeholder = stringResource(R.string.email_adress),
                    errorMsg = state.errors.email?.let { stringResource(it) }.orEmpty()
                )

                BirthDatePicker(
                    date = state.birthDate,
                    onDateSelected = onChangeBirthDate,
                    errorMsg = state.errors.birthDate?.let { stringResource(it) }.orEmpty()
                )

                CountryPicker(
                    countryCode = state.nationalityCountry,
                    onCountrySelected = onChangeNationality,
                    errorMsg = state.errors.nationalityCountry?.let { stringResource(it) }.orEmpty()
                )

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
                    onOptionSelected = onChangeGender,
                    errorMsg = state.errors.gender?.let { stringResource(it) }.orEmpty()
                )

                Separator()
                documentContent()
            }
        }
    }
}