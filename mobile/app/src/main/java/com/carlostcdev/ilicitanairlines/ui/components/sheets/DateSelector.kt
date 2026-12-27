package com.carlostcdev.ilicitanairlines.ui.components.sheets

import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.sheets.enums.DateSelectorType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.Year
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.launch

private const val WINDOW_RADIUS_MONTHS = 1200L
private const val MAX_WINDOW_MONTHS = WINDOW_RADIUS_MONTHS * 2L + 1L

private class MonthScrollRequest(val month: YearMonth)

private fun YearMonth.toEpochMonth(): Long = year.toLong() * 12L + (monthValue - 1)

private fun epochMonthToYearMonth(epoch: Long): YearMonth =
    YearMonth.of(Math.floorDiv(epoch, 12L).toInt(), Math.floorMod(epoch, 12L).toInt() + 1)

private fun YearMonth.displayName(locale: Locale) = month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
    .replaceFirstChar { it.titlecase(locale) }

private fun LazyListLayoutInfo.mostVisibleIndex(): Int? {
    val items = visibleItemsInfo
    if (items.isEmpty()) return null
    val viewportStart = viewportStartOffset
    val viewportEnd = viewportEndOffset
    val viewportCenter = (viewportStart + viewportEnd) / 2f
    var bestIndex = items[0].index
    var bestVisible = -1
    var bestDistance = Float.MAX_VALUE
    for (index in items.indices) {
        val item = items[index]
        val visibleTop = maxOf(item.offset, viewportStart)
        val visibleBottom = minOf(item.offset + item.size, viewportEnd)
        val visible = (visibleBottom - visibleTop).coerceAtLeast(0)
        val itemCenter = item.offset + item.size / 2f
        val distance = abs(itemCenter - viewportCenter)
        if (visible > bestVisible || (visible == bestVisible && distance < bestDistance)) {
            bestVisible = visible
            bestDistance = distance
            bestIndex = item.index
        }
    }
    return bestIndex
}

@Composable
fun DateSelector(
    type: DateSelectorType,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    initialDate: LocalDate? = null,
    initialEndDate: LocalDate? = null,
    minDate: LocalDate = LocalDate.MIN,
    maxDate: LocalDate = LocalDate.MAX,
    minRangeDays: Int = 1,
    maxRangeDays: Int? = null,
    allowToday: Boolean = true,
    label: String = stringResource(R.string.date_sheet_single),
    onConfirm: (startDate: LocalDate, endDate: LocalDate?) -> Unit
) {
    val today = remember { LocalDate.now() }
    val rules = remember(type, minDate, maxDate, minRangeDays, maxRangeDays, allowToday, today) {
        DateRules(
            range = type == DateSelectorType.DATE_RANGE,
            min = if (type == DateSelectorType.NONE) LocalDate.MIN else minDate,
            max = if (type == DateSelectorType.NONE) LocalDate.MAX else maxDate,
            minDays = minRangeDays,
            maxDays = maxRangeDays,
            excluded = if (type == DateSelectorType.NONE || allowToday) null else today
        )
    }

    val isPreview = LocalInspectionMode.current
    val currentOnConfirm by rememberUpdatedState(onConfirm)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    var dismissRequested by remember { mutableStateOf(false) }
    var pendingConfirm by remember { mutableStateOf<Pair<LocalDate, LocalDate?>?>(null) }

    val sheetContent: @Composable () -> Unit = {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val safeHeight = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
            val dismissVelocity = with(density) { 900.dp.toPx() }
            val scope = rememberCoroutineScope()
            val progress = remember { Animatable(if (isPreview) 0f else 1f) }
            var closing by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                if (!isPreview) progress.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
            }

            LaunchedEffect(dismissRequested) {
                if (dismissRequested && !closing) {
                    closing = true
                    if (!isPreview) progress.animateTo(1f, tween(220, easing = FastOutLinearInEasing))
                    pendingConfirm?.let { [start, end] -> currentOnConfirm(start, end) }
                    currentOnDismiss()
                }
            }

            val dragModifier = Modifier.pointerInput(safeHeight, dismissVelocity) {
                val velocityTracker = VelocityTracker()
                var totalDrag = 0f
                fun restore() {
                    if (!closing) scope.launch {
                        progress.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                    }
                }

                detectVerticalDragGestures(
                    onDragStart = {
                        totalDrag = 0f
                        velocityTracker.resetTracking()
                    },
                    onVerticalDrag = { change, dragAmount ->
                        if (closing) return@detectVerticalDragGestures
                        change.consume()
                        totalDrag += dragAmount
                        velocityTracker.addPosition(change.uptimeMillis, Offset(0f, totalDrag))
                        val next = (progress.value + dragAmount / safeHeight).coerceIn(0f, 1f)
                        scope.launch { progress.snapTo(next) }
                    },
                    onDragEnd = {
                        if (closing) return@detectVerticalDragGestures
                        val velocityY = velocityTracker.calculateVelocity().y
                        if (progress.value >= 0.22f || velocityY >= dismissVelocity) {
                            dismissRequested = true
                        } else restore()
                    },
                    onDragCancel = ::restore
                )
            }

            val topGap = 40.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Palette.transparentBlack)
                    .consumeWindowInsets(PaddingValues(top = topGap))
                    .graphicsLayer { translationY = progress.value * safeHeight }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(topGap)
                        .then(dragModifier)
                        .padding(bottom = AppSpacing.p4),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(AppDimensions.ic40, AppSpacing.p4)
                            .background(Palette.lightGray, CircleShape)
                    )
                }

                key(type, rules, initialDate, initialEndDate) {
                    CalendarSheet(
                        label = label,
                        rules = rules,
                        today = today,
                        initialDate = initialDate,
                        initialEndDate = initialEndDate,
                        isPreview = isPreview,
                        headerDragModifier = dragModifier,
                        onDismiss = { dismissRequested = true },
                        onConfirm = { start, end ->
                            pendingConfirm = start to end
                            dismissRequested = true
                        }
                    )
                }
            }
        }
    }

    if (isPreview) {
        sheetContent()
    } else {
        Dialog(
            onDismissRequest = { dismissRequested = true },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            val view = LocalView.current
            DisposableEffect(view) {
                val window = (view.parent as? DialogWindowProvider)?.window
                if (window != null) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = false
                    controller.isAppearanceLightNavigationBars = true
                }
                onDispose { }
            }
            sheetContent()
        }
    }
}

