package com.carlostcdev.ilicitanairlines.ui.components

import android.view.Gravity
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun DatePicker(
    date: LocalDate?,
    onDateSelected: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(R.string.departure_date_placeholder),
    errorMsg: String = "",
    maxBookingMonths: Int = 6,
    title: String = ""
) {
    require(maxBookingMonths >= 0)
    var showCalendar by remember { mutableStateOf(false) }
    val formatter = remember { DateTimeFormatter.ofPattern("d/M/yyyy") }

    SingleDateInputBox(
        title = title,
        text = date?.format(formatter).orEmpty(),
        placeholder = placeholder,
        errorMsg = errorMsg,
        isActive = showCalendar,
        onClick = { showCalendar = true },
        modifier = modifier.fillMaxWidth()
    )

    if (showCalendar) {
        DateCalendarDialog(
            initialDate = date,
            maxBookingMonths = maxBookingMonths,
            onDismiss = { showCalendar = false },
            onDateSelected = {
                onDateSelected(it)
                showCalendar = false
            }
        )
    }
}

@Composable
private fun SingleDateInputBox(
    title: String,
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
    val isError = errorMsg.isNotBlank()

    val contentColor = when {
        isError -> Palette.error
        isHighlighted -> Palette.primary
        else -> Palette.darkGray
    }

    val border = when {
        isError || isHighlighted -> BorderStroke(
            width = if (isActive || isPressed) AppDimensions.bw2 else AppDimensions.bw1,
            color = contentColor
        )
        else -> null
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = AppShapes.b5,
            color = if (isHighlighted || isError) Palette.white else Palette.lightGray,
            border = border,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AppDimensions.s56)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p8),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title.ifBlank { placeholder },
                        color = contentColor,
                        fontSize = if (hasValue) AppTextSizes.t14 else AppTextSizes.t16,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hasValue) {
                        Text(
                            text = text,
                            color = Palette.black,
                            fontSize = AppTextSizes.t16
                        )
                    }
                }
                Icon(
                    painter = painterResource(R.drawable.ic_calendar),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(AppDimensions.ic24)
                )
            }
        }
        if (isError) {
            Text(
                text = errorMsg,
                color = Palette.error,
                fontSize = AppTextSizes.t12
            )
        }
    }
}

@Composable
private fun DateCalendarDialog(
    initialDate: LocalDate?,
    maxBookingMonths: Int,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val today = remember { LocalDate.now() }
    val maxDate = remember(today, maxBookingMonths) { today.plusMonths(maxBookingMonths.toLong()) }
    val minMonth = YearMonth.from(today)
    val maxMonth = YearMonth.from(maxDate)
    val validDate = initialDate?.takeIf { it.isAfter(today) && !it.isAfter(maxDate) }
    var currentMonth by remember(minMonth, maxMonth) { mutableStateOf(YearMonth.from(validDate ?: today)) }
    var monthMenuExpanded by remember { mutableStateOf(false) }
    val locale = remember { Locale.forLanguageTag("es-ES") }
    val monthShort = currentMonth.month.getDisplayName(TextStyle.SHORT, locale).replace(".", "").uppercase(locale)
    val availableMonths = remember(minMonth, maxMonth) { (0L..maxBookingMonths.toLong()).map { minMonth.plusMonths(it) } }

    Dialog(onDismissRequest = onDismiss) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        val topOffset = with(LocalDensity.current) { 100.dp.roundToPx() }
        SideEffect {
            window?.let {
                val gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                val attributes = it.attributes
                if (attributes.gravity != gravity || attributes.y != topOffset) {
                    attributes.gravity = gravity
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
                        val canGoForward = currentMonth < maxMonth
                        IconButton(
                            onClick = { currentMonth = currentMonth.minusMonths(1) },
                            enabled = canGoBack
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = null,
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
                                contentDescription = null,
                                modifier = Modifier.size(AppDimensions.ic18).rotate(180f),
                                tint = if (canGoForward) Palette.blackGray else Palette.darkGray.copy(alpha = 0.4f)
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
                            color = Palette.darkBlack,
                            fontWeight = FontWeight.Medium,
                            fontSize = AppTextSizes.t14
                        )
                    }
                }

                HorizontalDivider(color = Palette.blackGray, thickness = AppDimensions.bw1)

                Text(
                    text = monthShort,
                    color = Palette.blackGray,
                    fontSize = AppTextSizes.t14,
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
                                    val isAfterLimit = date.isAfter(maxDate)
                                    val isSelected = date == validDate

                                    val cellBg = when {
                                        isSelected -> Palette.primary
                                        isToday -> Palette.blackGray
                                        isPast || isAfterLimit -> Palette.lightGray
                                        else -> Color.Transparent
                                    }

                                    val textColor = when {
                                        isSelected || isToday -> Palette.white
                                        isPast || isAfterLimit -> Palette.gray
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
                                            .clickable(enabled = !isPast && !isToday && !isAfterLimit) {
                                                onDateSelected(date)
                                            }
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

@Preview(showBackground = true)
@Composable
private fun DatePickerPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p16),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
        ) {
            DatePicker(
                date = null,
                onDateSelected = {}
            )
            DatePicker(
                date = LocalDate.now().plusDays(3),
                onDateSelected = {}
            )
        }
    }
}