package com.carlostcdev.ilicitanairlines.ui.screens.reservations.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ApiDataRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationFlightResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.TicketResponse
import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.components.fields.SelectorField
import com.carlostcdev.ilicitanairlines.ui.components.sheets.CountrySelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelectorType
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DropdownTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.countryName
import com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail.ReservationDetailUiState
import com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail.arrivalDate
import com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail.departureDate
import com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail.isValidApiData
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatInputDate
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

@Composable
internal fun ApiDataContent(
    state: ReservationDetailUiState,
    ticket: TicketResponse,
    flight: ReservationFlightResponse,
    passengerName: String,
    onRetry: () -> Unit,
    onSave: (ApiDataRequest) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(state.apiUpdateStatus) {
        if (state.apiUpdateStatus is RequestStatus.Success) onClose()
    }

    Column(
        modifier = modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(AppSpacing.p16),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        Text(
            text = stringResource(R.string.reservation_travel_data),
            fontSize = AppTextSizes.t24,
            fontWeight = FontWeight.Bold,
            color = Palette.black
        )
        Text(passengerName, fontSize = AppTextSizes.t18, fontWeight = FontWeight.SemiBold, color = Palette.primary)
        Text(
            text = stringResource(R.string.flight_fare_route, flight.flightNumber, flight.originIata, flight.destinationIata),
            color = Palette.lightBlack,
            fontSize = AppTextSizes.t14
        )

        val data = state.apiData?.takeIf { it.ticketId == ticket.id }
        if (data == null) {
            val error = state.apiDataStatus as? RequestStatus.Error
            if (error == null) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = Palette.primary)
            else {
                Text(
                    text = stringResource(error.messageRes),
                    color = Palette.error
                )
                AppButton(
                    label = stringResource(R.string.retry),
                    leftIcon = R.drawable.ic_refresh,
                    onClick = onRetry,
                    buttonType = AppButtonType.SECONDARY,
                    enabled = !state.isLoading
                )
            }
            return@Column
        }

        val canEdit = data.editable && state.canEditApiData(ticket)
        val enabled = canEdit && !state.isLoading && state.refreshError == null
        var type by remember(ticket.id) { mutableStateOf(data.documentType) }
        val number = remember(ticket.id) { TextFieldState(data.documentNumber.orEmpty()) }
        var issuingCountry by remember(ticket.id) { mutableStateOf(data.issuingCountry) }
        var nationality by remember(ticket.id) { mutableStateOf(data.nationalityCountry) }
        var expiry by remember(ticket.id) { mutableStateOf(data.documentExpiryDate) }
        var birth by remember(ticket.id) { mutableStateOf(data.birthDate) }
        var gender by remember(ticket.id) { mutableStateOf(data.gender) }

        val documentTypeText = type?.let { stringResource(it.documentName) }.orEmpty()
        SelectorField(
            state = remember(documentTypeText) { TextFieldState(documentTypeText) },
            title = stringResource(R.string.select_document_type),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled
        ) { onDismiss ->
            DropdownTemplate(onDismiss = onDismiss) { close ->
                DocumentType.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(stringResource(option.documentName), color = if (option == type) Palette.primary else Palette.black) },
                        onClick = { type = option; close() }
                    )
                }
            }
        }

        AppTextField(
            state = number,
            title = stringResource(R.string.document_number),
            placeholder = stringResource(R.string.document_number),
            writable = enabled,
            clickable = enabled,
            errorMsg = if (number.text.length > 50) stringResource(R.string.reservation_data_invalid) else "",
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false)
        )

        listOf(R.string.issuing_country to issuingCountry, R.string.nationality to nationality).forEachIndexed { index, [title, country] ->
            val countryText = countryName(country?.takeIf { it in Locale.getISOCountries() })
            SelectorField(
                state = remember(countryText) { TextFieldState(countryText) },
                title = stringResource(title),
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled
            ) { onDismiss ->
                DropdownTemplate(onDismiss = onDismiss) { close ->
                    CountrySelector(
                        selectedCountry = country,
                        onCountrySelected = {
                            if (index == 0) issuingCountry = it else nationality = it
                            close()
                        }
                    )
                }
            }
        }

        val today = state.now.atOffset(ZoneOffset.UTC).toLocalDate()
        listOf(R.string.document_expiry_date to expiry, R.string.birth_date to birth).forEachIndexed { index, [title, date] ->
            val minimum = if (index == 0) flight.arrivalDate else LocalDate.of(1900, 1, 1)
            val maximum = if (index == 0) LocalDate.of(9999, 12, 31) else minOf(today, flight.departureDate)
            AppTextField(
                state = remember(date) { TextFieldState(date?.formatInputDate().orEmpty()) },
                title = stringResource(title),
                placeholder = stringResource(title),
                rightIcon = R.drawable.ic_calendar,
                writable = false,
                clickable = enabled
            ) { onDismiss ->
                DateSelector(
                    type = DateSelectorType.DATE,
                    label = stringResource(title),
                    initialDate = date?.takeIf { it in minimum..maximum },
                    minDate = minimum,
                    maxDate = maximum,
                    onDismiss = onDismiss,
                    onConfirm = { value, _ -> if (index == 0) expiry = value else birth = value }
                )
            }
        }

        val genderText = gender?.let { stringResource(it.genderName) }.orEmpty()
        SelectorField(
            state = remember(genderText) { TextFieldState(genderText) },
            title = stringResource(R.string.gender),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled
        ) { onDismiss ->
            DropdownTemplate(onDismiss = onDismiss) { close ->
                Gender.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(stringResource(option.genderName), color = if (option == gender) Palette.primary else Palette.black) },
                        onClick = { gender = option; close() }
                    )
                }
            }
        }

        val selectedType = type
        val selectedIssuer = issuingCountry
        val selectedNationality = nationality
        val selectedExpiry = expiry
        val selectedBirth = birth
        val selectedGender = gender
        val request = if (selectedType != null && selectedIssuer != null && selectedNationality != null &&
            selectedExpiry != null && selectedBirth != null && selectedGender != null) {
            ApiDataRequest(selectedType, number.text.toString().trim(), selectedIssuer, selectedNationality, selectedExpiry, selectedBirth, selectedGender)
        } else null
        val valid = request != null && isValidApiData(request, data, flight, state.now)
        if (!canEdit) {
            Text(stringResource(R.string.reservation_data_locked), fontSize = AppTextSizes.t14, color = Palette.lightBlack)
        } else {
            if (!valid) Text(stringResource(R.string.reservation_data_requirements), fontSize = AppTextSizes.t14, color = Palette.error)
            (state.apiUpdateStatus as? RequestStatus.Error)?.let {
                Text(stringResource(it.messageRes), color = Palette.error, fontSize = AppTextSizes.t14)
            }
            AppButton(
                label = stringResource(R.string.reservation_data_save),
                leftIcon = R.drawable.ic_check,
                buttonType = AppButtonType.SECONDARY,
                enabled = enabled && valid,
                onClick = { request?.let(onSave) }
            )
        }
    }
}
