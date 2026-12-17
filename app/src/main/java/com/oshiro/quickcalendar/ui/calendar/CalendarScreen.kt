package com.oshiro.quickcalendar.ui.calendar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.domain.model.CalendarViewMode
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.TaskInstance
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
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
    val monthHeader = remember(uiState.visibleMonth, locale) {
        val monthName = uiState.visibleMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
        "$monthName ${uiState.visibleMonth.year}"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = monthHeader,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    if (uiState.selectedDate != uiState.today) {
                        IconButton(onClick = onGoToToday) {
                            Icon(
                                imageVector = Icons.Default.Today,
                                contentDescription = stringResource(R.string.today)
                            )
                        }
                    }
                    IconButton(onClick = onNavigatePrevious) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.previous_period)
                        )
                    }
                    IconButton(onClick = onNavigateNext) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.next_period)
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmallFloatingActionButton(
                    onClick = onVoiceInputClick,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = stringResource(R.string.voice_input)
                    )
                }
                FloatingActionButton(onClick = onAddTaskClick) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.add_task)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                SegmentedButton(
                    selected = uiState.viewMode == CalendarViewMode.MONTH,
                    onClick = { onSetViewMode(CalendarViewMode.MONTH) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text(stringResource(R.string.view_month))
                }
                SegmentedButton(
                    selected = uiState.viewMode == CalendarViewMode.WEEK,
                    onClick = { onSetViewMode(CalendarViewMode.WEEK) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text(stringResource(R.string.view_week))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when (uiState.viewMode) {
                CalendarViewMode.MONTH -> MonthCalendarGrid(
                    visibleMonth = uiState.visibleMonth,
                    selectedDate = uiState.selectedDate,
                    today = uiState.today,
                    firstDayOfWeek = uiState.settings.firstDayOfWeek,
                    tasksByDate = uiState.tasksByDate,
                    onSelectDate = onSelectDate
                )

                CalendarViewMode.WEEK -> WeekCalendarStrip(
                    selectedDate = uiState.selectedDate,
                    today = uiState.today,
                    firstDayOfWeek = uiState.settings.firstDayOfWeek,
                    tasksByDate = uiState.tasksByDate,
                    onSelectDate = onSelectDate
                )
            }

            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))

            DayTasksSection(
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
    }
}

@Composable
private fun MonthCalendarGrid(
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

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdayOrder.forEach { dayOfWeek ->
                Text(
                    text = dayOfWeek.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                        .replaceFirstChar { it.titlecase(locale) },
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))

        weeks.forEach { weekRow ->
            Row(modifier = Modifier.fillMaxWidth()) {
                weekRow.forEach { date ->
                    val inMonth = YearMonth.from(date) == visibleMonth
                    val isSelected = date == selectedDate
                    val isToday = date == today
                    val instances = tasksByDate[date].orEmpty()
                    val pendingCount = instances.count { !it.isCompleted }
                    val completedCount = instances.count { it.isCompleted }

                    val bgColor = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val textColor = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        !inMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.15f)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bgColor)
                            .then(
                                if (isToday && !isSelected) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSelectDate(date) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                color = textColor
                            )
                            if (pendingCount > 0 || completedCount > 0) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(pendingCount.coerceAtMost(3)) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                    else MaterialTheme.colorScheme.primary
                                                )
                                        )
                                    }
                                    if (pendingCount == 0 && completedCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                                                    else MaterialTheme.colorScheme.outline
                                                )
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

