package com.carlostcdev.ilicitanairlines.ui.components.sheets

import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.sheets.enums.DateSelectorType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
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

private const val WINDOW_RADIUS_MONTHS = 1200L
private const val MAX_WINDOW_MONTHS = WINDOW_RADIUS_MONTHS * 2L + 1L

private data class MonthScrollRequest(val id: Int, val month: YearMonth)

private fun YearMonth.toEpochMonth(): Long = year.toLong() * 12L + (monthValue - 1)

private fun epochMonthToYearMonth(epochMonth: Long): YearMonth {
    val mod = ((epochMonth % 12L) + 12L) % 12L
    val year = ((epochMonth - mod) / 12L).toInt()
    return YearMonth.of(year, mod.toInt() + 1)
}

private fun findMostVisibleMonth(layoutInfo: LazyListLayoutInfo, windowStartEpoch: Long): YearMonth? {
    val items = layoutInfo.visibleItemsInfo
    if (items.isEmpty()) return null
    val viewportStart = layoutInfo.viewportStartOffset
    val viewportEnd = layoutInfo.viewportEndOffset
    val viewportCenter = (viewportStart + viewportEnd) / 2f
    var bestIndex = items[0].index
    var bestVisible = -1
    var bestDistance = Float.MAX_VALUE
    for (item in items) {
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
    return epochMonthToYearMonth(windowStartEpoch + bestIndex)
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
                if (!isPreview) {
                    progress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                    )
                }
            }

            LaunchedEffect(dismissRequested) {
                if (dismissRequested && !closing) {
                    closing = true
                    if (!isPreview) {
                        progress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 220, easing = FastOutLinearInEasing)
                        )
                    }
                    pendingConfirm?.let { (start, end) -> currentOnConfirm(start, end) }
                    currentOnDismiss()
                }
            }

            val dragModifier = Modifier.pointerInput(safeHeight, dismissVelocity) {
                val velocityTracker = VelocityTracker()
                var totalDrag = 0f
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
                        } else {
                            scope.launch {
                                progress.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        if (closing) return@detectVerticalDragGestures
                        scope.launch {
                            progress.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                            )
                        }
                    }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationY = progress.value * safeHeight }
            ) {
                key(type, rules, initialDate, initialEndDate) {
                    CalendarSheet(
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
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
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

    val minMonth: YearMonth = YearMonth.from(min)
    val maxMonth: YearMonth = YearMonth.from(max)

    fun firstYearOfPage(year: Int): Int {
        val anchor = if (min == LocalDate.MIN) 0L else minMonth.year.toLong()
        val diff = year.toLong() - anchor
        val mod = ((diff % 12L) + 12L) % 12L
        return (year.toLong() - mod)
            .coerceIn(Year.MIN_VALUE.toLong(), (Year.MAX_VALUE - 11).toLong())
            .toInt()
    }

    fun canStart(date: LocalDate): Boolean {
        if (date !in min..max || date == excluded) return false
        if (!range) return true
        val lastDay = if (excluded != null && excluded > date && excluded <= max) {
            excluded.toEpochDay() - 1
        } else max.toEpochDay()
        return lastDay - date.toEpochDay() + 1 >= minDays
    }

    fun canEnd(start: LocalDate, end: LocalDate): Boolean {
        if (!range || start < min || end < start || end > max) return false
        if (excluded != null && excluded in start..end) return false
        val days = end.toEpochDay() - start.toEpochDay() + 1
        return days >= minDays && (maxDays == null || days <= maxDays)
    }
}

private enum class CalendarPage {
    DAYS,
    MONTHS,
    YEARS
}

private enum class RangeSlot {
    START,
    END
}

@Composable
private fun CalendarSheet(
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
    val startDate = start?.takeIf(rules::canStart)
    val endDate = end?.takeIf { startDate != null && rules.canEnd(startDate, it) }
    var activeSlot by rememberSaveable {
        mutableStateOf(
            if (rules.range && startDate != null && endDate == null) RangeSlot.END else RangeSlot.START
        )
    }
    val currentSlot = if (rules.range && startDate != null) activeSlot else RangeSlot.START
    var month by rememberSaveable {
        mutableStateOf(YearMonth.from(startDate ?: today.coerceIn(rules.min, rules.max)))
    }
    var page by rememberSaveable { mutableStateOf(CalendarPage.DAYS) }
    var firstYear by rememberSaveable { mutableIntStateOf(rules.firstYearOfPage(month.year)) }
    val canConfirm = startDate != null && (!rules.range || endDate != null)
    val optionsScroll = rememberScrollState()

    val minEpoch = rules.minMonth.toEpochMonth()
    val maxEpoch = rules.maxMonth.toEpochMonth()
    val totalMonths = maxEpoch - minEpoch + 1L
    var windowAnchorEpoch by rememberSaveable { mutableLongStateOf(month.toEpochMonth()) }
    val windowStartEpoch = if (totalMonths <= MAX_WINDOW_MONTHS) {
        minEpoch
    } else {
        (windowAnchorEpoch - WINDOW_RADIUS_MONTHS)
            .coerceIn(minEpoch, maxEpoch - (MAX_WINDOW_MONTHS - 1L))
    }
    val windowEndEpoch = if (totalMonths <= MAX_WINDOW_MONTHS) {
        maxEpoch
    } else {
        windowStartEpoch + (MAX_WINDOW_MONTHS - 1L)
    }
    val windowCount = (windowEndEpoch - windowStartEpoch + 1L).toInt()
    var scrollRequest by remember { mutableStateOf<MonthScrollRequest?>(null) }
    var scrollRequestId by remember { mutableIntStateOf(0) }

    fun navigateToMonth(target: YearMonth, animate: Boolean) {
        val clamped = target.coerceIn(rules.minMonth, rules.maxMonth)
        val targetEpoch = clamped.toEpochMonth()
        month = clamped
        if (targetEpoch !in windowStartEpoch..windowEndEpoch) {
            windowAnchorEpoch = targetEpoch
            scrollRequest = null
        } else if (animate && page == CalendarPage.DAYS) {
            scrollRequestId += 1
            scrollRequest = MonthScrollRequest(scrollRequestId, clamped)
        } else {
            scrollRequest = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.primary)
            .statusBarsPadding()
    ) {
        CalendarHeader(
            range = rules.range,
            start = startDate,
            end = endDate,
            activeSlot = currentSlot,
            locale = locale,
            dragModifier = headerDragModifier,
            onSlotClick = { slot ->
                if (slot == RangeSlot.START) {
                    activeSlot = RangeSlot.START
                    if (startDate != null) navigateToMonth(YearMonth.from(startDate), animate = true)
                } else if (startDate != null) {
                    activeSlot = RangeSlot.END
                    navigateToMonth(YearMonth.from(endDate ?: startDate), animate = true)
                }
                page = CalendarPage.DAYS
            },
            onDismiss = onDismiss
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = AppSpacing.p20, topEnd = AppSpacing.p20))
                .background(Palette.white)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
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
                            CalendarPage.YEARS -> firstYear = (firstYear.toLong() + step.toLong() * 12L)
                                .coerceIn(Year.MIN_VALUE.toLong(), (Year.MAX_VALUE - 11).toLong())
                                .toInt()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(AppSpacing.p8))

                if (page == CalendarPage.DAYS) {
                    CalendarWeekdayHeader(locale = locale)
                    CalendarDaysList(
                        selectedMonth = month,
                        windowStartEpoch = windowStartEpoch,
                        windowCount = windowCount,
                        scrollRequest = scrollRequest,
                        today = today,
                        start = startDate,
                        end = endDate,
                        excluded = rules.excluded,
                        range = rules.range,
                        locale = locale,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        onVisibleMonthChange = { visible -> month = visible },
                        enabled = { date ->
                            if (rules.range && currentSlot == RangeSlot.END && startDate != null) {
                                if (date >= startDate) rules.canEnd(startDate, date) else rules.canStart(date)
                            } else rules.canStart(date)
                        },
                        onSelect = { date ->
                            if (rules.range && currentSlot == RangeSlot.END && startDate != null) {
                                if (date >= startDate) {
                                    end = date
                                    activeSlot = RangeSlot.START
                                } else {
                                    start = date
                                    end = null
                                    activeSlot = RangeSlot.END
                                }
                            } else {
                                start = date
                                end = null
                                if (rules.range) activeSlot = RangeSlot.END
                            }
                        }
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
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

            TicketPerforationDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Palette.white)
                    .navigationBarsPadding()
                    .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p12),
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
                    enabled = canConfirm && page == CalendarPage.DAYS,
                    onClick = { startDate?.let { onConfirm(it, endDate) } }
                )
            }
        }
    }
}

