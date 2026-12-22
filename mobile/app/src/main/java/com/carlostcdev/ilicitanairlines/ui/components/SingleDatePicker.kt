package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.carlostcdev.ilicitanairlines.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.material3.DatePicker as MaterialDatePicker

@Composable
fun SingleDatePicker(
    title: String,
    date: LocalDate?,
    maxDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    minDate: LocalDate = LocalDate.of(1900, 1, 1),
    errorMsg: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    SingleDateInputBox(
        title = title,
        text = date?.format(formatter).orEmpty(),
        placeholder = title,
        errorMsg = errorMsg,
        isActive = expanded,
        onClick = { expanded = true },
        modifier = modifier
    )

    if (expanded) {
        val validDate = date?.takeIf { it in minDate..maxDate }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = validDate?.toEpochDay()?.times(86400000L),
            initialDisplayedMonthMillis = (validDate ?: LocalDate.now().coerceIn(minDate, maxDate))
                .toEpochDay() * 86400000L,
            yearRange = minDate.year..maxDate.year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return LocalDate.ofEpochDay(Math.floorDiv(utcTimeMillis, 86400000L)) in minDate..maxDate
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { expanded = false },
            confirmButton = {
                TextButton(
                    enabled = state.selectedDateMillis != null,
                    onClick = {
                        state.selectedDateMillis?.let {
                            onDateSelected(LocalDate.ofEpochDay(Math.floorDiv(it, 86400000L)))
                            expanded = false
                        }
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { expanded = false }) {
                    Text(stringResource(R.string.close))
                }
            }
        ) {
            MaterialDatePicker(state = state)
        }
    }
}