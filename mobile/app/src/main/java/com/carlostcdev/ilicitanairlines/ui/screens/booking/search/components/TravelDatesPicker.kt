package com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.components.DatePicker
import com.carlostcdev.ilicitanairlines.ui.components.DateRangePicker
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import java.time.LocalDate

@Composable
fun TravelDatesPicker(
    travelType: TravelType,
    departureDate: LocalDate?,
    arrivalDate: LocalDate?,
    onDatesSelected: (LocalDate?, LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    departureError: String = "",
    arrivalError: String = "",
    maxBookingMonths: Int = 12
) {
    when (travelType) {
        TravelType.ROUND_TRIP -> DateRangePicker(
            modifier = modifier,
            startTitle = stringResource(R.string.departure_date_title),
            endTitle = stringResource(R.string.return_date_title),
            startDate = departureDate,
            endDate = arrivalDate,
            onDatesSelected = onDatesSelected,
            startError = departureError,
            endError = arrivalError,
            maxBookingMonths = maxBookingMonths
        )
        TravelType.ONE_WAY -> DatePicker(
            modifier = modifier,
            title = stringResource(R.string.departure_date_title),
            date = departureDate,
            onDateSelected = { onDatesSelected(it, null) },
            errorMsg = departureError,
            maxBookingMonths = maxBookingMonths
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TravelDatesPickerPreview() {
    IlicitanAirlinesTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            TravelDatesPicker(
                travelType = TravelType.ROUND_TRIP,
                departureDate = LocalDate.now().plusDays(5),
                arrivalDate = LocalDate.now().plusDays(10),
                onDatesSelected = { _, _ -> }
            )
            TravelDatesPicker(
                travelType = TravelType.ONE_WAY,
                departureDate = null,
                arrivalDate = null,
                onDatesSelected = { _, _ -> }
            )
        }
    }
}