@Immutable
private data class DateRules(
    val range: Boolean,
    val min: LocalDate,
    val max: LocalDate,
    val minDays: Int,
    val maxDays: Int?,
    val excluded: LocalDate?
) {
    init {
        require(min <= max) { "minDate must be on or before maxDate" }
        if (range) {
            require(minDays >= 1) { "minRangeDays must be positive" }
            require(maxDays == null || maxDays >= minDays) { "maxRangeDays must be at least minRangeDays" }
        }
    }

    val minMonth = YearMonth.from(min)
    val maxMonth = YearMonth.from(max)
    private val firstMonth = minMonth.toEpochMonth()
    private val lastMonth = maxMonth.toEpochMonth()
    val windowCount = minOf(MAX_WINDOW_MONTHS, lastMonth - firstMonth + 1).toInt()

    private val lastEpoch = max.toEpochDay()
    private val excludedEpoch = excluded?.takeIf { it <= max }?.toEpochDay()

    fun windowStart(anchor: Long) =
        (anchor - WINDOW_RADIUS_MONTHS).coerceIn(firstMonth, lastMonth - windowCount + 1)

    fun firstYearOfPage(year: Int): Int {
        val anchor = if (min == LocalDate.MIN) 0 else minMonth.year
        return (year - Math.floorMod(year - anchor, 12)).coerceIn(Year.MIN_VALUE, Year.MAX_VALUE - 11)
    }

    fun canStart(date: LocalDate): Boolean {
        if (date !in min..max || date == excluded) return false
        if (!range) return true
        val day = date.toEpochDay()
        val limit = if (excludedEpoch != null && day < excludedEpoch) excludedEpoch - 1 else lastEpoch
        return limit - day + 1 >= minDays
    }

    fun canEnd(start: LocalDate, end: LocalDate): Boolean {
        if (!range || start < min || end < start || end > max) return false
        if (excluded != null && excluded >= start && excluded <= end) return false
        val days = end.toEpochDay() - start.toEpochDay() + 1
        return days >= minDays && (maxDays == null || days <= maxDays)
    }
}

private enum class CalendarPage(val previousLabel: Int, val nextLabel: Int) {
    DAYS(R.string.date_selector_previous_month, R.string.date_selector_next_month),
    MONTHS(R.string.date_selector_previous_year, R.string.date_selector_next_year),
    YEARS(R.string.date_selector_previous_years, R.string.date_selector_next_years)
}

private enum class RangeSlot { START, END }

@Immutable
private data class CalendarSelection(
    val rules: DateRules,
    val today: LocalDate,
    val start: LocalDate?,
    val end: LocalDate?,
    val slot: RangeSlot
) {
    val canConfirm = start != null && (!rules.range || end != null)

    fun choosingEnd(date: LocalDate) = slot == RangeSlot.END && start != null && date >= start

    fun enabled(date: LocalDate) =
        if (start != null && choosingEnd(date)) rules.canEnd(start, date) else rules.canStart(date)
}

