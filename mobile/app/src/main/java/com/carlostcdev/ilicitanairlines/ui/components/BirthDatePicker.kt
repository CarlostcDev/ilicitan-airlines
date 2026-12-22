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
fun BirthDatePicker(
    date: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    errorMsg: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    val today = LocalDate.now()
    val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    SingleDateInputBox(
        title = stringResource(R.string.birth_date),
        text = date?.format(formatter).orEmpty(),
        placeholder = stringResource(R.string.birth_date),
        errorMsg = errorMsg,
        isActive = expanded,
        onClick = { expanded = true },
        modifier = modifier
    )

    if (expanded) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date?.toEpochDay()?.times(86400000L),
            yearRange = 1900..today.year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= today.toEpochDay() * 86400000L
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