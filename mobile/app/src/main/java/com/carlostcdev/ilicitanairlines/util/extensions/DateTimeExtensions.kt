package com.carlostcdev.ilicitanairlines.util.extensions

import androidx.compose.runtime.Composable
import com.carlostcdev.ilicitanairlines.ui.theme.LocalTravelConfiguration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val inputDateFormatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
private val flightDateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

fun LocalDate.formatInputDate(): String = format(inputDateFormatter)

fun LocalDateTime.formatFlightDate(): String = format(flightDateFormatter)

@Composable
fun LocalDateTime.formatFlightTime(): String =
    format(LocalTravelConfiguration.current.timeFormat.formatter)

fun OffsetDateTime.formatFlightDate(timezone: String): String =
    atZoneSameInstant(ZoneId.of(timezone)).toLocalDate().formatInputDate()

@Composable
fun OffsetDateTime.formatFlightTime(timezone: String): String =
    atZoneSameInstant(ZoneId.of(timezone)).format(LocalTravelConfiguration.current.timeFormat.formatter)

@Composable
fun OffsetDateTime.formatFlightDateTime(timezone: String): String {
    val dateTime = atZoneSameInstant(ZoneId.of(timezone))
    val formatter = LocalTravelConfiguration.current.timeFormat.formatter

    return "${dateTime.format(flightDateFormatter)} · ${dateTime.format(formatter)}"
}