@Composable
private fun CalendarHeader(
    range: Boolean,
    start: LocalDate?,
    end: LocalDate?,
    activeSlot: RangeSlot,
    locale: Locale,
    dragModifier: Modifier,
    onSlotClick: (RangeSlot) -> Unit,
    onDismiss: () -> Unit
) {
    val startLabel = stringResource(R.string.date_selector_start)
    val endLabel = stringResource(R.string.date_selector_end)
    val dateLabel = stringResource(R.string.date_selector_date)
    val headerTitle = if (range) "$startLabel – $endLabel" else dateLabel

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(dragModifier)
            .padding(start = AppSpacing.p16, end = AppSpacing.p16, top = AppSpacing.p8, bottom = AppSpacing.p16)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = AppSpacing.p8),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(AppDimensions.ic40)
                    .height(AppSpacing.p4)
                    .clip(CircleShape)
                    .background(Palette.lightGray)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = headerTitle.uppercase(locale),
                color = Palette.white,
                fontSize = AppTextSizes.t12,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(AppSpacing.p8))
            SheetIconButton(
                icon = R.drawable.ic_close,
                contentDescription = stringResource(R.string.date_selector_close),
                pressedColor = Palette.lightGray,
                contentColor = Palette.white,
                disabledContentColor = Palette.gray,
                pressedContentColor = Palette.primary,
                onClick = onDismiss
            )
        }

        Spacer(modifier = Modifier.height(AppSpacing.p8))

        if (range) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                RangeTicketCard(
                    label = startLabel,
                    date = start,
                    active = activeSlot == RangeSlot.START,
                    enabled = true,
                    locale = locale,
                    modifier = Modifier.weight(1f),
                    onClick = { onSlotClick(RangeSlot.START) }
                )

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Palette.white),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = null,
                        tint = Palette.primary,
                        modifier = Modifier
                            .size(AppDimensions.ic18)
                            .rotate(180f)
                    )
                }

                RangeTicketCard(
                    label = endLabel,
                    date = end,
                    active = activeSlot == RangeSlot.END,
                    enabled = start != null,
                    locale = locale,
                    modifier = Modifier.weight(1f),
                    onClick = { onSlotClick(RangeSlot.END) }
                )
            }
        } else {
            SingleDateTicketCard(
                label = dateLabel,
                date = start,
                locale = locale,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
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
    val dayMonthFormatter = remember(locale) { DateTimeFormatter.ofPattern("d MMM", locale) }
    val weekdayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEE", locale) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val container = when {
        active -> Palette.white
        pressed && enabled -> Palette.silverGray
        else -> Palette.lightGray
    }

    Column(
        modifier = modifier
            .heightIn(min = 68.dp)
            .clip(AppShapes.b10)
            .background(container)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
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
                if (active) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Palette.primary)
                    )
                }
                Text(
                    text = label.uppercase(locale),
                    fontSize = AppTextSizes.t12,
                    fontWeight = FontWeight.Bold,
                    color = if (active) Palette.primary else Palette.lightBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (date != null) {
                Text(
                    text = date.year.toString(),
                    fontSize = AppTextSizes.t12,
                    fontWeight = FontWeight.Medium,
                    color = Palette.lightBlack,
                    maxLines = 1
                )
            }
        }

        if (date != null) {
            val formatted = date.format(dayMonthFormatter).removeSuffix(".")
            val weekday = date.format(weekdayFormatter).removeSuffix(".").uppercase(locale)
            Text(
                text = formatted,
                fontSize = AppTextSizes.t20,
                fontWeight = FontWeight.Bold,
                color = Palette.black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = weekday,
                fontSize = AppTextSizes.t12,
                fontWeight = FontWeight.Medium,
                color = Palette.lightBlack,
                maxLines = 1
            )
        } else {
            Text(
                text = stringResource(R.string.date_selector_pick),
                fontSize = AppTextSizes.t14,
                fontWeight = FontWeight.Medium,
                color = Palette.lightBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SingleDateTicketCard(
    label: String,
    date: LocalDate?,
    locale: Locale,
    modifier: Modifier = Modifier
) {
    val formatter = remember(locale) { DateTimeFormatter.ofPattern("d MMM uuuu", locale) }
    val weekdayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEE", locale) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.b10)
            .background(Palette.white)
            .clipToBounds()
            .drawBehind {
                val notchRadius = AppSpacing.p8.toPx()
                val cy = size.height / 2f
                drawCircle(color = Palette.primary, radius = notchRadius, center = Offset(0f, cy))
                drawCircle(color = Palette.primary, radius = notchRadius, center = Offset(size.width, cy))
            }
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
            Text(
                text = date?.format(formatter)?.removeSuffix(".") ?: stringResource(R.string.date_selector_pick),
                fontSize = AppTextSizes.t20,
                fontWeight = if (date == null) FontWeight.Medium else FontWeight.Bold,
                color = if (date == null) Palette.lightBlack else Palette.black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (date != null) {
            Spacer(modifier = Modifier.width(AppSpacing.p8))
            Box(
                modifier = Modifier
                    .clip(AppShapes.b10)
                    .background(Palette.lightGray)
                    .padding(horizontal = AppSpacing.p12, vertical = AppSpacing.p8)
            ) {
                Text(
                    text = date.format(weekdayFormatter).removeSuffix(".").uppercase(locale),
                    fontSize = AppTextSizes.t12,
                    fontWeight = FontWeight.Bold,
                    color = Palette.lightBlack,
                    maxLines = 1
                )
            }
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
        CalendarPage.YEARS -> firstYear.toLong() + 11L < maxYear.toLong()
    }
    val backLabel = when (page) {
        CalendarPage.DAYS -> R.string.date_selector_previous_month
        CalendarPage.MONTHS -> R.string.date_selector_previous_year
        CalendarPage.YEARS -> R.string.date_selector_previous_years
    }
    val nextLabel = when (page) {
        CalendarPage.DAYS -> R.string.date_selector_next_month
        CalendarPage.MONTHS -> R.string.date_selector_next_year
        CalendarPage.YEARS -> R.string.date_selector_next_years
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        SheetIconButton(
            icon = R.drawable.ic_arrow_back,
            contentDescription = stringResource(backLabel),
            enabled = previous,
            pressedColor = Palette.lightGray,
            contentColor = Palette.black,
            disabledContentColor = Palette.silverGray,
            onClick = { onMove(-1) }
        )

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (page == CalendarPage.YEARS) {
                val rangeStart = maxOf(firstYear.toLong(), minYear.toLong()).toString()
                val rangeEnd = minOf(firstYear.toLong() + 11L, maxYear.toLong()).toString()
                CalendarMenuPill(
                    text = stringResource(R.string.date_selector_years, rangeStart, rangeEnd),
                    description = stringResource(R.string.date_selector_days),
                    expanded = true,
                    onClick = { onPageChange(CalendarPage.DAYS) }
                )
            } else {
                val monthName = month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
                    .replaceFirstChar { it.titlecase(locale) }
                val monthsOpen = page == CalendarPage.MONTHS
                CalendarMenuPill(
                    text = monthName,
                    description = stringResource(
                        if (monthsOpen) R.string.date_selector_days else R.string.date_selector_month
                    ),
                    expanded = monthsOpen,
                    modifier = Modifier.weight(1f, fill = false),
                    onClick = {
                        onPageChange(if (monthsOpen) CalendarPage.DAYS else CalendarPage.MONTHS)
                    }
                )
                if (minYear == maxYear) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = AppDimensions.s48)
                            .padding(horizontal = AppSpacing.p12),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = month.year.toString(),
                            color = Palette.black,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = AppTextSizes.t16,
                            maxLines = 1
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
            contentDescription = stringResource(nextLabel),
            enabled = next,
            pressedColor = Palette.lightGray,
            contentColor = Palette.black,
            disabledContentColor = Palette.silverGray,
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
        modifier = modifier
            .heightIn(min = AppDimensions.s48)
            .clip(AppShapes.b10)
            .then(if (pressed) Modifier.background(Palette.lightGray) else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClickLabel = description,
                onClick = onClick
            )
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
            modifier = Modifier
                .size(AppDimensions.ic18)
                .rotate(if (expanded) 180f else 0f)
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
    val currentMonth = YearMonth.from(today)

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
                    val yearLong = firstYear.toLong() + index.toLong()
                    if (years && yearLong !in Year.MIN_VALUE.toLong()..Year.MAX_VALUE.toLong()) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val option = if (years) {
                            if (yearLong in rules.minMonth.year.toLong()..rules.maxMonth.year.toLong()) {
                                month.withYear(yearLong.toInt()).coerceIn(rules.minMonth, rules.maxMonth)
                            } else null
                        } else month.withMonth(index + 1)

                        val enabled = option != null && option in rules.minMonth..rules.maxMonth
                        val selected = option != null && option == month
                        val isCurrent = if (years) yearLong.toInt() == today.year else option == currentMonth
                        val label = if (years) yearLong.toString() else {
                            Month.of(index + 1).getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                                .removeSuffix(".")
                                .replaceFirstChar { it.titlecase(locale) }
                        }
                        val interaction = remember { MutableInteractionSource() }
                        val pressed by interaction.collectIsPressedAsState()
                        val backgroundColor = when {
                            selected -> Palette.primary
                            !enabled -> Palette.lightGray
                            pressed -> Palette.lightGray
                            else -> Palette.white
                        }
                        val borderModifier = when {
                            selected -> Modifier
                            isCurrent && enabled -> Modifier.border(1.5.dp, Palette.primary, AppShapes.b10)
                            enabled -> Modifier.border(AppDimensions.bw1, Palette.silverGray, AppShapes.b10)
                            else -> Modifier
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = AppDimensions.s56)
                                .clip(AppShapes.b10)
                                .background(backgroundColor)
                                .then(borderModifier)
                                .selectable(
                                    selected = selected,
                                    interactionSource = interaction,
                                    indication = null,
                                    enabled = enabled,
                                    role = Role.Button,
                                    onClick = { if (option != null) onSelect(option) }
                                ),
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
                }
            }
        }
    }
}