@Composable
private fun CalendarSheet(
    label: String,
    rules: DateRules,
    today: LocalDate,
    initialDate: LocalDate?,
    initialEndDate: LocalDate?,
    isPreview: Boolean,
    headerDragModifier: Modifier,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate?) -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    var start by rememberSaveable { mutableStateOf(initialDate) }
    var end by rememberSaveable { mutableStateOf(initialEndDate) }
    val startDate = remember(start, rules) { start?.takeIf(rules::canStart) }
    val endDate = remember(startDate, end, rules) {
        end?.takeIf { startDate != null && rules.canEnd(startDate, it) }
    }
    var activeSlot by rememberSaveable {
        val needsEnd = rules.range && startDate != null && endDate == null
        mutableStateOf(if (needsEnd) RangeSlot.END else RangeSlot.START)
    }
    val selection = remember(startDate, endDate, activeSlot) {
        val slot = if (rules.range && startDate != null) activeSlot else RangeSlot.START
        CalendarSelection(rules, today, startDate, endDate, slot)
    }
    var month by rememberSaveable {
        mutableStateOf(YearMonth.from(startDate ?: today.coerceIn(rules.min, rules.max)))
    }
    var page by rememberSaveable { mutableStateOf(CalendarPage.DAYS) }
    var firstYear by rememberSaveable { mutableIntStateOf(rules.firstYearOfPage(month.year)) }
    val optionsScroll = rememberScrollState()

    var windowAnchor by rememberSaveable { mutableLongStateOf(month.toEpochMonth()) }
    val windowStart = rules.windowStart(windowAnchor)
    var scrollRequest by remember { mutableStateOf<MonthScrollRequest?>(null) }

    fun navigateToMonth(target: YearMonth, animate: Boolean) {
        val clamped = target.coerceIn(rules.minMonth, rules.maxMonth)
        val epoch = clamped.toEpochMonth()
        month = clamped
        scrollRequest = when {
            epoch !in windowStart until windowStart + rules.windowCount -> {
                windowAnchor = epoch
                null
            }
            animate && page == CalendarPage.DAYS -> MonthScrollRequest(clamped)
            else -> null
        }
    }

    val topShape = RoundedCornerShape(topStart = AppSpacing.p20, topEnd = AppSpacing.p20)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(topShape)
            .background(Palette.primary)
            .statusBarsPadding()
    ) {
        CalendarHeader(
            label = label,
            selection = selection,
            locale = locale,
            dragModifier = headerDragModifier,
            onSlotClick = { slot ->
                if (slot == RangeSlot.START || startDate != null) {
                    activeSlot = slot
                    val target = if (slot == RangeSlot.START) startDate else endDate ?: startDate
                    target?.let { navigateToMonth(YearMonth.from(it), animate = true) }
                }
                page = CalendarPage.DAYS
            },
            onDismiss = onDismiss
        )

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .clip(topShape)
                .background(Palette.white)
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .padding(start = AppSpacing.p16, end = AppSpacing.p16, top = AppSpacing.p12)
            ) {
                CalendarNavigation(
                    month = month,
                    page = page,
                    firstYear = firstYear,
                    rules = rules,
                    locale = locale,
                    onPageChange = { target ->
                        if (target != CalendarPage.DAYS) scrollRequest = null
                        if (target == CalendarPage.YEARS) firstYear = rules.firstYearOfPage(month.year)
                        page = target
                    },
                    onMove = { step ->
                        when (page) {
                            CalendarPage.DAYS -> navigateToMonth(month.plusMonths(step.toLong()), animate = true)
                            CalendarPage.MONTHS -> month = month.plusYears(step.toLong())
                                .coerceIn(rules.minMonth, rules.maxMonth)
                            CalendarPage.YEARS -> firstYear = (firstYear + step * 12)
                                .coerceIn(Year.MIN_VALUE, Year.MAX_VALUE - 11)
                        }
                    }
                )
                if (page == CalendarPage.DAYS) {
                    CalendarWeekdayHeader(locale)
                    CalendarDaysList(
                        selectedMonth = month,
                        windowStart = windowStart,
                        scrollRequest = scrollRequest,
                        selection = selection,
                        locale = locale,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        onVisibleMonthChange = { visible -> month = visible },
                        onSelect = { date ->
                            if (selection.choosingEnd(date)) {
                                end = date
                                activeSlot = RangeSlot.START
                            } else {
                                start = date
                                end = null
                                if (rules.range) activeSlot = RangeSlot.END
                            }
                        }
                    )
                } else {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth()
                            .then(if (isPreview) Modifier else Modifier.verticalScroll(optionsScroll))
                            .padding(bottom = AppSpacing.p12)
                    ) {
                        CalendarOptions(
                            month = month,
                            today = today,
                            years = page == CalendarPage.YEARS,
                            firstYear = firstYear,
                            rules = rules,
                            locale = locale,
                            onSelect = { selected ->
                                navigateToMonth(selected, animate = false)
                                page = if (page == CalendarPage.YEARS) CalendarPage.MONTHS else CalendarPage.DAYS
                            }
                        )
                    }
                }
            }
            TicketPerforationDivider(modifier = Modifier.padding(horizontal = AppSpacing.p16))
            Row(
                modifier = Modifier.fillMaxWidth().background(Palette.white)
                    .navigationBarsPadding()
                    .padding(start = AppSpacing.p16, end = AppSpacing.p16, bottom = AppSpacing.p12, top = AppSpacing.p4),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SheetActionButton(
                    label = stringResource(R.string.date_selector_reset),
                    enabled = startDate != null,
                    onClick = {
                        start = null
                        end = null
                        activeSlot = RangeSlot.START
                        scrollRequest = null
                        page = CalendarPage.DAYS
                    }
                )
                AppButton(
                    label = stringResource(R.string.date_selector_apply),
                    modifier = Modifier.weight(1f),
                    enabled = selection.canConfirm && page == CalendarPage.DAYS,
                    onClick = { startDate?.let { onConfirm(it, endDate) } }
                )
            }
        }
    }
}

