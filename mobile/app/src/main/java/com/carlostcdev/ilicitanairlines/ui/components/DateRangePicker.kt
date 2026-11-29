package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun DateRangePicker(
    startDate: LocalDate?,
    endDate: LocalDate?,
    onDatesSelected: (LocalDate?, LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    startPlaceholder: String = stringResource(R.string.departure_date_placeholder),
    endPlaceholder: String = stringResource(R.string.arrival_date_placeholder),
    startError: String = "",
    endError: String = ""
) {
    var showCalendar by remember { mutableStateOf(false) }
    var activeField by remember { mutableStateOf<Int?>(null) }
    val formatter = remember { DateTimeFormatter.ofPattern("d/M/yyyy") }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        DateInputBox(
            text = startDate?.format(formatter).orEmpty(),
            placeholder = startPlaceholder,
            errorMsg = startError,
            isActive = showCalendar && activeField == 0,
            onClick = {
                activeField = 0
                showCalendar = true
            },
            modifier = Modifier.weight(1f)
        )
        DateInputBox(
            text = endDate?.format(formatter).orEmpty(),
            placeholder = endPlaceholder,
            errorMsg = endError,
            isActive = showCalendar && activeField == 1,
            onClick = {
                activeField = 1
                showCalendar = true
            },
            modifier = Modifier.weight(1f)
        )
    }

    if (showCalendar) {
        DateRangeCalendarDialog(
            initialStartDate = startDate,
            initialEndDate = endDate,
            onDismiss = {
                showCalendar = false
                activeField = null
            },
            onRangeComplete = { start, end ->
                onDatesSelected(start, end)
                showCalendar = false
                activeField = null
            }
        )
    }
}

