package com.oshiro.quickcalendar.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.domain.model.RecurrenceType
import com.oshiro.quickcalendar.domain.model.Subtask
import com.oshiro.quickcalendar.ui.calendar.TaskEditorDraft
import com.oshiro.quickcalendar.ui.theme.LiquidGlassPalette
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    draft: TaskEditorDraft,
    onUpdateDraft: ((TaskEditorDraft) -> TaskEditorDraft) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Boolean,
    onDelete: (Long) -> Unit,
    onVoiceInputClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val locale = Locale.getDefault()
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("d MMM yyyy", locale) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    var showTitleError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var newSubtaskText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LiquidGlassPalette.SheetBackground,
        contentColor = LiquidGlassPalette.TextPrimary,
        scrimColor = Color(0xAA040A0C),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(
                        if (draft.editingTaskId == 0L) R.string.add_task else R.string.edit_task
                    ),
                    style = MaterialTheme.typography.titleLarge
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onVoiceInputClick) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = stringResource(R.string.voice_input),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (draft.editingTaskId != 0L) {
                        IconButton(onClick = { onDelete(draft.editingTaskId) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (!onSave()) {
                                showTitleError = true
                            }
                        }
                    ) {
                        Text(stringResource(R.string.save))
                    }
                }
            }

            if (draft.fromVoiceHint) {
                Text(
                    text = stringResource(R.string.voice_parsed_applied),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = draft.title,
                onValueChange = { value ->
                    showTitleError = false
                    onUpdateDraft { it.copy(title = value) }
                },
                label = { Text(stringResource(R.string.task_title_label)) },
                placeholder = { Text(stringResource(R.string.task_title_placeholder)) },
                isError = showTitleError,
                supportingText = if (showTitleError) {
                    { Text(stringResource(R.string.error_empty_title)) }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = draft.description,
                onValueChange = { value -> onUpdateDraft { it.copy(description = value) } },
                label = { Text(stringResource(R.string.task_description_label)) },
                placeholder = { Text(stringResource(R.string.task_description_placeholder)) },
                minLines = 1,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            // Date & Time Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = { showDatePicker = true },
                    label = { Text(draft.date.format(dateFormatter)) },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) }
                )
                AssistChip(
                    onClick = { showTimePicker = true },
                    label = {
                        Text(
                            draft.startTime?.format(timeFormatter)
                                ?: stringResource(R.string.task_all_day_value)
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.AccessTime, contentDescription = null) }
                )
                if (draft.startTime != null) {
                    IconButton(
                        onClick = {
                            onUpdateDraft { it.copy(startTime = null, durationMinutes = null) }
                        }
                    ) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear))
                    }
                }
            }

            // Duration chips (only when start time is selected)
            if (draft.startTime != null) {
                Text(
                    text = stringResource(R.string.task_duration_label),
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val options = listOf<Int?>(null, 15, 30, 60, 120)
                    options.forEach { minutes ->
                        val label = when (minutes) {
                            null -> stringResource(R.string.duration_none)
                            60 -> stringResource(R.string.duration_hours, 1)
                            120 -> stringResource(R.string.duration_hours, 2)
                            else -> stringResource(R.string.duration_minutes, minutes)
                        }
                        FilterChip(
                            selected = draft.durationMinutes == minutes,
                            onClick = { onUpdateDraft { it.copy(durationMinutes = minutes) } },
                            label = { Text(label) }
                        )
                    }
                }
            }

            // Reminder chips
            Text(
                text = stringResource(R.string.task_reminder_label),
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val reminderOptions = listOf<Int?>(null, 0, 5, 15, 30, 60)
                reminderOptions.forEach { offset ->
                    val label = when (offset) {
                        null -> stringResource(R.string.reminder_none)
                        0 -> stringResource(R.string.reminder_at_time)
                        else -> stringResource(R.string.reminder_minutes_before, offset)
                    }
                    FilterChip(
                        selected = draft.reminderOffsetMinutes == offset,
                        onClick = { onUpdateDraft { it.copy(reminderOffsetMinutes = offset) } },
                        label = { Text(label) }
                    )
                }
            }

            HorizontalDivider()

            // Recurrence selector
            Text(
                text = stringResource(R.string.task_recurrence_label),
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val types = listOf(
                    RecurrenceType.NONE to R.string.recurrence_none,
                    RecurrenceType.DAILY to R.string.recurrence_daily,
                    RecurrenceType.WEEKLY to R.string.recurrence_weekly,
                    RecurrenceType.MONTHLY to R.string.recurrence_monthly,
                    RecurrenceType.CUSTOM_DAYS to R.string.recurrence_custom_days
                )
                types.forEach { (type, labelRes) ->
                    FilterChip(
                        selected = draft.recurrenceType == type,
                        onClick = {
                            onUpdateDraft { current ->
                                val defaultDays = if (type == RecurrenceType.WEEKLY && current.recurrenceDaysOfWeek.isEmpty()) {
                                    setOf(current.date.dayOfWeek)
                                } else {
                                    current.recurrenceDaysOfWeek
                                }
                                current.copy(
                                    recurrenceType = type,
                                    recurrenceDaysOfWeek = defaultDays
                                )
                            }
                        },
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }

            if (draft.recurrenceType == RecurrenceType.WEEKLY) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DayOfWeek.entries.forEach { day ->
                        val selected = day in draft.recurrenceDaysOfWeek
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onUpdateDraft { current ->
                                    val updated = current.recurrenceDaysOfWeek.toMutableSet()
                                    if (selected && updated.size > 1) updated.remove(day) else updated.add(day)
                                    current.copy(recurrenceDaysOfWeek = updated)
                                }
                            },
                            label = {
                                Text(
                                    day.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                                        .replaceFirstChar { it.titlecase(locale) }
                                )
                            }
                        )
                    }
                }
            }

            if (draft.recurrenceType != RecurrenceType.NONE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.recurrence_interval_label),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                onUpdateDraft { it.copy(recurrenceInterval = (it.recurrenceInterval - 1).coerceAtLeast(1)) }
                            }
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null)
                        }
                        Text(
                            text = draft.recurrenceInterval.toString(),
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(
                            onClick = {
                                onUpdateDraft { it.copy(recurrenceInterval = (it.recurrenceInterval + 1).coerceAtMost(99)) }
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.recurrence_end_date_label),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    AssistChip(
                        onClick = { showEndDatePicker = true },
                        label = {
                            Text(
                                draft.recurrenceEndDate?.format(dateFormatter)
                                    ?: stringResource(R.string.recurrence_no_end_date)
                            )
                        }
                    )
                    if (draft.recurrenceEndDate != null) {
                        IconButton(onClick = { onUpdateDraft { it.copy(recurrenceEndDate = null) } }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear))
                        }
                    }
                }
            }

            HorizontalDivider()

            // Subtasks for larger tasks
            Text(
                text = stringResource(R.string.subtasks_label),
                style = MaterialTheme.typography.labelLarge
            )
            draft.subtasks.forEachIndexed { index, sub ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = sub.isCompleted,
                        onCheckedChange = { checked ->
                            onUpdateDraft { current ->
                                val mutable = current.subtasks.toMutableList()
                                mutable[index] = sub.copy(isCompleted = checked)
                                current.copy(subtasks = mutable)
                            }
                        }
                    )
                    Text(
                        text = sub.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    IconButton(
                        onClick = {
                            onUpdateDraft { current ->
                                val mutable = current.subtasks.toMutableList()
                                mutable.removeAt(index)
                                current.copy(subtasks = mutable)
                            }
                        }
                    ) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.delete))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newSubtaskText,
                    onValueChange = { newSubtaskText = it },
                    placeholder = { Text(stringResource(R.string.add_subtask_placeholder)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(
                    onClick = {
                        val trimmed = newSubtaskText.trim()
                        if (trimmed.isNotEmpty()) {
                            onUpdateDraft { current ->
                                current.copy(
                                    subtasks = current.subtasks + Subtask(
                                        title = trimmed,
                                        sortOrder = current.subtasks.size
                                    )
                                )
                            }
                            newSubtaskText = ""
                        }
                    }
                ) {
                    Text(stringResource(R.string.add_subtask_button))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showDatePicker) {
        val initialMillis = draft.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            onUpdateDraft { it.copy(date = picked) }
                        }
                        showDatePicker = false
                    }
                ) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showEndDatePicker) {
        val base = draft.recurrenceEndDate ?: draft.date.plusMonths(1)
        val initialMillis = base.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            onUpdateDraft { it.copy(recurrenceEndDate = picked) }
                        }
                        showEndDatePicker = false
                    }
                ) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showTimePicker) {
        val currentTime = draft.startTime ?: LocalTime.of(9, 0)
        val timeState = rememberTimePickerState(
            initialHour = currentTime.hour,
            initialMinute = currentTime.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateDraft {
                            it.copy(startTime = LocalTime.of(timeState.hour, timeState.minute))
                        }
                        showTimePicker = false
                    }
                ) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            text = { TimePicker(state = timeState) }
        )
    }
}