@Composable
private fun CalendarHeader(
    label: String,
    selection: CalendarSelection,
    locale: Locale,
    dragModifier: Modifier,
    onSlotClick: (RangeSlot) -> Unit,
    onDismiss: () -> Unit
) {
    val startLabel = stringResource(R.string.date_selector_start)
    val endLabel = stringResource(R.string.date_selector_end)
    val dateLabel = stringResource(R.string.date_selector_date)

    Column(
        modifier = Modifier.fillMaxWidth()
            .then(dragModifier)
            .padding(start = AppSpacing.p16, end = AppSpacing.p16, top = AppSpacing.p8, bottom = AppSpacing.p16)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = Palette.white,
                fontSize = AppTextSizes.t18,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(AppSpacing.p8))
            SheetIconButton(
                icon = R.drawable.ic_close,
                contentDescription = stringResource(R.string.date_selector_close),
                iconSize = AppDimensions.ic30,
                onClick = onDismiss
            )
        }

        Spacer(modifier = Modifier.height(AppSpacing.p8))

        if (selection.rules.range) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                RangeSlot.entries.forEach { slot ->
                    val first = slot == RangeSlot.START
                    if (!first) {
                        Box(
                            modifier = Modifier.size(28.dp).background(Palette.white, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier.size(AppDimensions.ic18).rotate(180f)
                            )
                        }
                    }
                    RangeTicketCard(
                        label = if (first) startLabel else endLabel,
                        date = if (first) selection.start else selection.end,
                        active = selection.slot == slot,
                        enabled = first || selection.start != null,
                        locale = locale,
                        modifier = Modifier.weight(1f),
                        onClick = { onSlotClick(slot) }
                    )
                }
            }
        } else {
            SingleDateTicketCard(
                label = dateLabel,
                date = selection.start,
                locale = locale,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}

@Composable
private fun LocalDate?.ticketText(pattern: String, locale: Locale): String? {
    val formatter = remember(pattern, locale) { DateTimeFormatter.ofPattern(pattern, locale) }
    return remember(this, formatter) { this?.format(formatter)?.removeSuffix(".") }
}

@Composable
private fun RangeTicketCard(
    label: String,
    date: LocalDate?,
    active: Boolean,
    enabled: Boolean,
    locale: Locale,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val formatted = date.ticketText("d MMM", locale)
    val weekday = date.ticketText("EEE", locale)?.uppercase(locale)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val container = when {
        active -> Palette.white
        pressed && enabled -> Palette.silverGray
        else -> Palette.lightGray
    }

    Column(
        modifier = modifier.heightIn(min = 68.dp).clip(AppShapes.b10)
            .background(container)
            .calendarClick(interaction, enabled, onClick = onClick)
            .padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p8),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
            ) {
                SheetText(
                    text = label.uppercase(locale),
                    weight = FontWeight.Bold,
                    color = if (active) Palette.primary else Palette.lightBlack
                )
            }
            if (date != null) SheetText(date.year.toString(), overflow = TextOverflow.Clip)
        }

        if (formatted != null && weekday != null) {
            SheetText(formatted, AppTextSizes.t20, FontWeight.Bold, Palette.black)
            SheetText(weekday, overflow = TextOverflow.Clip)
        } else {
            SheetText(stringResource(R.string.date_selector_pick), AppTextSizes.t14)
        }
    }
}

@Composable
private fun SheetText(
    text: String,
    size: TextUnit = AppTextSizes.t12,
    weight: FontWeight = FontWeight.Medium,
    color: Color = Palette.lightBlack,
    modifier: Modifier = Modifier,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = size,
        fontWeight = weight,
        color = color,
        maxLines = 1,
        overflow = overflow
    )
}

@Composable
private fun SingleDateTicketCard(label: String, date: LocalDate?, locale: Locale, modifier: Modifier) {
    val formatted = date.ticketText("d MMM uuuu", locale)
    val weekday = date.ticketText("EEE", locale)?.uppercase(locale)

    Row(
        modifier = modifier.fillMaxWidth().clip(AppShapes.b10)
            .background(Palette.white)
            .clipToBounds()
            .padding(horizontal = AppSpacing.p20, vertical = AppSpacing.p12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
        ) {
            Text(
                text = label.uppercase(locale),
                fontSize = AppTextSizes.t12,
                fontWeight = FontWeight.Bold,
                color = Palette.primary,
                letterSpacing = 0.8.sp
            )
            SheetText(
                text = formatted ?: stringResource(R.string.date_selector_pick),
                size = AppTextSizes.t20,
                weight = if (date == null) FontWeight.Medium else FontWeight.Bold,
                color = if (date == null) Palette.lightBlack else Palette.black
            )
        }
        if (weekday != null) {
            Spacer(modifier = Modifier.width(AppSpacing.p8))
            SheetText(
                text = weekday,
                weight = FontWeight.Bold,
                overflow = TextOverflow.Clip,
                modifier = Modifier.clip(AppShapes.b10).background(Palette.lightGray)
                    .padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p8)
            )
        }
    }
}