@Composable
private fun CalendarWeekdayHeader(locale: Locale) {
    val weekdays = remember(locale) {
        List(7) { index ->
            DayOfWeek.MONDAY.plus(index.toLong())
                .getDisplayName(TextStyle.SHORT, locale)
                .removeSuffix(".")
                .uppercase(locale)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.b10)
            .background(Palette.lightGray)
            .padding(vertical = AppSpacing.p8)
    ) {
        weekdays.forEach { label ->
            Text(
                text = label,
                modifier = Modifier
                    .weight(1f)
                    .clearAndSetSemantics { },
                textAlign = TextAlign.Center,
                color = Palette.lightBlack,
                fontSize = AppTextSizes.t12,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CalendarDaysList(
    selectedMonth: YearMonth,
    windowStartEpoch: Long,
    windowCount: Int,
    scrollRequest: MonthScrollRequest?,
    today: LocalDate,
    start: LocalDate?,
    end: LocalDate?,
    excluded: LocalDate?,
    range: Boolean,
    locale: Locale,
    modifier: Modifier = Modifier,
    onVisibleMonthChange: (YearMonth) -> Unit,
    enabled: (LocalDate) -> Boolean,
    onSelect: (LocalDate) -> Unit
) {
    val formatter = remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale) }
    val todayLabel = stringResource(R.string.date_selector_today)
    val startLabel = stringResource(R.string.date_selector_start)
    val endLabel = stringResource(R.string.date_selector_end)
    val currentOnVisibleMonthChange by rememberUpdatedState(onVisibleMonthChange)

    key(windowStartEpoch) {
        val initialIndex = (selectedMonth.toEpochMonth() - windowStartEpoch)
            .coerceIn(0L, (windowCount - 1).toLong())
            .toInt()
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
        var isProgrammaticScroll by remember { mutableStateOf(false) }
        var activeScrollId by remember { mutableIntStateOf(0) }

        LaunchedEffect(scrollRequest) {
            val request = scrollRequest ?: return@LaunchedEffect
            val targetIndex = (request.month.toEpochMonth() - windowStartEpoch)
                .coerceIn(0L, (windowCount - 1).toLong())
                .toInt()
            val currentIndex = listState.firstVisibleItemIndex
            val token = ++activeScrollId
            isProgrammaticScroll = true
            try {
                if (abs(targetIndex - currentIndex) > 18) {
                    listState.scrollToItem(targetIndex)
                } else {
                    listState.animateScrollToItem(targetIndex)
                }
            } finally {
                if (activeScrollId == token) isProgrammaticScroll = false
            }
        }

        LaunchedEffect(listState, windowStartEpoch) {
            var allowSync = false
            snapshotFlow {
                val scrolling = listState.isScrollInProgress
                val visible = findMostVisibleMonth(listState.layoutInfo, windowStartEpoch)
                Triple(scrolling, isProgrammaticScroll, visible)
            }
                .distinctUntilChanged()
                .collect { (scrolling, programmatic, visible) ->
                    if (programmatic) {
                        allowSync = false
                        return@collect
                    }
                    if (scrolling) allowSync = true
                    if (allowSync && visible != null) currentOnVisibleMonthChange(visible)
                }
        }

        LazyColumn(
            state = listState,
            modifier = modifier,
            contentPadding = PaddingValues(top = AppSpacing.p4, bottom = AppSpacing.p12),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            items(
                count = windowCount,
                key = { index -> windowStartEpoch + index }
            ) { index ->
                val itemMonth = epochMonthToYearMonth(windowStartEpoch + index)
                val isSelectedMonth = itemMonth == selectedMonth
                val monthTitle = remember(itemMonth, locale) {
                    val name = itemMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
                        .replaceFirstChar { it.titlecase(locale) }
                    "$name ${itemMonth.year}"
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = AppSpacing.p12, bottom = AppSpacing.p4)
                            .semantics { heading() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                    ) {
                        if (isSelectedMonth) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Palette.primary)
                            )
                        }
                        Text(
                            text = monthTitle,
                            fontSize = AppTextSizes.t14,
                            fontWeight = if (isSelectedMonth) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelectedMonth) Palette.primary else Palette.lightBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    CalendarMonthGrid(
                        month = itemMonth,
                        today = today,
                        start = start,
                        end = end,
                        excluded = excluded,
                        range = range,
                        formatter = formatter,
                        todayLabel = todayLabel,
                        startLabel = startLabel,
                        endLabel = endLabel,
                        enabled = enabled,
                        onSelect = onSelect
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarMonthGrid(
    month: YearMonth,
    today: LocalDate,
    start: LocalDate?,
    end: LocalDate?,
    excluded: LocalDate?,
    range: Boolean,
    formatter: DateTimeFormatter,
    todayLabel: String,
    startLabel: String,
    endLabel: String,
    enabled: (LocalDate) -> Boolean,
    onSelect: (LocalDate) -> Unit
) {
    val offset = month.atDay(1).dayOfWeek.value - DayOfWeek.MONDAY.value
    val days = month.lengthOfMonth()
    val rows = (offset + days + 6) / 7

    repeat(rows) { row ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AppDimensions.s48),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(7) { column ->
                val number = row * 7 + column - offset + 1
                if (number !in 1..days) {
                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = AppDimensions.s48)
                    )
                } else {
                    val date = month.atDay(number)
                    val isToday = date == today
                    val isExcluded = date == excluded
                    val isStart = date == start
                    val isEnd = date == end
                    val isEdge = isStart || isEnd
                    val inRange = start != null && end != null && date in start..end
                    val isSameDayRange = range && start != null && start == end && isStart
                    val isEnabled = enabled(date)
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val description = buildString {
                        append(date.format(formatter))
                        if (isToday) append(", ").append(todayLabel)
                        if (range && isStart) append(", ").append(startLabel)
                        if (isEnd) append(", ").append(endLabel)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = AppDimensions.s48)
                            .drawBehind {
                                if (inRange && start != end) {
                                    val rtl = layoutDirection == LayoutDirection.Rtl
                                    val bandHeight = minOf(size.width, AppDimensions.ic40.toPx())
                                    val top = (size.height - bandHeight) / 2f
                                    val radius = bandHeight / 2f
                                    val hasPrev = !isStart && column > 0 && number > 1
                                    val hasNext = !isEnd && column < 6 && number < days
                                    if (!hasPrev && !hasNext) {
                                        if (!isEdge) {
                                            drawCircle(
                                                color = Palette.primary,
                                                radius = radius,
                                                center = Offset(size.width / 2f, size.height / 2f)
                                            )
                                        }
                                    } else {
                                        val extendsLeft = if (rtl) hasNext else hasPrev
                                        val extendsRight = if (rtl) hasPrev else hasNext
                                        val left = if (extendsLeft) 0f else (size.width - bandHeight) / 2f
                                        val right = if (extendsRight) size.width else (size.width + bandHeight) / 2f
                                        val leftRadius = if (extendsLeft) CornerRadius.Zero else CornerRadius(radius, radius)
                                        val rightRadius = if (extendsRight) CornerRadius.Zero else CornerRadius(radius, radius)
                                        val path = Path().apply {
                                            addRoundRect(
                                                RoundRect(
                                                    left = left,
                                                    top = top,
                                                    right = right,
                                                    bottom = top + bandHeight,
                                                    topLeftCornerRadius = leftRadius,
                                                    topRightCornerRadius = rightRadius,
                                                    bottomRightCornerRadius = rightRadius,
                                                    bottomLeftCornerRadius = leftRadius
                                                )
                                            )
                                        }
                                        drawPath(path = path, color = Palette.primary)
                                    }
                                }
                            }
                            .selectable(
                                selected = isEdge || inRange,
                                interactionSource = interaction,
                                indication = null,
                                enabled = isEnabled,
                                role = Role.Button,
                                onClick = { onSelect(date) }
                            )
                            .semantics { contentDescription = description },
                        contentAlignment = Alignment.Center
                    ) {
                        val todayColor = if (inRange) Palette.white else Palette.primary
                        val circleModifier = when {
                            isSameDayRange -> Modifier
                                .border(1.5.dp, Palette.primary, CircleShape)
                                .padding(2.dp)
                                .background(Palette.primary, CircleShape)
                            isEdge -> Modifier.background(Palette.primary, CircleShape)
                            pressed && isEnabled -> Modifier.background(Palette.lightGray, CircleShape)
                            isToday && isEnabled -> Modifier.border(1.5.dp, todayColor, CircleShape)
                            else -> Modifier
                        }

                        Box(
                            modifier = Modifier
                                .widthIn(max = AppDimensions.ic40)
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .then(circleModifier)
                                .drawBehind {
                                    if (isExcluded && !isEdge) {
                                        val inset = size.minDimension * 0.24f
                                        drawLine(
                                            color = Palette.silverGray,
                                            start = Offset(inset, size.height - inset),
                                            end = Offset(size.width - inset, inset),
                                            strokeWidth = AppDimensions.bw1.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = number.toString(),
                                    modifier = Modifier.clearAndSetSemantics { },
                                    fontWeight = when {
                                        isEdge -> FontWeight.Bold
                                        inRange || isToday -> FontWeight.SemiBold
                                        else -> FontWeight.Normal
                                    },
                                    color = when {
                                        isEdge -> Palette.white
                                        pressed && isEnabled -> if (isToday) Palette.primary else Palette.black
                                        !isEnabled -> if (inRange) Palette.silverGray else Palette.gray
                                        inRange -> Palette.white
                                        isToday -> Palette.primary
                                        else -> Palette.black
                                    },
                                    fontSize = AppTextSizes.t14,
                                    maxLines = 1
                                )
                                if (isToday && !isEdge && isEnabled) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(if (pressed) Palette.primary else todayColor)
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

@Composable
private fun TicketPerforationDivider() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(AppSpacing.p20)
            .background(Palette.white)
            .clipToBounds()
    ) {
        val cy = size.height / 2f
        val radius = AppSpacing.p8.toPx()
        drawLine(
            color = Palette.silverGray,
            start = Offset(radius + AppSpacing.p8.toPx(), cy),
            end = Offset(size.width - radius - AppSpacing.p8.toPx(), cy),
            strokeWidth = AppDimensions.bw1.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(AppSpacing.p8.toPx(), AppSpacing.p4.toPx()),
                0f
            )
        )
        drawCircle(color = Palette.primary, radius = radius, center = Offset(0f, cy))
        drawCircle(color = Palette.primary, radius = radius, center = Offset(size.width, cy))
    }
}

@Composable
private fun SheetIconButton(
    icon: Int,
    contentDescription: String,
    pressedColor: Color,
    contentColor: Color,
    disabledContentColor: Color,
    pressedContentColor: Color = contentColor,
    enabled: Boolean = true,
    iconRotation: Float = 0f,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val iconTint = when {
        !enabled -> disabledContentColor
        pressed -> pressedContentColor
        else -> contentColor
    }

    Box(
        modifier = Modifier
            .sizeIn(minWidth = AppDimensions.s48, minHeight = AppDimensions.s48)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(AppDimensions.ic40)
                .clip(CircleShape)
                .then(if (pressed && enabled) Modifier.background(pressedColor) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier
                    .size(AppDimensions.ic20)
                    .rotate(iconRotation)
            )
        }
    }
}

@Composable
private fun SheetActionButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val backgroundColor = when {
        !enabled -> Palette.lightGray
        pressed -> Palette.silverGray
        else -> Palette.lightGray
    }

    Box(
        modifier = Modifier
            .heightIn(min = AppDimensions.s48)
            .clip(AppShapes.b10)
            .background(backgroundColor)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = AppSpacing.p16),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (enabled) Palette.primary else Palette.gray,
            fontSize = AppTextSizes.t14,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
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