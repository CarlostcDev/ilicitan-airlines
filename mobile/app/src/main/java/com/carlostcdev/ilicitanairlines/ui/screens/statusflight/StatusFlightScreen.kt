package com.carlostcdev.ilicitanairlines.ui.screens.statusflight

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightStatusResponse
import com.carlostcdev.ilicitanairlines.model.enums.FlightStatus
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components.GlobalMap
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightDateTime
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun StatusFlightScreen(
    flightIata: String,
    departureDate: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StatusFlightViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(flightIata, departureDate) {
        viewModel.searchFlight(flightIata, departureDate)
    }

    BackHandler(onBack = onBack)

    when (val status = state.flightStatus) {
        RequestStatus.Idle, RequestStatus.Loading -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Palette.white),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = Palette.primary,
                    strokeWidth = 4.dp
                )
            }
        }

        is RequestStatus.Error -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(Palette.white)
                    .padding(AppSpacing.p24),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p16, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(status.messageRes),
                    fontSize = AppTextSizes.t16,
                    color = Palette.lightBlack
                )
                AppButton(
                    label = stringResource(R.string.flight_status_retry),
                    onClick = {
                        viewModel.retry(flightIata, departureDate)
                    }
                )
            }
        }

        is RequestStatus.Success -> {
            val flight = status.data
            var now by remember {
                mutableStateOf(OffsetDateTime.now(ZoneOffset.UTC))
            }

            LaunchedEffect(flight.status) {
                if (flight.status == FlightStatus.DEPARTED) {
                    while (true) {
                        delay(5000.milliseconds)
                        now = OffsetDateTime.now(ZoneOffset.UTC)
                    }
                }
            }

            val progress = calculateFlightProgress(flight, now)
            val animatedProgress by animateFloatAsState(
                targetValue = progress ?: 0f,
                animationSpec = tween(
                    durationMillis = 5000,
                    easing = LinearEasing
                ),
                label = "FlightProgress"
            )

            Box(modifier = modifier.fillMaxSize()) {
                GlobalMap(
                    origin = flight.originAirport,
                    destination = flight.destinationAirport,
                    aircraftProgress = progress?.let { animatedProgress },
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(AppSpacing.p12)
                        .shadow(AppDimensions.shadow, CircleShape)
                        .background(Palette.white, CircleShape)
                        .size(AppDimensions.ic48)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back),
                        tint = Palette.black,
                        modifier = Modifier
                            .size(AppDimensions.ic24)
                            .rotate(180f)
                    )
                }

                FlightStatusInfoCard(
                    flight = flight,
                    now = now,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

private fun calculateFlightProgress(
    flight: FlightStatusResponse,
    now: OffsetDateTime
): Float? = when (flight.status) {
    FlightStatus.SCHEDULED,
    FlightStatus.BOARDING,
    FlightStatus.DELAYED -> 0f

    FlightStatus.DEPARTED -> {
        val departure = flight.departureTimeUtc ?: return null
        val arrival = flight.arrivalTimeUtc ?: return null
        val total = Duration.between(departure, arrival).toMillis()
        if (total <= 0) 0f
        else (Duration.between(departure, now).toMillis().toFloat() / total).coerceIn(0f, 1f)
    }

    FlightStatus.ARRIVED -> 1f
    FlightStatus.CANCELLED -> null
}

@Composable
private fun FlightStatusInfoCard(
    flight: FlightStatusResponse,
    now: OffsetDateTime,
    modifier: Modifier = Modifier
) {
    val statusColor = when (flight.status) {
        FlightStatus.SCHEDULED, FlightStatus.ARRIVED -> Palette.success
        FlightStatus.CANCELLED -> Palette.error
        else -> Palette.warn
    }

    val duration = if (flight.status == FlightStatus.DEPARTED) {
        val arrival = flight.arrivalTimeUtc
        if (arrival != null) {
            val seconds = Duration.between(now, arrival).seconds
            if (seconds <= 0) 0L else (seconds + 59) / 60
        } else 0L
    } else flight.durationMinutes

    val durationLabel = when (flight.status) {
        FlightStatus.DEPARTED -> R.string.flight_status_remaining_time
        FlightStatus.ARRIVED -> R.string.flight_status_actual_duration
        FlightStatus.CANCELLED -> R.string.flight_status_planned_duration
        else -> R.string.flight_status_total_duration
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(AppSpacing.p12)
            .navigationBarsPadding()
            .heightIn(max = 300.dp),
        shape = AppShapes.b20,
        colors = CardDefaults.cardColors(containerColor = Palette.white),
        elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.shadow)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(AppSpacing.p16),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = flight.flightIata,
                        fontSize = AppTextSizes.t20,
                        fontWeight = FontWeight.Bold,
                        color = Palette.black
                    )
                    Text(
                        text = flight.aircraftModel,
                        fontSize = AppTextSizes.t14,
                        color = Palette.darkGray
                    )
                }

                Surface(
                    shape = AppShapes.b10,
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = stringResource(flight.status.title),
                        modifier = Modifier.padding(
                            horizontal = AppSpacing.p12,
                            vertical = AppSpacing.p8
                        ),
                        fontSize = AppTextSizes.t12,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                AirportFlightInformation(
                    airport = flight.originAirport,
                    dateTime = flight.departureTimeUtc?.formatFlightDateTime(flight.originTimezone)
                        ?: "—",
                    label = stringResource(R.string.flight_status_departure),
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    painter = painterResource(R.drawable.ic_aircraft),
                    contentDescription = null,
                    tint = Palette.primary,
                    modifier = Modifier
                        .size(AppDimensions.ic24)
                        .rotate(90f)
                )

                AirportFlightInformation(
                    airport = flight.destinationAirport,
                    dateTime = flight.arrivalTimeUtc?.formatFlightDateTime(flight.destinationTimezone)
                        ?: "—",
                    label = stringResource(R.string.flight_status_arrival),
                    modifier = Modifier.weight(1f)
                )
            }

            androidx.compose.material3.HorizontalDivider(
                color = Palette.silverGray
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(durationLabel),
                    fontSize = AppTextSizes.t14,
                    color = Palette.darkGray
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = formatFlightDuration(duration),
                    fontSize = AppTextSizes.t16,
                    fontWeight = FontWeight.Bold,
                    color = Palette.black
                )
            }
        }
    }
}

@Composable
private fun AirportFlightInformation(
    airport: AirportResponse,
    dateTime: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p2)
    ) {
        Text(
            text = label,
            fontSize = AppTextSizes.t12,
            color = Palette.darkGray
        )
        Text(
            text = airport.iataCode,
            fontSize = AppTextSizes.t20,
            fontWeight = FontWeight.Bold,
            color = Palette.black
        )
        Text(
            text = airport.cityName,
            fontSize = AppTextSizes.t14,
            fontWeight = FontWeight.SemiBold,
            color = Palette.lightBlack
        )
        Text(
            text = dateTime,
            fontSize = AppTextSizes.t12,
            color = Palette.darkGray
        )
    }
}

@Composable
private fun formatFlightDuration(minutes: Long): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60

    return when {
        hours > 0 && remainingMinutes > 0 ->
            stringResource(R.string.flight_status_duration_hours_minutes, hours, remainingMinutes)
        hours > 0 ->
            stringResource(R.string.flight_status_duration_hours, hours)
        else ->
            stringResource(R.string.flight_status_duration_minutes, remainingMinutes)
    }
}