@Composable
private fun CalendarNavigation(
    month: YearMonth,
    page: CalendarPage,
    firstYear: Int,
    rules: DateRules,
    locale: Locale,
    onPageChange: (CalendarPage) -> Unit,
    onMove: (Int) -> Unit
) {
    val minYear = rules.minMonth.year
    val maxYear = rules.maxMonth.year
    val previous = when (page) {
        CalendarPage.DAYS -> month > rules.minMonth
        CalendarPage.MONTHS -> month.year > minYear
        CalendarPage.YEARS -> firstYear > minYear
    }
    val next = when (page) {
        CalendarPage.DAYS -> month < rules.maxMonth
        CalendarPage.MONTHS -> month.year < maxYear
        CalendarPage.YEARS -> firstYear + 11 < maxYear
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        SheetIconButton(
            icon = R.drawable.ic_arrow_back,
            contentDescription = stringResource(page.previousLabel),
            enabled = previous,
            onClick = { onMove(-1) }
        )

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (page == CalendarPage.YEARS) {
                val rangeStart = maxOf(firstYear, minYear).toString()
                val rangeEnd = minOf(firstYear + 11, maxYear).toString()
                CalendarMenuPill(
                    text = stringResource(R.string.date_selector_years, rangeStart, rangeEnd),
                    description = stringResource(R.string.date_selector_days),
                    expanded = true,
                    onClick = { onPageChange(CalendarPage.DAYS) }
                )
            } else {
                val monthName = remember(month, locale) { month.displayName(locale) }
                val monthsOpen = page == CalendarPage.MONTHS
                CalendarMenuPill(
                    text = monthName,
                    description = stringResource(
                        if (monthsOpen) R.string.date_selector_days else R.string.date_selector_month
                    ),
                    expanded = monthsOpen,
                    modifier = Modifier.weight(1f, fill = false),
                    onClick = { onPageChange(if (monthsOpen) CalendarPage.DAYS else CalendarPage.MONTHS) }
                )
                if (minYear == maxYear) {
                    Box(
                        modifier = Modifier.heightIn(min = AppDimensions.s48)
                            .padding(horizontal = AppSpacing.p12),
                        contentAlignment = Alignment.Center
                    ) {
                        SheetText(
                            text = month.year.toString(),
                            size = AppTextSizes.t16,
                            weight = FontWeight.SemiBold,
                            color = Palette.black,
                            overflow = TextOverflow.Clip
                        )
                    }
                } else {
                    CalendarMenuPill(
                        text = month.year.toString(),
                        description = stringResource(R.string.date_selector_year),
                        expanded = false,
                        onClick = { onPageChange(CalendarPage.YEARS) }
                    )
                }
            }
        }

        SheetIconButton(
            icon = R.drawable.ic_arrow_back,
            contentDescription = stringResource(page.nextLabel),
            enabled = next,
            iconRotation = 180f,
            onClick = { onMove(1) }
        )
    }
}

@Composable
private fun CalendarMenuPill(
    text: String,
    description: String,
    expanded: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Row(
        modifier = modifier.heightIn(min = AppDimensions.s48).clip(AppShapes.b10)
            .then(if (pressed) Modifier.background(Palette.lightGray) else Modifier)
            .calendarClick(interaction, label = description, onClick = onClick)
            .padding(horizontal = AppSpacing.p12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f, fill = false),
            textAlign = TextAlign.Center,
            color = if (expanded) Palette.primary else Palette.black,
            fontWeight = FontWeight.SemiBold,
            fontSize = AppTextSizes.t16,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            painter = painterResource(R.drawable.ic_drop_down),
            contentDescription = null,
            tint = Palette.primary,
            modifier = Modifier.size(AppDimensions.ic18).rotate(if (expanded) 180f else 0f)
        )
    }
}