@Composable
private fun DateInputBox(
    text: String,
    placeholder: String,
    errorMsg: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val hasValue = text.isNotBlank()
    val isHighlighted = isActive || isPressed || hasValue

    val border = when {
        errorMsg.isNotBlank() -> BorderStroke(AppDimensions.primaryBorderWidth, Palette.error)
        isHighlighted -> BorderStroke(2.dp, Palette.primary)
        else -> null
    }

    val iconTint = when {
        errorMsg.isNotBlank() -> Palette.error
        isHighlighted -> Palette.primary
        else -> Palette.darkGray
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = AppShapes.b5,
            color = Palette.lightGray,
            border = border,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.p16),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = text.ifBlank { placeholder },
                    color = if (hasValue) Palette.black else Palette.darkGray,
                    fontSize = 16.sp
                )
                Icon(
                    painter = painterResource(R.drawable.ic_calendar),
                    contentDescription = placeholder,
                    tint = iconTint,
                    modifier = Modifier.size(AppDimensions.ic24)
                )
            }
        }

        if (errorMsg.isNotBlank()) {
            Text(
                text = errorMsg,
                color = Palette.error,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun DateRangeCalendarDialog(
    initialStartDate: LocalDate?,
    initialEndDate: LocalDate?,
    onDismiss: () -> Unit,
    onRangeComplete: (LocalDate?, LocalDate?) -> Unit
) {
    val today = remember { LocalDate.now() }
    val minMonth = remember { YearMonth.from(today) }
    var currentMonth by remember { mutableStateOf(YearMonth.from(initialStartDate ?: today)) }
    var tempStart by remember { mutableStateOf(initialStartDate) }
    var tempEnd by remember { mutableStateOf(initialEndDate) }
    var monthMenuExpanded by remember { mutableStateOf(false) }

    val locale = remember { Locale.forLanguageTag("es-ES") }
    val monthShort = currentMonth.month
        .getDisplayName(TextStyle.SHORT, locale)
        .replace(".", "")
        .uppercase(locale)

    val availableMonths = remember(minMonth) {
        (0L..23L).map { minMonth.plusMonths(it) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppShapes.b5,
            color = Palette.white,
            border = BorderStroke(1.dp, Palette.blackGray),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(bottom = AppSpacing.p16)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = AppSpacing.p20, end = AppSpacing.p8, top = AppSpacing.p12, bottom = AppSpacing.p4),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(AppShapes.b5)
                                .clickable { monthMenuExpanded = true }
                                .padding(vertical = AppSpacing.p8, horizontal = AppSpacing.p4)
                        ) {
                            Text(
                                text = "$monthShort ${currentMonth.year}",
                                color = Palette.blackGray,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp
                            )
                            Text(
                                text = " ▾",
                                color = Palette.blackGray,
                                fontSize = 14.sp
                            )
                        }

                        DropdownMenu(
                            expanded = monthMenuExpanded,
                            onDismissRequest = { monthMenuExpanded = false },
                            containerColor = Palette.white
                        ) {
                            availableMonths.forEach { ym ->
                                val label = ym.month
                                    .getDisplayName(TextStyle.SHORT, locale)
                                    .replace(".", "")
                                    .uppercase(locale) + " ${ym.year}"
                                DropdownMenuItem(
                                    text = { Text(text = label, color = Palette.black) },
                                    onClick = {
                                        currentMonth = ym
                                        monthMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val canGoBack = currentMonth > minMonth
                        IconButton(
                            onClick = { currentMonth = currentMonth.minusMonths(1) },
                            enabled = canGoBack
                        ) {
                            Text(
                                text = "‹",
                                fontSize = 22.sp,
                                color = if (canGoBack) Palette.blackGray else Palette.darkGray.copy(alpha = 0.4f)
                            )
                        }

                        IconButton(
                            onClick = { currentMonth = currentMonth.plusMonths(1) },
                            modifier = Modifier
                                .size(36.dp)
                                .background(Palette.lightGray, CircleShape)
                        ) {
                            Text(
                                text = "›",
                                fontSize = 22.sp,
                                color = Palette.blackGray
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p8)
                ) {
                    listOf("L", "M", "X", "J", "V", "S", "D").forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = Palette.blackGray,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }

                HorizontalDivider(color = Palette.blackGray, thickness = 1.dp)

                Text(
                    text = monthShort,
                    color = Palette.blackGray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = AppSpacing.p20, top = AppSpacing.p16, bottom = AppSpacing.p8)
                )

                val firstDayOffset = currentMonth.atDay(1).dayOfWeek.value - 1
                val daysInMonth = currentMonth.lengthOfMonth()
                val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.p12),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    for (row in 0 until (totalCells / 7)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayNumber = cellIndex - firstDayOffset + 1

                                if (dayNumber in 1..daysInMonth) {
                                    val date = currentMonth.atDay(dayNumber)
                                    val isPast = date.isBefore(today)
                                    val isToday = date == today
                                    val isStart = date == tempStart
                                    val isEnd = date == tempEnd
                                    val isInRange = tempStart != null && tempEnd != null &&
                                            !date.isBefore(tempStart) && !date.isAfter(tempEnd)

                                    val cellShape = when {
                                        isStart && tempEnd == null -> CircleShape
                                        isStart && isEnd -> CircleShape
                                        isStart -> RoundedCornerShape(topStartPercent = 50, bottomStartPercent = 50)
                                        isEnd -> RoundedCornerShape(topEndPercent = 50, bottomEndPercent = 50)
                                        isInRange -> RectangleShape
                                        isPast || isToday -> CircleShape
                                        else -> CircleShape
                                    }

                                    val cellBg = when {
                                        isInRange || isStart -> Palette.primary
                                        isToday -> Palette.blackGray
                                        isPast -> Palette.lightGray.copy(alpha = 0.65f)
                                        else -> Color.Transparent
                                    }

                                    val textColor = when {
                                        isInRange || isStart || isToday -> Palette.white
                                        isPast -> Palette.darkGray.copy(alpha = 0.6f)
                                        else -> Palette.blackGray
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(vertical = 2.dp)
                                            .clip(cellShape)
                                            .background(cellBg)
                                            .clickable(enabled = !isPast) {
                                                if (tempStart == null || tempEnd != null) {
                                                    tempStart = date
                                                    tempEnd = null
                                                } else if (date.isBefore(tempStart)) {
                                                    tempStart = date
                                                } else {
                                                    tempEnd = date
                                                    onRangeComplete(tempStart, date)
                                                }
                                            }
                                    ) {
                                        Text(
                                            text = dayNumber.toString(),
                                            color = textColor,
                                            fontWeight = if (isInRange || isStart || isToday) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 14.sp
                                        )
                                    }
                                } else {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DateRangePickerPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p16),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
        ) {
            DateRangePicker(
                startDate = null,
                endDate = null,
                onDatesSelected = { _, _ -> }
            )
            DateRangePicker(
                startDate = LocalDate.of(2026, 12, 9),
                endDate = LocalDate.of(2026, 12, 25),
                onDatesSelected = { _, _ -> }
            )
        }
    }
}