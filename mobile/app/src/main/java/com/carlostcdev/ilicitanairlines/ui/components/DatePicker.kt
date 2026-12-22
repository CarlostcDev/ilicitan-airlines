package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.carlostcdev.ilicitanairlines.R
import java.time.LocalDate

@Composable
fun DatePicker(
    date: LocalDate?,
    onDateSelected: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(R.string.departure_date_placeholder),
    errorMsg: String = "",
    maxBookingMonths: Int = 6,
    title: String = ""
) {
    require(maxBookingMonths >= 0)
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