@Composable
private fun CalendarOptions(
    month: YearMonth,
    today: LocalDate,
    years: Boolean,
    firstYear: Int,
    rules: DateRules,
    locale: Locale,
    onSelect: (YearMonth) -> Unit
) {
    val currentMonth = remember(today) { YearMonth.from(today) }
    val labels = remember(years, firstYear, locale) {
        if (years) List(12) { (firstYear + it).toString() }
        else Month.entries.map {
            it.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                .removeSuffix(".").replaceFirstChar { c -> c.titlecase(locale) }
        }
    }

    Column(
        modifier = Modifier.padding(vertical = AppSpacing.p8),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
    ) {
        repeat(4) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                repeat(3) { column ->
                    val index = row * 3 + column
                    val year = firstYear + index
                    val option = when {
                        !years -> month.withMonth(index + 1)
                        year !in rules.minMonth.year..rules.maxMonth.year -> null
                        else -> month.withYear(year).coerceIn(rules.minMonth, rules.maxMonth)
                    }
                    CalendarOption(
                        label = labels[index],
                        selected = option == month,
                        enabled = option != null && option >= rules.minMonth && option <= rules.maxMonth,
                        isCurrent = if (years) year == today.year else option == currentMonth,
                        modifier = Modifier.weight(1f),
                        onClick = { if (option != null) onSelect(option) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    isCurrent: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val background = when {
        selected -> Palette.primary
        !enabled || pressed -> Palette.lightGray
        else -> Palette.white
    }
    val border = when {
        selected || !enabled -> Modifier
        isCurrent -> Modifier.border(1.5.dp, Palette.primary, AppShapes.b10)
        else -> Modifier.border(AppDimensions.bw1, Palette.silverGray, AppShapes.b10)
    }

    Box(
        modifier = modifier.heightIn(min = AppDimensions.s56).clip(AppShapes.b10)
            .background(background)
            .then(border)
            .calendarSelectable(interaction, selected, enabled, onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = AppTextSizes.t16,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (selected || isCurrent) FontWeight.Bold else FontWeight.Medium,
            color = when {
                selected -> Palette.white
                !enabled -> Palette.gray
                isCurrent -> Palette.primary
                else -> Palette.black
            }
        )
    }
}

@Composable
private fun CalendarWeekdayHeader(locale: Locale) {
    val weekdays = remember(locale) {
        DayOfWeek.entries.map { it.getDisplayName(TextStyle.SHORT, locale).removeSuffix(".").uppercase(locale) }
    }
    TicketPerforationDivider()
    Row(
        modifier = Modifier.fillMaxWidth().clip(AppShapes.b10)
            .background(Palette.transparent)
            .padding(vertical = AppSpacing.p8)
    ) {
        weekdays.forEach { label ->
            Text(
                text = label,
                modifier = Modifier.weight(1f).clearAndSetSemantics { },
                textAlign = TextAlign.Center,
                color = Palette.lightBlack,
                fontSize = AppTextSizes.t14,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CalendarDaysList(
    selectedMonth: YearMonth,
    windowStart: Long,
    scrollRequest: MonthScrollRequest?,
    selection: CalendarSelection,
    locale: Locale,
    modifier: Modifier = Modifier,
    onVisibleMonthChange: (YearMonth) -> Unit,
    onSelect: (LocalDate) -> Unit
) {
    val todayLabel = stringResource(R.string.date_selector_today)
    val startLabel = stringResource(R.string.date_selector_start)
    val endLabel = stringResource(R.string.date_selector_end)
    val labels = remember(locale, todayLabel, startLabel, endLabel) {
        DayLabels(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale), todayLabel, startLabel, endLabel)
    }
    val currentOnVisibleMonthChange by rememberUpdatedState(onVisibleMonthChange)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val selectDate: (LocalDate) -> Unit = remember { { date -> currentOnSelect(date) } }
    val windowCount = selection.rules.windowCount

    key(windowStart) {
        fun indexOf(month: YearMonth) = (month.toEpochMonth() - windowStart).coerceIn(0L, windowCount - 1L).toInt()

        val listState = rememberLazyListState(initialFirstVisibleItemIndex = indexOf(selectedMonth))
        var activeScroll by remember { mutableStateOf<MonthScrollRequest?>(null) }

        LaunchedEffect(scrollRequest) {
            val request = scrollRequest ?: return@LaunchedEffect
            val targetIndex = indexOf(request.month)
            val currentIndex = listState.firstVisibleItemIndex
            activeScroll = request
            try {
                if (abs(targetIndex - currentIndex) > 18) {
                    listState.scrollToItem(targetIndex)
                } else {
                    listState.animateScrollToItem(targetIndex)
                }
            } finally {
                if (activeScroll === request) activeScroll = null
            }
        }

        LaunchedEffect(listState, windowStart) {
            var allowSync = false
            snapshotFlow {
                if (activeScroll != null) null
                else listState.isScrollInProgress to listState.layoutInfo.mostVisibleIndex()
            }.collect { position ->
                if (position == null) {
                    allowSync = false
                    return@collect
                }
                val [scrolling, index] = position
                if (scrolling) allowSync = true
                if (allowSync && index != null) currentOnVisibleMonthChange(epochMonthToYearMonth(windowStart + index))
            }
        }

        LazyColumn(
            state = listState,
            modifier = modifier,
            contentPadding = PaddingValues(top = AppSpacing.p4, bottom = AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            items(count = windowCount, key = { windowStart + it }) { index ->
                val itemMonth = remember(windowStart, index) { epochMonthToYearMonth(windowStart + index) }
                val isSelectedMonth = itemMonth == selectedMonth
                val monthTitle = remember(itemMonth, locale) { "${itemMonth.displayName(locale)} ${itemMonth.year}" }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(top = AppSpacing.p12, bottom = AppSpacing.p4)
                            .semantics { heading() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                    ) {
                        SheetText(
                            text = monthTitle,
                            size = AppTextSizes.t14,
                            weight = if (isSelectedMonth) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelectedMonth) Palette.primary else Palette.lightBlack
                        )
                    }
                    CalendarMonthGrid(itemMonth, selection, labels, selectDate)
                }
            }
        }
    }
}

@Immutable
private data class DayLabels(
    val formatter: DateTimeFormatter,
    val today: String,
    val start: String,
    val end: String
)

@Composable
private fun CalendarMonthGrid(
    month: YearMonth,
    selection: CalendarSelection,
    labels: DayLabels,
    onSelect: (LocalDate) -> Unit
) {
    val dates = remember(month) { List(month.lengthOfMonth()) { month.atDay(it + 1) } }
    val start = selection.start
    val end = selection.end
    val offset = dates.first().dayOfWeek.value - DayOfWeek.MONDAY.value
    val rows = (offset + dates.size + 6) / 7

    repeat(rows) { row ->
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = AppDimensions.s48),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val cell = Modifier.weight(1f).heightIn(min = AppDimensions.s48)
            repeat(7) { column ->
                val index = row * 7 + column - offset
                val date = dates.getOrNull(index)
                if (date == null) {
                    Spacer(modifier = cell)
                } else {
                    val inRange = start != null && end != null && date >= start && date <= end
                    val band = if (inRange && start != end) rangeBand(
                        previous = date != start && column > 0 && index > 0,
                        next = date != end && column < 6 && index < dates.lastIndex,
                        edge = date == start || date == end
                    ) else Modifier
                    CalendarDay(
                        date = date,
                        labels = labels,
                        isToday = date == selection.today,
                        isExcluded = date == selection.rules.excluded,
                        isStart = date == start,
                        isEnd = date == end,
                        inRange = inRange,
                        range = selection.rules.range,
                        isEnabled = selection.enabled(date),
                        modifier = cell.then(band),
                        onSelect = onSelect
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDay(
    date: LocalDate,
    labels: DayLabels,
    isToday: Boolean,
    isExcluded: Boolean,
    isStart: Boolean,
    isEnd: Boolean,
    inRange: Boolean,
    range: Boolean,
    isEnabled: Boolean,
    modifier: Modifier,
    onSelect: (LocalDate) -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed = interaction.collectIsPressedAsState().value && isEnabled
    val isEdge = isStart || isEnd
    val fullDate = remember(date, labels) { date.format(labels.formatter) }
    val description = if (!isToday && !isEdge) fullDate else buildString {
        append(fullDate)
        if (isToday) append(", ").append(labels.today)
        if (range && isStart) append(", ").append(labels.start)
        if (isEnd) append(", ").append(labels.end)
    }

    Box(
        modifier = modifier
            .calendarSelectable(interaction, isEdge || inRange, isEnabled) { onSelect(date) }
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        val todayColor = if (inRange) Palette.white else Palette.primary
        val circleModifier = when {
            !isEnabled -> Modifier.background(Palette.lightGray, CircleShape)
            range && isStart && isEnd -> Modifier
                .border(1.5.dp, Palette.primary, CircleShape)
                .padding(2.dp)
                .background(Palette.primary, CircleShape)
            isEdge -> Modifier.background(Palette.primary, CircleShape)
            pressed -> Modifier.background(Palette.lightGray, CircleShape)
            isToday -> Modifier.border(1.5.dp, todayColor, CircleShape)
            else -> Modifier
        }

        Column(
            modifier = Modifier.widthIn(max = AppDimensions.ic40).fillMaxWidth()
                .aspectRatio(1f)
                .then(circleModifier)
                .then(if (isExcluded && !isEdge) excludedDay else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                modifier = Modifier.clearAndSetSemantics { },
                fontWeight = when {
                    isEdge -> FontWeight.Bold
                    inRange || isToday -> FontWeight.SemiBold
                    else -> FontWeight.Normal
                },
                color = when {
                    !isEnabled -> Palette.darkGray
                    isEdge -> Palette.white
                    inRange && !pressed -> Palette.white
                    isToday -> Palette.primary
                    else -> Palette.black
                },
                fontSize = AppTextSizes.t14,
                maxLines = 1
            )
            if (isToday && !isEdge && isEnabled) {
                val dot = if (pressed) Palette.primary else todayColor
                Spacer(modifier = Modifier.size(4.dp).background(dot, CircleShape))
            }
        }
    }
}

private val selectionDot = Modifier.size(6.dp).background(Palette.primary, CircleShape)

private val excludedDay = Modifier.drawBehind {
    val inset = size.minDimension * 0.24f
    drawLine(
        color = Palette.silverGray,
        start = Offset(inset, size.height - inset),
        end = Offset(size.width - inset, inset),
        strokeWidth = AppDimensions.bw1.toPx(),
        cap = StrokeCap.Round
    )
}

private fun rangeBand(previous: Boolean, next: Boolean, edge: Boolean) = when {
    previous && next -> middleBand
    previous -> lastBand
    next -> firstBand
    edge -> Modifier
    else -> isolatedBand
}

private val isolatedBand = Modifier.drawBehind {
    drawCircle(Palette.primary, minOf(size.width, AppDimensions.ic40.toPx()) / 2f)
}

private val middleBand = band(previous = true, next = true)
private val firstBand = band(previous = false, next = true)
private val lastBand = band(previous = true, next = false)

private fun band(previous: Boolean, next: Boolean): Modifier = Modifier.drawWithCache {
    val rtl = layoutDirection == LayoutDirection.Rtl
    val left = if (rtl) next else previous
    val right = if (rtl) previous else next
    val height = minOf(size.width, AppDimensions.ic40.toPx())
    val top = (size.height - height) / 2f
    val inset = (size.width - height) / 2f
    val radius = CornerRadius(height / 2f, height / 2f)
    val startRadius = if (left) CornerRadius.Zero else radius
    val endRadius = if (right) CornerRadius.Zero else radius
    val shape = RoundRect(
        left = if (left) 0f else inset,
        top = top,
        right = if (right) size.width else (size.width + height) / 2f,
        bottom = top + height,
        topLeftCornerRadius = startRadius,
        topRightCornerRadius = endRadius,
        bottomRightCornerRadius = endRadius,
        bottomLeftCornerRadius = startRadius
    )
    val path = Path().apply { addRoundRect(shape) }
    onDrawBehind { drawPath(path, Palette.primary) }
}

private fun Modifier.calendarClick(
    interaction: MutableInteractionSource,
    enabled: Boolean = true,
    label: String? = null,
    onClick: () -> Unit
) = clickable(
    interactionSource = interaction,
    indication = null,
    enabled = enabled,
    role = Role.Button,
    onClickLabel = label,
    onClick = onClick
)

private fun Modifier.calendarSelectable(
    interaction: MutableInteractionSource,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) = selectable(
    selected = selected,
    interactionSource = interaction,
    indication = null,
    enabled = enabled,
    role = Role.Button,
    onClick = onClick
)

@Composable
private fun TicketPerforationDivider(
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier.fillMaxWidth().height(AppSpacing.p20)
            .background(Palette.white)
            .clipToBounds()
            .drawWithCache {
                val dash = AppSpacing.p8.toPx()
                val effect = PathEffect.dashPathEffect(floatArrayOf(dash, AppSpacing.p4.toPx()), 0f)
                onDrawBehind {
                    drawLine(
                        color = Palette.silverGray,
                        start = Offset(0f, center.y),
                        end = Offset(size.width, center.y),
                        strokeWidth = AppDimensions.bw1.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = effect
                    )
                }
            }
    )
}

@Composable
private fun SheetIconButton(
    icon: Int,
    contentDescription: String,
    enabled: Boolean = true,
    iconSize: Dp = AppDimensions.ic20,
    iconRotation: Float = 0f,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val iconTint = when {
        !enabled -> Palette.silverGray
        icon != R.drawable.ic_close -> Palette.black
        pressed -> Palette.primary
        else -> Palette.white
    }

    Box(
        modifier = Modifier.sizeIn(minWidth = AppDimensions.s48, minHeight = AppDimensions.s48)
            .calendarClick(interaction, enabled, contentDescription, onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(AppDimensions.ic40).clip(CircleShape)
                .then(if (pressed && enabled) Modifier.background(Palette.lightGray) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize).rotate(iconRotation)
            )
        }
    }
}

@Composable
private fun SheetActionButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val backgroundColor = if (pressed && enabled) Palette.silverGray else Palette.lightGray

    Box(
        modifier = Modifier.heightIn(min = AppDimensions.s48).clip(AppShapes.b10)
            .background(backgroundColor)
            .calendarClick(interaction, enabled, onClick = onClick)
            .padding(horizontal = AppSpacing.p16),
        contentAlignment = Alignment.Center
    ) {
        SheetText(
            text = label,
            size = AppTextSizes.t14,
            weight = FontWeight.SemiBold,
            color = if (enabled) Palette.primary else Palette.gray,
            overflow = TextOverflow.Clip
        )
    }
}

@Preview(name = "Intervalo", locale = "es-rES", widthDp = 392, heightDp = 760, showBackground = true)
@Composable
private fun DateSelectorRangePreview() {
    IlicitanAirlinesTheme {
        DateSelector(
            type = DateSelectorType.DATE_RANGE,
            onDismiss = {},
            initialDate = LocalDate.of(2027, 6, 10),
            initialEndDate = LocalDate.of(2027, 6, 22),
            minDate = LocalDate.of(2027, 6, 4),
            maxDate = LocalDate.of(2027, 12, 31),
            onConfirm = { _, _ -> }
        )
    }
}

@Preview(name = "Fecha", locale = "es-rES", widthDp = 360, heightDp = 720, showBackground = true)
@Composable
private fun DateSelectorDatePreview() {
    IlicitanAirlinesTheme {
        DateSelector(
            type = DateSelectorType.DATE,
            onDismiss = {},
            initialDate = LocalDate.of(2027, 5, 15),
            minDate = LocalDate.of(2027, 5, 5),
            maxDate = LocalDate.of(2027, 5, 22),
            onConfirm = { _, _ -> }
        )
    }
}

@Preview(name = "Sin límites", locale = "es-rES", widthDp = 360, heightDp = 720, showBackground = true)
@Composable
private fun DateSelectorFreePreview() {
    IlicitanAirlinesTheme {
        DateSelector(
            type = DateSelectorType.NONE,
            onDismiss = {},
            initialDate = LocalDate.of(2000, 2, 29),
            minDate = LocalDate.of(2027, 1, 1),
            maxDate = LocalDate.of(2027, 12, 31),
            onConfirm = { _, _ -> }
        )
    }
}



