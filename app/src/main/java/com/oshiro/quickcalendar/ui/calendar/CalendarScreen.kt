package com.oshiro.quickcalendar.ui.calendar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.domain.model.CalendarViewMode
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.TaskInstance
import com.oshiro.quickcalendar.ui.theme.LiquidGlassBackdrop
import com.oshiro.quickcalendar.ui.theme.LiquidGlassPalette
import com.oshiro.quickcalendar.ui.theme.liquidGlassSurface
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
    onOpenSettings: () -> Unit
) {
    val locale = Locale.getDefault()
    val monthTitle = remember(uiState.visibleMonth, locale) {
        uiState.visibleMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    LiquidGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Liquid Glass Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = LiquidGlassPalette.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = uiState.visibleMonth.year.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = LiquidGlassPalette.TextSecondary
                    )
                }

                // Frosted Glass Mode Pill ("Месяц | Неделя")
                GlassModeSwitcher(
                    viewMode = uiState.viewMode,
                    onSelect = onSetViewMode
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassCircleIconButton(
                        onClick = onGoToToday,
                        highlighted = uiState.selectedDate != uiState.today
                    ) {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = stringResource(R.string.today),
                            tint = if (uiState.selectedDate != uiState.today) {
                                LiquidGlassPalette.CoralBright
                            } else {
                                LiquidGlassPalette.TextPrimary
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    GlassCircleIconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings),
                            tint = LiquidGlassPalette.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Frosted Glass Calendar Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .liquidGlassSurface(shape = RoundedCornerShape(24.dp), elevated = true)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Column {
                    when (uiState.viewMode) {
                        CalendarViewMode.MONTH -> LiquidMonthGrid(
                            visibleMonth = uiState.visibleMonth,
                            selectedDate = uiState.selectedDate,
                            today = uiState.today,
                            firstDayOfWeek = uiState.settings.firstDayOfWeek,
                            tasksByDate = uiState.tasksByDate,
                            onSelectDate = onSelectDate,
                            onNavigatePrevious = onNavigatePrevious,
                            onNavigateNext = onNavigateNext
                        )

                        CalendarViewMode.WEEK -> LiquidWeekStrip(
                            selectedDate = uiState.selectedDate,
                            today = uiState.today,
                            firstDayOfWeek = uiState.settings.firstDayOfWeek,
                            tasksByDate = uiState.tasksByDate,
                            onSelectDate = onSelectDate,
                            onNavigatePrevious = onNavigatePrevious,
                            onNavigateNext = onNavigateNext
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tasks list for selected date
            LiquidDayTasksList(
                selectedDate = uiState.selectedDate,
                today = uiState.today,
                dayTasks = uiState.selectedDayTasks,
                overdueTasks = uiState.overdueTasks,
                onToggleTask = onToggleTask,
                onToggleSubtask = onToggleSubtask,
                onMoveOverdueToToday = onMoveOverdueToToday,
                onEditTask = onEditTask
            )
        }

        // Signature Floating Bottom Glass Dock ("+" Coral Glow + Frosted Mic)
        FloatingGlassActionDock(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 18.dp),
            onAddTaskClick = onAddTaskClick,
            onVoiceInputClick = onVoiceInputClick
        )
    }
}

@Composable
private fun GlassModeSwitcher(
    viewMode: CalendarViewMode,
    onSelect: (CalendarViewMode) -> Unit
) {
    Row(
        modifier = Modifier
            .liquidGlassSurface(shape = CircleShape, elevated = true)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassModePill(
            text = stringResource(R.string.view_month),
            selected = viewMode == CalendarViewMode.MONTH,
            onClick = { onSelect(CalendarViewMode.MONTH) }
        )
        GlassModePill(
            text = stringResource(R.string.view_week),
            selected = viewMode == CalendarViewMode.WEEK,
            onClick = { onSelect(CalendarViewMode.WEEK) }
        )
    }
}

@Composable
private fun GlassModePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .then(
                if (selected) {
                    Modifier
                        .background(Color(0x38FFFFFF))
                        .border(0.75.dp, Color(0x55FFFFFF), CircleShape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) LiquidGlassPalette.TextPrimary else LiquidGlassPalette.TextSecondary
        )
    }
}

