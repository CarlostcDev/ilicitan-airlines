package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.carlostcdev.ilicitanairlines.R
import java.time.LocalDate

@Composable
fun DocumentExpiryDatePicker(
    date: LocalDate?,
    onDateSelected: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    errorMsg: String = ""
) {
    SingleDatePicker(
        title = stringResource(R.string.document_expiry_date),
        date = date,
        maxDate = LocalDate.of(2100, 12, 31),
        onDateSelected = onDateSelected,
        modifier = modifier,
        errorMsg = errorMsg
    )
}