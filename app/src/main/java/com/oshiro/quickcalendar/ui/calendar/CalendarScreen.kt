package com.oshiro.quickcalendar.ui.calendar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.domain.model.AppThemeStyle
import com.oshiro.quickcalendar.domain.model.CalendarViewMode
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.TaskInstance
import com.oshiro.quickcalendar.ui.theme.LocalQuickCalendarTokens
import com.oshiro.quickcalendar.ui.theme.QuickCalendarTokens
import com.oshiro.quickcalendar.ui.theme.ThemePickerBottomSheet
import com.oshiro.quickcalendar.ui.theme.ThemedBackdrop
import com.oshiro.quickcalendar.ui.theme.bentoCardSurface
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    uiState: CalendarUiState,
    onSetViewMode: (CalendarViewMode) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onGoToToday: () -> Unit,
    onNavigatePrevious: () -> Unit,
    onNavigateNext: () -> Unit,
    onToggleTask: (TaskInstance) -> Unit,
    onToggleSubtask: (Long, Boolean) -> Unit,
    onMoveOverdueToToday: (Long) -> Unit,
    onEditTask: (Task) -> Unit,
    onAddTaskClick: () -> Unit,
    onVoiceInputClick: () -> Unit,
    onSelectThemeStyle: (AppThemeStyle) -> Unit,
    onOpenSettings: () -> Unit
) {
    val tokens = LocalQuickCalendarTokens.current
    var showThemePicker by remember { mutableStateOf(false) }
    var overdueExpanded by remember { mutableStateOf(true) }

    val locale = Locale.getDefault()
    val monthHeader = remember(uiState.visibleMonth, locale) {
        val monthName = uiState.visibleMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
        "$monthName ${uiState.visibleMonth.year}"
    }

    val dayTasks = uiState.selectedDayTasks
    val completedCount = remember(dayTasks) { dayTasks.count { it.isCompleted } }

    ThemedBackdrop(tokens = tokens) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact Top Utility Row (Brand + Today + 1-Tap Theme Switcher + Settings)
            item(key = "bento_top_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = tokens.textPrimary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (uiState.selectedDate != uiState.today) {
                            BentoIconPill(
                                tokens = tokens,
                                onClick = onGoToToday,
                                accentTint = true
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Today,
                                    contentDescription = stringResource(R.string.today),
                                    tint = tokens.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        BentoIconPill(
                            tokens = tokens,
                            onClick = { showThemePicker = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = stringResource(R.string.settings_theme_title),
                                tint = tokens.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        BentoIconPill(
                            tokens = tokens,
                            onClick = onOpenSettings
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = stringResource(R.string.settings),
                                tint = tokens.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // BENTO ROW 1: 2-Column Hero Row (Progress Tile + Quick Actions Tile)
            item(key = "bento_hero_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoHeroProgressTile(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        tokens = tokens,
                        selectedDate = uiState.selectedDate,
                        completedCount = completedCount,
                        totalCount = dayTasks.size,
                        onClick = onGoToToday
                    )

                    BentoQuickActionsTile(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        tokens = tokens,
                        onVoiceClick = onVoiceInputClick,
                        onAddTaskClick = onAddTaskClick
                    )
                }
            }

            // BENTO ROW 2: Calendar Bento Card (Month / Week)
            item(key = "bento_calendar_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bentoCardSurface(tokens)
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onNavigatePrevious),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.previous_period),
                                    tint = tokens.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = monthHeader,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = tokens.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onNavigateNext),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.next_period),
                                    tint = tokens.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        BentoModeSwitcher(
                            tokens = tokens,
                            viewMode = uiState.viewMode,
                            onSelect = onSetViewMode
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when (uiState.viewMode) {
                        CalendarViewMode.MONTH -> BentoMonthGrid(
                            tokens = tokens,
                            visibleMonth = uiState.visibleMonth,
                            selectedDate = uiState.selectedDate,
                            today = uiState.today,
                            firstDayOfWeek = uiState.settings.firstDayOfWeek,
                            tasksByDate = uiState.tasksByDate,
                            onSelectDate = onSelectDate
                        )

                        CalendarViewMode.WEEK -> BentoWeekStrip(
                            tokens = tokens,
                            selectedDate = uiState.selectedDate,
                            today = uiState.today,
                            firstDayOfWeek = uiState.settings.firstDayOfWeek,
                            tasksByDate = uiState.tasksByDate,
                            onSelectDate = onSelectDate
                        )
                    }
                }
            }

            // Overdue Bento Card (only on Today if overdue tasks exist)
            if (uiState.overdueTasks.isNotEmpty() && uiState.selectedDate == uiState.today) {
                item(key = "bento_overdue_card") {
                    BentoOverdueCard(
                        tokens = tokens,
                        overdueTasks = uiState.overdueTasks,
                        expanded = overdueExpanded,
                        onToggleExpanded = { overdueExpanded = !overdueExpanded },
                        onToggleTask = onToggleTask,
                        onMoveToToday = onMoveOverdueToToday,
                        onEditTask = onEditTask
                    )
                }
            }

            // BENTO ROW 3: Selected Day Tasks
            if (dayTasks.isEmpty()) {
                item(key = "bento_empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bentoCardSurface(tokens, shape = RoundedCornerShape(18.dp))
                            .padding(vertical = 26.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_tasks_for_day),
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                    }
                }
            } else {
                items(
                    items = dayTasks,
                    key = { "bento_task_${it.task.id}_${it.targetDate}" }
                ) { instance ->
                    BentoTaskCard(
                        tokens = tokens,
                        instance = instance,
                        onToggle = { onToggleTask(instance) },
                        onToggleSubtask = onToggleSubtask,
                        onClick = { onEditTask(instance.task) }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showThemePicker) {
        ThemePickerBottomSheet(
            selectedStyle = uiState.settings.themeStyle,
            onSelectStyle = onSelectThemeStyle,
            onDismiss = { showThemePicker = false }
        )
    }
}

@Composable
private fun BentoIconPill(
    tokens: QuickCalendarTokens,
    onClick: () -> Unit,
    accentTint: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .bentoCardSurface(tokens, shape = CircleShape)
            .then(
                if (accentTint) Modifier.border(1.dp, tokens.primaryAccent.copy(alpha = 0.5f), CircleShape)
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun BentoHeroProgressTile(
    modifier: Modifier,
    tokens: QuickCalendarTokens,
    selectedDate: LocalDate,
    completedCount: Int,
    totalCount: Int,
    onClick: () -> Unit
) {
    val locale = Locale.getDefault()
    val heroDateLabel = remember(selectedDate, locale) {
        val dm = selectedDate.format(DateTimeFormatter.ofPattern("d MMMM", locale))
        val dow = selectedDate.dayOfWeek.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
            .replaceFirstChar { it.titlecase(locale) }
            .trimEnd('.')
        "$dm · $dow"
    }

    val targetProgress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 450),
        label = "bento_progress"
    )
    val shape = RoundedCornerShape(tokens.cardCornerRadius)

    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(tokens.heroGradient), shape)
            .then(
                if (tokens.heroBorderColors != null) {
                    Modifier.border(1.dp, Brush.linearGradient(tokens.heroBorderColors), shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = heroDateLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = tokens.heroText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Box(
            modifier = Modifier.size(66.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 6.dp.toPx()
                drawArc(
                    color = tokens.heroRingTrack,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                if (animatedProgress > 0f) {
                    drawArc(
                        color = tokens.heroRingActive,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
            Text(
                text = "$completedCount/$totalCount",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = tokens.heroText
            )
        }

        Text(
            text = stringResource(R.string.bento_done_label),
            style = MaterialTheme.typography.labelSmall,
            color = tokens.heroSubtext
        )
    }
}

@Composable
private fun BentoQuickActionsTile(
    modifier: Modifier,
    tokens: QuickCalendarTokens,
    onVoiceClick: () -> Unit,
    onAddTaskClick: () -> Unit
) {
    Column(
        modifier = modifier
            .bentoCardSurface(tokens)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Voice Quick Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(CircleShape)
                .background(tokens.voiceButtonBg)
                .border(1.dp, tokens.voiceButtonBorder, CircleShape)
                .clickable(onClick = onVoiceClick)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = stringResource(R.string.voice_input),
                tint = tokens.voiceButtonText,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.bento_voice_button),
                style = MaterialTheme.typography.labelLarge,
                color = tokens.voiceButtonText,
                maxLines = 1
            )
        }

        // "+ Task" Primary Accent Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(tokens.primaryAccent, tokens.primaryAccentEnd)
                    )
                )
                .clickable(onClick = onAddTaskClick)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.add_task),
                tint = tokens.onPrimaryAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.bento_add_button),
                style = MaterialTheme.typography.labelLarge,
                color = tokens.onPrimaryAccent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BentoModeSwitcher(
    tokens: QuickCalendarTokens,
    viewMode: CalendarViewMode,
    onSelect: (CalendarViewMode) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(tokens.switcherBg)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BentoModeTab(
            text = stringResource(R.string.view_month),
            selected = viewMode == CalendarViewMode.MONTH,
            tokens = tokens,
            onClick = { onSelect(CalendarViewMode.MONTH) }
        )
        BentoModeTab(
            text = stringResource(R.string.view_week),
            selected = viewMode == CalendarViewMode.WEEK,
            tokens = tokens,
            onClick = { onSelect(CalendarViewMode.WEEK) }
        )
    }
}

