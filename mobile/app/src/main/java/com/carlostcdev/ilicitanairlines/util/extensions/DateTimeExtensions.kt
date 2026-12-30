package com.carlostcdev.ilicitanairlines.util.extensions

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val flightTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val inputDateFormatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")

fun LocalDate.formatInputDate(): String = format(inputDateFormatter)

fun LocalDateTime.formatFlightDate(): String = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
fun LocalDateTime.formatFlightTime(): String = format(flightTimeFormatter)
fun OffsetDateTime.formatFlightDate(timezone: String): String = atZoneSameInstant(ZoneId.of(timezone)).toLocalDate().formatInputDate()
fun OffsetDateTime.formatFlightTime(timezone: String): String = atZoneSameInstant(ZoneId.of(timezone)).toLocalDateTime().formatFlightTime()
fun OffsetDateTime.formatFlightDateTime(timezone: String): String = atZoneSameInstant(ZoneId.of(timezone)).format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))