@Composable
private fun GlassCircleIconButton(
    onClick: () -> Unit,
    highlighted: Boolean = false,
    size: Dp = 36.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .liquidGlassSurface(
                shape = CircleShape,
                elevated = true,
                tintColor = if (highlighted) LiquidGlassPalette.CoralAccent else null
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun LiquidMonthGrid(
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    firstDayOfWeek: DayOfWeek,
    tasksByDate: Map<LocalDate, List<TaskInstance>>,
    onSelectDate: (LocalDate) -> Unit,
    onNavigatePrevious: () -> Unit,
    onNavigateNext: () -> Unit
) {
    val locale = Locale.getDefault()
    val weekdayOrder = remember(firstDayOfWeek) { CalendarDateUtils.orderedDaysOfWeek(firstDayOfWeek) }
    val gridDates = remember(visibleMonth, firstDayOfWeek) {
        CalendarDateUtils.buildMonthGrid(visibleMonth, firstDayOfWeek)
    }
    val weeks = remember(gridDates) { gridDates.chunked(7) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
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
                    tint = LiquidGlassPalette.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Row(modifier = Modifier.weight(1f)) {
                weekdayOrder.forEach { dayOfWeek ->
                    Text(
                        text = dayOfWeek.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                            .replaceFirstChar { it.titlecase(locale) }
                            .trimEnd('.'),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = LiquidGlassPalette.TextSecondary
                    )
                }
            }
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
                    tint = LiquidGlassPalette.TextSecondary,
                    modifier = Modifier.size(18.dp)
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
                            .clip(CircleShape)
                            .clickable { onSelectDate(date) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            // Ambient glowing coral halo
                            Canvas(modifier = Modifier.size(40.dp)) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            LiquidGlassPalette.CoralGlow,
                                            Color.Transparent
                                        )
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                LiquidGlassPalette.CoralBright,
                                                LiquidGlassPalette.CoralAccent
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = date.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .then(
                                            if (isToday) {
                                                Modifier.border(
                                                    width = 1.25.dp,
                                                    color = LiquidGlassPalette.CoralBright,
                                                    shape = CircleShape
                                                )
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
                                            isToday -> LiquidGlassPalette.CoralBright
                                            inMonth -> LiquidGlassPalette.TextPrimary
                                            else -> LiquidGlassPalette.TextMuted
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
                                                    .background(LiquidGlassPalette.CoralBright)
                                            )
                                        }
                                        if (hasCompleted) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(LiquidGlassPalette.MintAccent)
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
private fun LiquidWeekStrip(
    selectedDate: LocalDate,
    today: LocalDate,
    firstDayOfWeek: DayOfWeek,
    tasksByDate: Map<LocalDate, List<TaskInstance>>,
    onSelectDate: (LocalDate) -> Unit,
    onNavigatePrevious: () -> Unit,
    onNavigateNext: () -> Unit
) {
    val locale = Locale.getDefault()
    val weekDates = remember(selectedDate, firstDayOfWeek) {
        CalendarDateUtils.buildWeekDates(selectedDate, firstDayOfWeek)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .clickable(onClick = onNavigatePrevious),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.previous_period),
                tint = LiquidGlassPalette.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }

        weekDates.forEach { date ->
            val isSelected = date == selectedDate
            val isToday = date == today
            val dayTasks = tasksByDate[date].orEmpty()
            val pending = dayTasks.count { !it.isCompleted }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .then(
                        if (isSelected) {
                            Modifier.background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        LiquidGlassPalette.CoralBright,
                                        LiquidGlassPalette.CoralAccent
                                    )
                                )
                            )
                        } else if (isToday) {
                            Modifier
                                .background(Color(0x22F05434))
                                .border(1.dp, LiquidGlassPalette.CoralBright, RoundedCornerShape(16.dp))
                        } else {
                            Modifier.background(Color(0x14FFFFFF))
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
                    color = if (isSelected) Color.White.copy(alpha = 0.9f)
                    else LiquidGlassPalette.TextSecondary
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (dayTasks.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> Color.White
                                    pending > 0 -> LiquidGlassPalette.CoralBright
                                    else -> LiquidGlassPalette.MintAccent
                                }
                            )
                    )
                } else {
                    Spacer(modifier = Modifier.height(5.dp))
                }
            }
        }

        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .clickable(onClick = onNavigateNext),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.next_period),
                tint = LiquidGlassPalette.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun LiquidDayTasksList(
    selectedDate: LocalDate,
    today: LocalDate,
    dayTasks: List<TaskInstance>,
    overdueTasks: List<TaskInstance>,
    onToggleTask: (TaskInstance) -> Unit,
    onToggleSubtask: (Long, Boolean) -> Unit,
    onMoveOverdueToToday: (Long) -> Unit,
    onEditTask: (Task) -> Unit
) {
    val locale = Locale.getDefault()
    val dayLabel = remember(selectedDate, locale) {
        selectedDate.format(DateTimeFormatter.ofPattern("d MMMM", locale))
    }
    val subLabel = remember(selectedDate, today, locale) {
        if (selectedDate == today) null
        else selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, locale)
            .replaceFirstChar { it.titlecase(locale) }
    }
    val completedCount = remember(dayTasks) { dayTasks.count { it.isCompleted } }
    var overdueExpanded by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "selected_day_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = LiquidGlassPalette.TextPrimary
                    )
                    Text(
                        text = " · ${subLabel ?: stringResource(R.string.today)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LiquidGlassPalette.TextSecondary
                    )
                }

                if (dayTasks.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .liquidGlassSurface(shape = CircleShape)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "$completedCount/${dayTasks.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LiquidGlassPalette.MintAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (overdueTasks.isNotEmpty() && selectedDate == today) {
            item(key = "overdue_glass_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(18.dp),
                            tintColor = LiquidGlassPalette.CoralAccent
                        )
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { overdueExpanded = !overdueExpanded },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${stringResource(R.string.section_overdue)} (${overdueTasks.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFFD6CC),
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = if (overdueExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = Color(0xFFFFD6CC),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    AnimatedVisibility(visible = overdueExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            overdueTasks.forEach { overdue ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlassCircleCheckbox(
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
                                            color = LiquidGlassPalette.TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = overdue.targetDate.format(
                                                DateTimeFormatter.ofPattern("d MMM", locale)
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LiquidGlassPalette.TextSecondary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .liquidGlassSurface(shape = CircleShape)
                                            .clickable { onMoveOverdueToToday(overdue.task.id) }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.move_to_today),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (dayTasks.isEmpty()) {
            item(key = "empty_glass_state") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(18.dp))
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_tasks_for_day),
                        style = MaterialTheme.typography.bodyMedium,
                        color = LiquidGlassPalette.TextSecondary
                    )
                }
            }
        } else {
            items(
                items = dayTasks,
                key = { "task_${it.task.id}_${it.targetDate}" }
            ) { instance ->
                LiquidGlassTaskCard(
                    instance = instance,
                    onToggle = { onToggleTask(instance) },
                    onToggleSubtask = onToggleSubtask,
                    onClick = { onEditTask(instance.task) }
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassTaskCard(
    instance: TaskInstance,
    onToggle: () -> Unit,
    onToggleSubtask: (Long, Boolean) -> Unit,
    onClick: () -> Unit
) {
    val task = instance.task
    var subtasksExpanded by remember(task.id) { mutableStateOf(false) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    val timePrefix = remember(task.startTime, task.durationMinutes) {
        task.startTime?.let { start ->
            val end = task.endTime
            if (end != null) "${start.format(timeFormatter)} – ${end.format(timeFormatter)}"
            else start.format(timeFormatter)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                elevated = !instance.isCompleted
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleCheckbox(
                checked = instance.isCompleted,
                onToggle = onToggle
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                val headline = if (timePrefix != null) "$timePrefix · ${task.title}" else task.title
                Text(
                    text = headline,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (instance.isCompleted) FontWeight.Normal else FontWeight.Medium,
                    textDecoration = if (instance.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (instance.isCompleted) {
                        LiquidGlassPalette.TextMuted
                    } else {
                        LiquidGlassPalette.TextPrimary
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!task.description.isNullOrBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = LiquidGlassPalette.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (task.isRecurring) {
                    Icon(
                        imageVector = Icons.Default.Repeat,
                        contentDescription = null,
                        tint = LiquidGlassPalette.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (task.reminderOffsetMinutes != null) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = null,
                        tint = LiquidGlassPalette.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (task.subtasks.isNotEmpty()) {
                    val doneSubs = task.subtasks.count { it.isCompleted }
                    Box(
                        modifier = Modifier
                            .liquidGlassSurface(shape = CircleShape)
                            .clickable { subtasksExpanded = !subtasksExpanded }
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$doneSubs/${task.subtasks.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LiquidGlassPalette.TextPrimary
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = subtasksExpanded && task.subtasks.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(start = 34.dp, top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                task.subtasks.forEach { sub ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleSubtask(sub.id, !sub.isCompleted) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassCircleCheckbox(
                            checked = sub.isCompleted,
                            onToggle = { onToggleSubtask(sub.id, !sub.isCompleted) },
                            size = 18.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = sub.title,
                            style = MaterialTheme.typography.bodyMedium,
                            textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (sub.isCompleted) LiquidGlassPalette.TextMuted
                            else LiquidGlassPalette.TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassCircleCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    size: Dp = 22.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (checked) {
                    Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(
                                LiquidGlassPalette.CoralBright,
                                LiquidGlassPalette.CoralAccent
                            )
                        )
                    )
                } else {
                    Modifier
                        .background(Color(0x14FFFFFF))
                        .border(1.4.dp, Color(0x88FFFFFF), CircleShape)
                }
            )
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.64f)
            )
        }
    }
}

@Composable
private fun FloatingGlassActionDock(
    modifier: Modifier = Modifier,
    onAddTaskClick: () -> Unit,
    onVoiceInputClick: () -> Unit
) {
    Row(
        modifier = modifier
            .liquidGlassSurface(shape = CircleShape, elevated = true)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Glowing Coral "+" Primary Action
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(54.dp)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LiquidGlassPalette.CoralGlow,
                            Color.Transparent
                        )
                    )
                )
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                LiquidGlassPalette.CoralBright,
                                LiquidGlassPalette.CoralAccent
                            )
                        )
                    )
                    .clickable(onClick = onAddTaskClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_task),
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Frosted Glass Microphone Action
        Box(
            modifier = Modifier
                .size(46.dp)
                .liquidGlassSurface(shape = CircleShape, elevated = true)
                .clickable(onClick = onVoiceInputClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = stringResource(R.string.voice_input),
                tint = LiquidGlassPalette.TextPrimary,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}