@Composable
private fun WeekCalendarStrip(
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        weekDates.forEach { date ->
            val isSelected = date == selectedDate
            val isToday = date == today
            val dayTasks = tasksByDate[date].orEmpty()
            val pending = dayTasks.count { !it.isCompleted }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelectDate(date) },
                shape = RoundedCornerShape(14.dp),
                color = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                },
                border = if (isToday && !isSelected) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                } else {
                    null
                }
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = date.dayOfWeek.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                            .replaceFirstChar { it.titlecase(locale) },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (dayTasks.isNotEmpty()) {
                        Text(
                            text = if (pending > 0) "$pending" else "✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayTasksSection(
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
    val dateTitle = remember(selectedDate, locale) {
        val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", locale)
        selectedDate.format(formatter).replaceFirstChar { it.titlecase(locale) }
    }
    val allDayTasks = remember(dayTasks) { dayTasks.filter { it.task.isAllDay } }
    val scheduledTasks = remember(dayTasks) { dayTasks.filter { !it.task.isAllDay } }
    var overdueExpanded by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "selected_date_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dateTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (selectedDate == today) {
                    Text(
                        text = stringResource(R.string.today),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (overdueTasks.isNotEmpty() && selectedDate == today) {
            item(key = "overdue_banner") {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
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
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = if (overdueExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        AnimatedVisibility(visible = overdueExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                overdueTasks.forEach { overdue ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = overdue.isCompleted,
                                            onCheckedChange = { onToggleTask(overdue) }
                                        )
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onEditTask(overdue.task) }
                                        ) {
                                            Text(
                                                text = overdue.task.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = overdue.targetDate.format(
                                                    DateTimeFormatter.ofPattern("d MMM", locale)
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                                            )
                                        }
                                        TextButton(onClick = { onMoveOverdueToToday(overdue.task.id) }) {
                                            Text(stringResource(R.string.move_to_today))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (dayTasks.isEmpty()) {
            item(key = "empty_day") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_tasks_for_day),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            if (allDayTasks.isNotEmpty()) {
                item(key = "header_all_day") {
                    Text(
                        text = stringResource(R.string.section_all_day),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(
                    items = allDayTasks,
                    key = { "allday_${it.task.id}_${it.targetDate}" }
                ) { instance ->
                    TaskItemCard(
                        instance = instance,
                        onToggle = { onToggleTask(instance) },
                        onToggleSubtask = onToggleSubtask,
                        onClick = { onEditTask(instance.task) }
                    )
                }
            }

            if (scheduledTasks.isNotEmpty()) {
                item(key = "header_scheduled") {
                    Text(
                        text = stringResource(R.string.section_scheduled),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(
                    items = scheduledTasks,
                    key = { "timed_${it.task.id}_${it.targetDate}" }
                ) { instance ->
                    TaskItemCard(
                        instance = instance,
                        onToggle = { onToggleTask(instance) },
                        onToggleSubtask = onToggleSubtask,
                        onClick = { onEditTask(instance.task) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskItemCard(
    instance: TaskInstance,
    onToggle: () -> Unit,
    onToggleSubtask: (Long, Boolean) -> Unit,
    onClick: () -> Unit
) {
    val task = instance.task
    var subtasksExpanded by remember(task.id) { mutableStateOf(false) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (instance.isCompleted) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = instance.isCompleted,
                    onCheckedChange = { onToggle() }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (instance.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (instance.isCompleted) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )

                    val metaParts = buildList {
                        task.startTime?.let { start ->
                            val end = task.endTime
                            add(
                                if (end != null) "${start.format(timeFormatter)} – ${end.format(timeFormatter)}"
                                else start.format(timeFormatter)
                            )
                        }
                        if (!task.description.isNullOrBlank()) {
                            add(task.description)
                        }
                    }

                    if (metaParts.isNotEmpty() || task.isRecurring || task.reminderOffsetMinutes != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            if (metaParts.isNotEmpty()) {
                                Text(
                                    text = metaParts.joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            if (task.isRecurring) {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (task.reminderOffsetMinutes != null) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }

                if (task.subtasks.isNotEmpty()) {
                    val doneSubs = task.subtasks.count { it.isCompleted }
                    FilledTonalButton(
                        onClick = { subtasksExpanded = !subtasksExpanded },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$doneSubs/${task.subtasks.size}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = if (subtasksExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = subtasksExpanded && task.subtasks.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(start = 36.dp, end = 8.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    task.subtasks.forEach { sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSubtask(sub.id, !sub.isCompleted) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = sub.isCompleted,
                                onCheckedChange = { onToggleSubtask(sub.id, it) }
                            )
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (sub.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
