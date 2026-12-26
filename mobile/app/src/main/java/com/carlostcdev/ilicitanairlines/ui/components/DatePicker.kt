package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.util.rules.BookingRules
import java.time.LocalDate

@Composable
fun DatePicker(
    date: LocalDate?,
    onDateSelected: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(R.string.departure_date_placeholder),
    errorMsg: String = "",
    maxBookingMonths: Int = BookingRules.MAX_BOOKING_MONTHS,
    title: String = ""
) {
    require(maxBookingMonths >= 0) { "El número máximo de meses de reserva no puede ser negativo" }
    val today = LocalDate.now()

    SingleDatePicker(
        title = title,
        date = date,
        minDate = today,
        maxDate = today.plusMonths(maxBookingMonths.toLong()),
        onDateSelected = onDateSelected,
        modifier = modifier,
        placeholder = placeholder,
        errorMsg = errorMsg,
        dateFormat = "d/M/yyyy",
        allowToday = false
    )
}

@Preview(showBackground = true)
@Composable
private fun DatePickerPreview() {
    IlicitanAirlinesTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12),
            modifier = Modifier.padding(AppSpacing.p12)
        ) {
            DatePicker(
                date = LocalDate.now(),
                onDateSelected = {},
                title = "Salida"
            )

            DatePicker(
                date = LocalDate.now(),
                onDateSelected = {},
                title = "Salida"
            )
        }
    }
}