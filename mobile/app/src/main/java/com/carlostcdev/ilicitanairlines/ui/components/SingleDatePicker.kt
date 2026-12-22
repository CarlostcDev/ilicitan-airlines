package com.carlostcdev.ilicitanairlines.ui.components

import android.view.Gravity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun SingleDatePicker(
    title: String,
    date: LocalDate?,
    maxDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    minDate: LocalDate = LocalDate.of(1900, 1, 1),
    errorMsg: String = "",
    placeholder: String = title,
    dateFormat: String = "dd/MM/yyyy",
    allowToday: Boolean = true
) {
    require(minDate <= maxDate)

    var expanded by remember { mutableStateOf(false) }
    val formatter = remember(dateFormat) {
        DateTimeFormatter.ofPattern(dateFormat)
    }

    SingleDateInputBox(
        title = title,
        text = date?.format(formatter).orEmpty(),
        placeholder = placeholder,
        errorMsg = errorMsg,
        isActive = expanded,
        onClick = { expanded = true },
        modifier = modifier
    )

    if (expanded) {
        DateCalendarDialog(
            initialDate = date,
            minDate = minDate,
            maxDate = maxDate,
            allowToday = allowToday,
            onDismiss = { expanded = false },
            onDateSelected = {
                onDateSelected(it)
                expanded = false
            }
        )
    }
}

