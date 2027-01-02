package com.carlostcdev.ilicitanairlines.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelectorType
import com.carlostcdev.ilicitanairlines.ui.components.sheets.SheetTemplate
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import java.time.LocalDate
import java.util.Locale

private val FLIGHT_IATA_REGEX = Regex("^IL(?!000$)(?:[0-9]{3}|[1-9][0-9]{3})$")

@Composable
fun FlightStatusSearchSheet(
    onDismiss: () -> Unit,
    onSearch: (String, LocalDate) -> Unit
) {
    val flightIataState = rememberTextFieldState()
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var submitted by remember { mutableStateOf(false) }

    val flightIata = flightIataState.text.toString().trim().uppercase(Locale.ROOT)
    val isValidFlightIata = FLIGHT_IATA_REGEX.matches(flightIata)

    SheetTemplate(
        onDismiss = onDismiss
    ) { closeSheet ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.p20),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
        ) {
            Text(
                text = stringResource(R.string.flight_status_search_title),
                fontSize = AppTextSizes.t20
            )
            AppTextField(
                state = flightIataState,
                title = stringResource(R.string.flight_status_code_title),
                placeholder = stringResource(R.string.flight_status_code_placeholder),
                errorMsg = if (submitted && !isValidFlightIata) {
                    stringResource(R.string.flight_status_invalid_code)
                } else "",
                rightIcon = R.drawable.ic_aircraft,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Done
                )
            )
            AppTextField(
                state = remember(selectedDate) {
                    TextFieldState(
                        initialText = selectedDate.toString()
                    )
                },
                title = stringResource(R.string.flight_status_date_title),
                placeholder = stringResource(R.string.flight_status_date_title),
                rightIcon = R.drawable.ic_calendar,
                writable = false
            ) { onDismissDate ->
                DateSelector(
                    type = DateSelectorType.DATE,
                    initialDate = selectedDate,
                    onDismiss = onDismissDate,
                    onConfirm = { startDate, _ ->
                        selectedDate = startDate
                    }
                )
            }
            AppButton(
                label = stringResource(R.string.flight_status_search),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    submitted = true
                    if (isValidFlightIata) {
                        closeSheet()
                        onSearch(flightIata, selectedDate)
                    }
                }
            )
        }
    }
}