@Composable
private fun BentoModeTab(
    text: String,
    selected: Boolean,
    tokens: QuickCalendarTokens,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .then(
                if (selected) Modifier.background(tokens.switcherActiveBg)
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) tokens.switcherActiveText else tokens.switcherInactiveText
        )
    }
}

@Composable
private fun BentoMonthGrid(
    tokens: QuickCalendarTokens,
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    firstDayOfWeek: DayOfWeek,
    tasksByDate: Map<LocalDate, List<TaskInstance>>,
    onSelectDate: (LocalDate) -> Unit
) {
    val locale = Locale.getDefault()
    val weekdayOrder = remember(firstDayOfWeek) { CalendarDateUtils.orderedDaysOfWeek(firstDayOfWeek) }
    val gridDates = remember(visibleMonth, firstDayOfWeek) {
        CalendarDateUtils.buildMonthGrid(visibleMonth, firstDayOfWeek)
    }
    val weeks = remember(gridDates) { gridDates.chunked(7) }
    val selectedShape = RoundedCornerShape(11.dp)

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        ) {
            weekdayOrder.forEach { dayOfWeek ->
                Text(
                    text = dayOfWeek.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                        .replaceFirstChar { it.titlecase(locale) }
                        .trimEnd('.'),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textSecondary
                )
            }
        }

        weeks.forEach { weekRow ->
            Row(modifier = Modifier.fillMaxWidth()) {
                weekRow.forEach { date ->
                    val inMonth = YearMonth.from(date) == visibleMonth
                    val isSelected = date == selectedDate
                    val isToday = date == today
                    val instances = tasksByDate[date].orEmpty()
                    val hasPending = instances.any { !it.isCompleted }
                    val hasCompleted = instances.any { it.isCompleted }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.12f)
                            .clip(selectedShape)
                            .clickable { onSelectDate(date) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            tokens.selectedDayGlow?.let { glow ->
                                Canvas(modifier = Modifier.size(40.dp)) {
                                    drawCircle(
                                        brush = Brush.radialGradient(listOf(glow, Color.Transparent))
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(selectedShape)
                                    .background(Brush.linearGradient(tokens.selectedDayGradient)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = date.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.selectedDayText
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .then(
                                            if (isToday) {
                                                Modifier.border(1.3.dp, tokens.todayRingColor, selectedShape)
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = when {
                                            isToday -> tokens.todayRingColor
                                            inMonth -> tokens.textPrimary
                                            else -> tokens.textMuted
                                        }
                                    )
                                }
                                if (hasPending || hasCompleted) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (hasPending) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(tokens.dotPending)
                                            )
                                        }
                                        if (hasCompleted) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(tokens.dotCompleted)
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
}

@Composable
private fun BentoWeekStrip(
    tokens: QuickCalendarTokens,
    selectedDate: LocalDate,
    today: LocalDate,
    firstDayOfWeek: DayOfWeek,
    tasksByDate: Map<LocalDate, List<TaskInstance>>,
    onSelectDate: (LocalDate) -> Unit
) {
    val locale = Locale.getDefault()
    val weekDates = remember(selectedDate, firstDayOfWeek) {
        CalendarDateUtils.buildWeekDates(selectedDate, firstDayOfWeek)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        weekDates.forEach { date ->
            val isSelected = date == selectedDate
            val isToday = date == today
            val dayTasks = tasksByDate[date].orEmpty()
            val hasPending = dayTasks.any { !it.isCompleted }
            val shape = RoundedCornerShape(14.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .then(
                        if (isSelected) {
                            Modifier.background(Brush.verticalGradient(tokens.selectedDayGradient))
                        } else if (isToday) {
                            Modifier
                                .background(tokens.switcherBg)
                                .border(1.2.dp, tokens.todayRingColor, shape)
                        } else {
                            Modifier.background(tokens.switcherBg.copy(alpha = 0.7f))
                        }
                    )
                    .clickable { onSelectDate(date) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = date.dayOfWeek.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                        .replaceFirstChar { it.titlecase(locale) }
                        .trimEnd('.'),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) tokens.selectedDayText.copy(alpha = 0.85f)
                    else tokens.textSecondary
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) tokens.selectedDayText else tokens.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (dayTasks.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> tokens.selectedDayText
                                    hasPending -> tokens.dotPending
                                    else -> tokens.dotCompleted
                                }
                            )
                    )
                } else {
                    Spacer(modifier = Modifier.height(5.dp))
                }
            }
        }
    }
}

