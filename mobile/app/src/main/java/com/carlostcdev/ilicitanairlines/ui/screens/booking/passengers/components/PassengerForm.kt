package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.model.enums.PassengerType
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppTextButton
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.components.fields.SelectorField
import com.carlostcdev.ilicitanairlines.ui.components.fields.SelectorFieldStyle
import com.carlostcdev.ilicitanairlines.ui.components.sheets.CountrySelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelectorType
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DropdownTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.SheetTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.countryName
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerFormState
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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
                    SelectorField(
                        text = savedPassengers.firstOrNull { it.id == state.savedPassengerId }?.let {
                            "${it.firstName} ${it.lastName}"
                        }.orEmpty(),
                        title = stringResource(R.string.select_saved_passenger),
                        style = SelectorFieldStyle.SECONDARY,
                        leftIcon = R.drawable.ic_user
                    ) { onDismiss ->
                        SheetTemplate(
                            onDismiss = onDismiss
                        ) { closeSheet ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AppSpacing.p20),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                            ) {
                                LazyColumn(
                                    modifier = Modifier.weight(1f, fill = false),
                                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                ) {
                                    items(savedPassengers, key = { it.id }) { passenger ->
                                        val selected = passenger.id == state.savedPassengerId

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(AppShapes.b5)
                                                .selectable(
                                                    selected = selected,
                                                    role = Role.RadioButton,
                                                    onClick = {
                                                        onSelectPassenger(passenger)
                                                        closeSheet()
                                                    }
                                                )
                                                .padding(AppSpacing.p12),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${passenger.firstName} ${passenger.lastName}",
                                                fontSize = AppTextSizes.t16,
                                                color = if (selected) Palette.primary else Palette.black,
                                                modifier = Modifier.weight(1f)
                                            )
                                            RadioButton(
                                                selected = selected,
                                                onClick = null,
                                                colors = RadioButtonDefaults.colors(
                                                    selectedColor = Palette.primary,
                                                    unselectedColor = Palette.gray
                                                )
                                            )
                                        }
                                    }
                                }
                                AppTextButton(
                                    text = stringResource(R.string.clear_passenger_form),
                                    color = Palette.error,
                                    fontSize = AppTextSizes.t14,
                                    onClick = {
                                        onClear()
                                        closeSheet()
                                    }
                                )
                            }
                        }
                    }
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

                AppTextField(
                    state = remember(state.birthDate) {
                        TextFieldState(
                            initialText = state.birthDate?.format(DateTimeFormatter.ofPattern("dd/MM/uuuu")).orEmpty()
                        )
                    },
                    title = stringResource(R.string.birth_date),
                    placeholder = stringResource(R.string.birth_date),
                    errorMsg = state.errors.birthDate?.let { stringResource(it) }.orEmpty(),
                    rightIcon = R.drawable.ic_calendar,
                    writable = false
                ) { onDismiss ->
                    DateSelector(
                        type = DateSelectorType.DATE,
                        label = stringResource(R.string.birth_date),
                        minDate = LocalDate.of(1900, 1, 1),
                        maxDate = LocalDate.now(),
                        initialDate = state.birthDate,
                        onDismiss = onDismiss,
                        onConfirm = { date, _ -> onChangeBirthDate(date) }
                    )
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val fieldWidth = maxWidth

                    SelectorField(
                        text = countryName(state.nationalityCountry),
                        title = stringResource(R.string.nationality),
                        errorMsg = state.errors.nationalityCountry?.let { stringResource(it) }.orEmpty()
                    ) { onDismiss ->
                        DropdownTemplate(
                            onDismiss = onDismiss,
                            modifier = Modifier.width(fieldWidth)
                        ) { closeDropdown ->
                            CountrySelector(
                                selectedCountry = state.nationalityCountry,
                                modifier = Modifier.width(fieldWidth),
                                onCountrySelected = {
                                    onChangeNationality(it)
                                    closeDropdown()
                                }
                            )
                        }
                    }
                }

                SelectorField(
                    text = state.gender?.let { stringResource(it.genderName) }.orEmpty(),
                    title = stringResource(R.string.gender),
                    errorMsg = state.errors.gender?.let { stringResource(it) }.orEmpty()
                ) { onDismiss ->
                    SheetTemplate(
                        onDismiss = onDismiss
                    ) { closeSheet ->
                        LazyColumn(
                            contentPadding = PaddingValues(AppSpacing.p20),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                        ) {
                            items(Gender.entries, key = { it.name }) { gender ->
                                val selected = gender == state.gender
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(AppShapes.b5)
                                        .selectable(
                                            selected = selected,
                                            role = Role.RadioButton,
                                            onClick = {
                                                onChangeGender(gender)
                                                closeSheet()
                                            }
                                        )
                                        .padding(AppSpacing.p12),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(gender.genderName),
                                        fontSize = AppTextSizes.t16,
                                        color = if (selected) Palette.primary else Palette.black,
                                        modifier = Modifier.weight(1f)
                                    )
                                    RadioButton(
                                        selected = selected,
                                        onClick = null,
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = Palette.primary,
                                            unselectedColor = Palette.gray
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Separator()
                documentContent()
            }
        }
    }
}