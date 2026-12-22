package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.carlostcdev.ilicitanairlines.R
import java.time.LocalDate

@Composable
fun BirthDatePicker(
    date: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    errorMsg: String = ""
) {
    SingleDatePicker(
        title = stringResource(R.string.birth_date),
        date = date,
        maxDate = LocalDate.now(),
        onDateSelected = onDateSelected,
        modifier = modifier,
        errorMsg = errorMsg
    )
}