@Composable
private fun BentoOverdueCard(
    tokens: QuickCalendarTokens,
    overdueTasks: List<TaskInstance>,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onToggleTask: (TaskInstance) -> Unit,
    onMoveToToday: (Long) -> Unit,
    onEditTask: (Task) -> Unit
) {
    val locale = Locale.getDefault()
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(tokens.overdueBg)
            .border(1.dp, tokens.overdueBorder, shape)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpanded),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${stringResource(R.string.section_overdue)} (${overdueTasks.size})",
                style = MaterialTheme.typography.labelLarge,
                color = tokens.overdueText,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = tokens.overdueText,
                modifier = Modifier.size(18.dp)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                overdueTasks.forEach { overdue ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BentoCheckbox(
                            tokens = tokens,
                            checked = overdue.isCompleted,
                            onToggle = { onToggleTask(overdue) }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onEditTask(overdue.task) }
                        ) {
                            Text(
                                text = overdue.task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.overdueText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = overdue.targetDate.format(DateTimeFormatter.ofPattern("d MMM", locale)),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.overdueText.copy(alpha = 0.75f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.overdueText.copy(alpha = 0.14f))
                                .clickable { onMoveToToday(overdue.task.id) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.move_to_today),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.overdueText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoTaskCard(
    tokens: QuickCalendarTokens,
    instance: TaskInstance,
    onToggle: () -> Unit,
    onToggleSubtask: (Long, Boolean) -> Unit,
    onClick: () -> Unit
) {
    val task = instance.task
    var subtasksExpanded by remember(task.id) { mutableStateOf(false) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    val timeLabel = remember(task.startTime, task.durationMinutes) {
        task.startTime?.let { start ->
            val end = task.endTime
            if (end != null) "${start.format(timeFormatter)}–${end.format(timeFormatter)}"
            else start.format(timeFormatter)
        }
    }

    val cardBg = when {
        instance.isCompleted -> tokens.taskDoneBg
        task.isAllDay -> tokens.taskAllDayBg
        else -> tokens.taskTimedBg
    }
    val leftStripe = when {
        instance.isCompleted -> tokens.taskStripeDone
        task.isAllDay -> tokens.taskStripeAllDay
        else -> tokens.taskStripeTimed
    }
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cardBg)
            .border(1.dp, tokens.taskBorderColor, shape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leftStripe != null) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(leftStripe)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BentoCheckbox(
                    tokens = tokens,
                    checked = instance.isCompleted,
                    onToggle = onToggle
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (instance.isCompleted) FontWeight.Normal else FontWeight.SemiBold,
                        textDecoration = if (instance.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (instance.isCompleted) tokens.textMuted else tokens.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!task.description.isNullOrBlank() || task.isRecurring || task.reminderOffsetMinutes != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 3.dp)
                        ) {
                            if (!task.description.isNullOrBlank()) {
                                Text(
                                    text = task.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            if (task.isRecurring) {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = null,
                                    tint = tokens.textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (task.reminderOffsetMinutes != null) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsNone,
                                    contentDescription = null,
                                    tint = tokens.textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (timeLabel != null && !instance.isCompleted) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.timeBadgeBg)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.timeBadgeText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else if (instance.isCompleted && task.subtasks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.switcherBg)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.bento_completed_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.textSecondary
                            )
                        }
                    }

                    if (task.subtasks.isNotEmpty()) {
                        val doneSubs = task.subtasks.count { it.isCompleted }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.subtaskBadgeBg)
                                .clickable { subtasksExpanded = !subtasksExpanded }
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$doneSubs/${task.subtasks.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.subtaskBadgeText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = subtasksExpanded && task.subtasks.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(start = 46.dp, end = 14.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                task.subtasks.forEach { sub ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleSubtask(sub.id, !sub.isCompleted) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BentoCheckbox(
                            tokens = tokens,
                            checked = sub.isCompleted,
                            onToggle = { onToggleSubtask(sub.id, !sub.isCompleted) },
                            size = 18.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = sub.title,
                            style = MaterialTheme.typography.bodyMedium,
                            textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (sub.isCompleted) tokens.textMuted else tokens.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoCheckbox(
    tokens: QuickCalendarTokens,
    checked: Boolean,
    onToggle: () -> Unit,
    size: Dp = 22.dp
) {
    val shape = if (tokens.style == AppThemeStyle.BENTO_SOFT) RoundedCornerShape(7.dp) else CircleShape
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .then(
                if (checked) {
                    Modifier.background(tokens.checkboxCheckedBg)
                } else {
                    Modifier.border(1.5.dp, tokens.checkboxUncheckedBorder, shape)
                }
            )
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = tokens.checkboxCheckColor,
                modifier = Modifier.size(size * 0.65f)
            )
        }
    }
}
