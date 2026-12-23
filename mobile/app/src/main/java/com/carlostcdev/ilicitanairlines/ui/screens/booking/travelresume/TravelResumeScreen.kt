package com.carlostcdev.ilicitanairlines.ui.screens.booking.travelresume

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.travelresume.components.ResumeCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TravelResumeScreen(
    bookingViewModel: BookingViewModel,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()
    if (!booking.isBookingCompleted) return

    val originAirport = booking.originAirport ?: return
    val destinationAirport = booking.destinationAirport ?: return
    val outboundDate = booking.outboundDate ?: return
    val outboundFlight = booking.outboundFlight ?: return
    val outboundBaggages = booking.outboundBaggages.toList()
    val outboundSeat = if (booking.outboundRandomSeat) null else booking.outboundSeat ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AppSpacing.p12),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        ResumeCard(
            icon = R.drawable.ic_flight_takeoff,
            aircraftModel = outboundFlight.aircraftModel,
            iataCode = outboundFlight.iataCode,
            originCode = originAirport.iataCode,
            originCity = originAirport.cityName,
            destinationCode = destinationAirport.iataCode,
            destinationCity = destinationAirport.cityName,
            duration = stringResource(R.string.flight_time, outboundFlight.timeHour, outboundFlight.timeMinuts),
            departureDate = outboundDate.format(DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH)),
            departureTime = outboundFlight.departureTime,
            arrivalDate = outboundFlight.arrivalDate,
            arrivalTime = outboundFlight.arrivalTime,
            baggages = outboundBaggages,
            seat = outboundSeat
        )
        if (booking.isRoundTrip) {
            val inboundDate = booking.inboundDate ?: return
            val inboundFlight = booking.inboundFlight ?: return
            val inboundBaggages = booking.inboundBaggages.toList()
            val inboundSeat = if (booking.inboundRandomSeat) null else booking.inboundSeat ?: return

            ResumeCard(
                icon = R.drawable.ic_flight_land,
                aircraftModel = inboundFlight.aircraftModel,
                iataCode = inboundFlight.iataCode,
                originCode = destinationAirport.iataCode,
                originCity = destinationAirport.cityName,
                destinationCode = originAirport.iataCode,
                destinationCity = originAirport.cityName,
                duration = stringResource(R.string.flight_time, inboundFlight.timeHour, inboundFlight.timeMinuts),
                departureDate = inboundDate.format(DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH)),
                departureTime = inboundFlight.departureTime,
                arrivalDate = inboundFlight.arrivalDate,
                arrivalTime = inboundFlight.arrivalTime,
                baggages = inboundBaggages,
                seat = inboundSeat
            )
        }
        AppButton(
            label = stringResource(R.string.confirm),
            onClick = onConfirm
        )
    }
}