@Composable
private fun DateCalendarDialog(
    initialDate: LocalDate?,
    minDate: LocalDate,
    maxDate: LocalDate,
    allowToday: Boolean,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val locale = LocalConfiguration.current.locales[0]
    val minMonth = YearMonth.from(minDate)
    val maxMonth = YearMonth.from(maxDate)

    val validDate = initialDate?.takeIf {
        it in minDate..maxDate && (allowToday || it != today)
    }

    var currentMonth by remember(minMonth, maxMonth) {
        mutableStateOf(YearMonth.from(validDate ?: today.coerceIn(minDate, maxDate)))
    }

    var monthMenuExpanded by remember { mutableStateOf(false) }
    var selectingYear by remember { mutableStateOf(false) }

    val monthsBetween = ChronoUnit.MONTHS.between(minMonth, maxMonth)
    val showYearSelector = monthsBetween > 12
    val monthShort = currentMonth.shortName(locale)

    val availableMonths = remember(minMonth, maxMonth, currentMonth.year) {
        if (showYearSelector) {
            (1..12).map { YearMonth.of(currentMonth.year, it) }
                .filter { it in minMonth..maxMonth }
        } else {
            (0L..monthsBetween).map { minMonth.plusMonths(it) }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        val topOffset = with(LocalDensity.current) { 100.dp.roundToPx() }

        SideEffect {
            window?.let {
                val attributes = it.attributes
                if (attributes.gravity != Gravity.TOP or Gravity.CENTER_HORIZONTAL || attributes.y != topOffset) {
                    attributes.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                    attributes.y = topOffset
                    it.attributes = attributes
                }
            }
        }

        Surface(
            shape = AppShapes.b5,
            color = Palette.white,
            border = BorderStroke(AppDimensions.bw1, Palette.blackGray),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(bottom = AppSpacing.p16)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = AppSpacing.p20,
                            end = AppSpacing.p8,
                            top = AppSpacing.p12,
                            bottom = AppSpacing.p4
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                    ) {
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(AppShapes.b5)
                                    .clickable {
                                        selectingYear = false
                                        monthMenuExpanded = true
                                    }
                                    .padding(AppSpacing.p8)
                            ) {
                                Text(
                                    text = if (showYearSelector) monthShort else "$monthShort ${currentMonth.year}",
                                    color = Palette.blackGray,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = AppTextSizes.t16
                                )
                                Icon(
                                    painter = painterResource(R.drawable.ic_drop_down),
                                    contentDescription = null,
                                    tint = Palette.blackGray,
                                    modifier = Modifier.size(AppDimensions.ic18)
                                )
                            }

                            DropdownMenu(
                                expanded = monthMenuExpanded,
                                onDismissRequest = { monthMenuExpanded = false },
                                containerColor = Palette.white
                            ) {
                                availableMonths.forEach { month ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (showYearSelector) month.shortName(locale)
                                                else "${month.shortName(locale)} ${month.year}",
                                                color = Palette.black
                                            )
                                        },
                                        onClick = {
                                            currentMonth = month
                                            monthMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        if (showYearSelector) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(AppShapes.b5)
                                    .clickable { selectingYear = !selectingYear }
                                    .padding(AppSpacing.p8)
                            ) {
                                Text(
                                    text = currentMonth.year.toString(),
                                    color = if (selectingYear) Palette.primary else Palette.blackGray,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = AppTextSizes.t16
                                )
                                Icon(
                                    painter = painterResource(R.drawable.ic_drop_down),
                                    contentDescription = null,
                                    tint = Palette.blackGray,
                                    modifier = Modifier.size(AppDimensions.ic18)
                                )
                            }
                        }
                    }

                    if (!selectingYear) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val canGoBack = currentMonth > minMonth
                            val canGoForward = currentMonth < maxMonth

                            IconButton(
                                onClick = { currentMonth = currentMonth.minusMonths(1) },
                                enabled = canGoBack
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_arrow_back),
                                    contentDescription = stringResource(R.string.back),
                                    modifier = Modifier.size(AppDimensions.ic18),
                                    tint = if (canGoBack) Palette.blackGray else Palette.darkGray.copy(alpha = 0.4f)
                                )
                            }

                            IconButton(
                                onClick = { currentMonth = currentMonth.plusMonths(1) },
                                enabled = canGoForward,
                                modifier = Modifier.size(AppDimensions.ic40)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_arrow_back),
                                    contentDescription = stringResource(R.string.next),
                                    modifier = Modifier
                                        .size(AppDimensions.ic18)
                                        .rotate(180f),
                                    tint = if (canGoForward) Palette.blackGray else Palette.darkGray.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }

                if (selectingYear) {
                    val years = remember(minMonth, maxMonth) {
                        (minMonth.year..maxMonth.year).toList()
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        state = rememberLazyGridState(
                            initialFirstVisibleItemIndex = currentMonth.year - minMonth.year
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(AppDimensions.s255)
                            .padding(AppSpacing.p12),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                    ) {
                        items(years, key = { it }) { year ->
                            val selected = year == currentMonth.year

                            Box(
                                modifier = Modifier
                                    .height(AppDimensions.s48)
                                    .clip(AppShapes.b5)
                                    .background(if (selected) Palette.primary else Palette.lightGray)
                                    .selectable(
                                        selected = selected,
                                        onClick = {
                                            currentMonth = YearMonth.of(year, currentMonth.monthValue)
                                                .coerceIn(minMonth, maxMonth)
                                            selectingYear = false
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = year.toString(),
                                    color = if (selected) Palette.white else Palette.black,
                                    fontSize = AppTextSizes.t16
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p8)
                    ) {
                        DayOfWeek.entries.forEach { day ->
                            Text(
                                text = day.getDisplayName(TextStyle.NARROW, locale).uppercase(locale),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                color = Palette.darkBlack,
                                fontWeight = FontWeight.Medium,
                                fontSize = AppTextSizes.t14
                            )
                        }
                    }

                    HorizontalDivider(
                        color = Palette.blackGray,
                        thickness = AppDimensions.bw1
                    )

                    Text(
                        text = monthShort,
                        color = Palette.blackGray,
                        fontSize = AppTextSizes.t14,
                        modifier = Modifier.padding(
                            start = AppSpacing.p20,
                            top = AppSpacing.p16,
                            bottom = AppSpacing.p8
                        )
                    )

                    val firstDayOffset = currentMonth.atDay(1).dayOfWeek.value - 1
                    val daysInMonth = currentMonth.lengthOfMonth()
                    val totalRows = (firstDayOffset + daysInMonth + 6) / 7

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.p12),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                    ) {
                        repeat(totalRows) { row ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                repeat(7) { col ->
                                    val dayNumber = row * 7 + col - firstDayOffset + 1

                                    if (dayNumber in 1..daysInMonth) {
                                        val date = currentMonth.atDay(dayNumber)
                                        val isToday = date == today
                                        val isSelected = date == validDate
                                        val isEnabled = date in minDate..maxDate && (allowToday || !isToday)

                                        val cellBg = when {
                                            isSelected -> Palette.primary
                                            isToday -> Palette.blackGray
                                            !isEnabled -> Palette.lightGray
                                            else -> Palette.transparent
                                        }

                                        val textColor = when {
                                            isSelected || isToday -> Palette.white
                                            !isEnabled -> Palette.gray
                                            else -> Palette.darkBlack
                                        }

                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .padding(
                                                    start = AppSpacing.p1,
                                                    end = AppSpacing.p1,
                                                    top = AppSpacing.p4,
                                                    bottom = AppSpacing.p4
                                                )
                                                .clip(CircleShape)
                                                .background(cellBg)
                                                .selectable(
                                                    selected = isSelected,
                                                    enabled = isEnabled,
                                                    onClick = { onDateSelected(date) }
                                                )
                                        ) {
                                            Text(
                                                text = dayNumber.toString(),
                                                color = textColor,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = AppTextSizes.t14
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
}

private fun YearMonth.shortName(locale: Locale): String {
    return month.getDisplayName(TextStyle.SHORT, locale)
        .replace(".", "")
        .uppercase(locale)
}

@Preview(showBackground = true)
@Composable
private fun SingleDatePickerPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p16),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
        ) {
            BirthDatePicker(
                date = LocalDate.of(2003, 5, 15),
                onDateSelected = {}
            )

            DocumentExpiryDatePicker(
                date = LocalDate.of(2032, 5, 15),
                onDateSelected = {}
            )

            DatePicker(
                date = LocalDate.now().plusDays(3),
                onDateSelected = {}
            )
        }
    }
}