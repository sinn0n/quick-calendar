package com.oshiro.quickcalendar.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oshiro.quickcalendar.data.repository.SettingsRepository
import com.oshiro.quickcalendar.data.repository.TaskRepository
import com.oshiro.quickcalendar.domain.model.AppLanguage
import com.oshiro.quickcalendar.domain.model.AppSettings
import com.oshiro.quickcalendar.domain.model.AppThemeStyle
import com.oshiro.quickcalendar.domain.model.WidgetStyle
import com.oshiro.quickcalendar.domain.model.CalendarViewMode
import com.oshiro.quickcalendar.domain.model.ParsedTaskInput
import com.oshiro.quickcalendar.domain.model.RecurrenceType
import com.oshiro.quickcalendar.domain.model.Subtask
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.TaskInstance
import com.oshiro.quickcalendar.domain.ports.TaskAlarmController
import com.oshiro.quickcalendar.domain.ports.WidgetRefresher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import javax.inject.Inject

data class TaskEditorDraft(
    val editingTaskId: Long = 0L,
    val title: String = "",
    val description: String = "",
    val date: LocalDate = LocalDate.now(),
    val startTime: LocalTime? = null,
    val durationMinutes: Int? = null,
    val reminderOffsetMinutes: Int? = 15,
    val recurrenceType: RecurrenceType = RecurrenceType.NONE,
    val recurrenceInterval: Int = 1,
    val recurrenceDaysOfWeek: Set<DayOfWeek> = emptySet(),
    val recurrenceEndDate: LocalDate? = null,
    val subtasks: List<Subtask> = emptyList(),
    val fromVoiceHint: Boolean = false
)

data class CalendarUiState(
    val viewMode: CalendarViewMode = CalendarViewMode.MONTH,
    val today: LocalDate = LocalDate.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val visibleMonth: YearMonth = YearMonth.now(),
    val tasksByDate: Map<LocalDate, List<TaskInstance>> = emptyMap(),
    val overdueTasks: List<TaskInstance> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val editorDraft: TaskEditorDraft? = null
) {
    val selectedDayTasks: List<TaskInstance>
        get() = tasksByDate[selectedDate].orEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val settingsDataStore: SettingsRepository,
    private val alarmController: TaskAlarmController,
    private val widgetRefresher: WidgetRefresher
) : ViewModel() {

    private val _viewMode = MutableStateFlow(CalendarViewMode.MONTH)
    private val _today = MutableStateFlow(LocalDate.now())
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _visibleMonth = MutableStateFlow(YearMonth.now())
    private val _editorDraft = MutableStateFlow<TaskEditorDraft?>(null)

    private val visibleRangeFlow = combine(
        _visibleMonth,
        _selectedDate,
        settingsDataStore.settingsFlow
    ) { month, selected, settings ->
        val grid = CalendarDateUtils.buildMonthGrid(month, settings.firstDayOfWeek)
        val week = CalendarDateUtils.buildWeekDates(selected, settings.firstDayOfWeek)
        val minDate = minOf(grid.first(), week.first())
        val maxDate = maxOf(grid.last(), week.last())
        minDate to maxDate
    }

    private val tasksByDateFlow = visibleRangeFlow.flatMapLatest { (start, end) ->
        taskRepository.observeTasksInRange(start, end)
    }

    private val overdueFlow = _today.flatMapLatest { today ->
        taskRepository.observeOverdueTasks(today)
    }

    val uiState: StateFlow<CalendarUiState> = combine(
        combine(_viewMode, _today, _selectedDate, _visibleMonth) { mode, today, selected, month ->
            Quad(mode, today, selected, month)
        },
        tasksByDateFlow,
        overdueFlow,
        settingsDataStore.settingsFlow,
        _editorDraft
    ) { nav, tasksByDate, overdue, settings, draft ->
        CalendarUiState(
            viewMode = nav.first,
            today = nav.second,
            selectedDate = nav.third,
            visibleMonth = nav.fourth,
            tasksByDate = tasksByDate,
            overdueTasks = overdue,
            settings = settings,
            editorDraft = draft
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState()
    )

    fun refreshToday() {
        val now = LocalDate.now()
        if (_today.value != now) {
            _today.value = now
        }
    }

    fun setViewMode(mode: CalendarViewMode) {
        _viewMode.value = mode
        _visibleMonth.value = YearMonth.from(_selectedDate.value)
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _visibleMonth.value = YearMonth.from(date)
    }

    fun goToToday() {
        val today = LocalDate.now()
        _today.value = today
        _selectedDate.value = today
        _visibleMonth.value = YearMonth.from(today)
    }

    fun navigatePrevious() {
        when (_viewMode.value) {
            CalendarViewMode.MONTH -> {
                val prev = _visibleMonth.value.minusMonths(1)
                _visibleMonth.value = prev
                val clampedDay = _selectedDate.value.dayOfMonth.coerceAtMost(prev.lengthOfMonth())
                _selectedDate.value = prev.atDay(clampedDay)
            }
            CalendarViewMode.WEEK -> {
                val prevDate = _selectedDate.value.minusWeeks(1)
                _selectedDate.value = prevDate
                _visibleMonth.value = YearMonth.from(prevDate)
            }
        }
    }

    fun navigateNext() {
        when (_viewMode.value) {
            CalendarViewMode.MONTH -> {
                val next = _visibleMonth.value.plusMonths(1)
                _visibleMonth.value = next
                val clampedDay = _selectedDate.value.dayOfMonth.coerceAtMost(next.lengthOfMonth())
                _selectedDate.value = next.atDay(clampedDay)
            }
            CalendarViewMode.WEEK -> {
                val nextDate = _selectedDate.value.plusWeeks(1)
                _selectedDate.value = nextDate
                _visibleMonth.value = YearMonth.from(nextDate)
            }
        }
    }

    fun openNewTaskEditor(date: LocalDate = _selectedDate.value) {
        val defaultReminder = uiState.value.settings.defaultReminderMinutes
        _editorDraft.value = TaskEditorDraft(
            date = date,
            reminderOffsetMinutes = defaultReminder
        )
    }

    fun openEditTaskEditor(task: Task) {
        _editorDraft.value = TaskEditorDraft(
            editingTaskId = task.id,
            title = task.title,
            description = task.description.orEmpty(),
            date = task.date,
            startTime = task.startTime,
            durationMinutes = task.durationMinutes,
            reminderOffsetMinutes = task.reminderOffsetMinutes,
            recurrenceType = task.recurrenceType,
            recurrenceInterval = task.recurrenceInterval,
            recurrenceDaysOfWeek = task.recurrenceDaysOfWeek,
            recurrenceEndDate = task.recurrenceEndDate,
            subtasks = task.subtasks
        )
    }

    fun applyParsedVoiceInput(parsed: ParsedTaskInput) {
        val current = _editorDraft.value
        val defaultReminder = uiState.value.settings.defaultReminderMinutes
        val targetDate = parsed.date ?: current?.date ?: _selectedDate.value
        _editorDraft.value = if (current != null) {
            current.copy(
                title = parsed.title.ifBlank { current.title },
                date = targetDate,
                startTime = parsed.time ?: current.startTime,
                fromVoiceHint = true
            )
        } else {
            TaskEditorDraft(
                title = parsed.title,
                date = targetDate,
                startTime = parsed.time,
                reminderOffsetMinutes = defaultReminder,
                fromVoiceHint = true
            )
        }
        _selectedDate.value = targetDate
        _visibleMonth.value = YearMonth.from(targetDate)
    }

    fun updateDraft(transform: (TaskEditorDraft) -> TaskEditorDraft) {
        _editorDraft.update { current -> current?.let(transform) }
    }

    fun closeEditor() {
        _editorDraft.value = null
    }

    fun saveCurrentDraft(): Boolean {
        val draft = _editorDraft.value ?: return false
        val trimmedTitle = draft.title.trim()
        if (trimmedTitle.isEmpty()) return false

        val normalizedDays = if (draft.recurrenceType == RecurrenceType.WEEKLY && draft.recurrenceDaysOfWeek.isEmpty()) {
            setOf(draft.date.dayOfWeek)
        } else {
            draft.recurrenceDaysOfWeek
        }

        val task = Task(
            id = draft.editingTaskId,
            title = trimmedTitle,
            description = draft.description.trim().takeIf { it.isNotEmpty() },
            date = draft.date,
            startTime = draft.startTime,
            durationMinutes = if (draft.startTime != null) draft.durationMinutes else null,
            reminderOffsetMinutes = draft.reminderOffsetMinutes,
            recurrenceType = draft.recurrenceType,
            recurrenceInterval = draft.recurrenceInterval.coerceAtLeast(1),
            recurrenceDaysOfWeek = normalizedDays,
            recurrenceEndDate = if (draft.recurrenceType != RecurrenceType.NONE) draft.recurrenceEndDate else null,
            subtasks = draft.subtasks.filter { it.title.isNotBlank() }
        )

        _editorDraft.value = null
        _selectedDate.value = task.date
        _visibleMonth.value = YearMonth.from(task.date)

        viewModelScope.launch {
            val savedId = taskRepository.upsertTask(task)
            val savedTask = task.copy(id = savedId)
            alarmController.scheduleTaskReminder(savedTask)
            widgetRefresher.refreshAll()
        }
        return true
    }

    fun deleteTask(taskId: Long) {
        if (_editorDraft.value?.editingTaskId == taskId) {
            _editorDraft.value = null
        }
        viewModelScope.launch {
            taskRepository.deleteTask(taskId)
            alarmController.cancelTaskReminder(taskId)
            widgetRefresher.refreshAll()
        }
    }

    fun toggleTaskCompleted(instance: TaskInstance) {
        viewModelScope.launch {
            val nowCompleted = taskRepository.toggleTaskCompleted(instance.task.id, instance.targetDate)
            if (nowCompleted && !instance.task.isRecurring) {
                alarmController.cancelTaskReminder(instance.task.id)
            } else {
                alarmController.scheduleTaskReminder(instance.task)
            }
            widgetRefresher.refreshAll()
        }
    }

    fun toggleSubtask(subtaskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            taskRepository.toggleSubtask(subtaskId, isCompleted)
            widgetRefresher.refreshAll()
        }
    }

    fun moveOverdueToToday(taskId: Long) {
        val today = LocalDate.now()
        viewModelScope.launch {
            taskRepository.moveTaskToDate(taskId, today)
            taskRepository.getTaskById(taskId)?.let { alarmController.scheduleTaskReminder(it) }
            widgetRefresher.refreshAll()
        }
    }

    fun setDailySummaryEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setDailySummaryEnabled(enabled)
            val updated = settingsDataStore.getSettingsOnce()
            if (enabled) alarmController.scheduleDailySummary(updated) else alarmController.cancelDailySummary()
        }
    }

    fun setDailySummaryTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsDataStore.setDailySummaryTime(hour, minute)
            val updated = settingsDataStore.getSettingsOnce()
            if (updated.dailySummaryEnabled) alarmController.scheduleDailySummary(updated)
        }
    }

    fun setFirstDayOfWeek(dayOfWeek: DayOfWeek) {
        viewModelScope.launch {
            settingsDataStore.setFirstDayOfWeek(dayOfWeek)
            widgetRefresher.refreshAll()
        }
    }

    fun setDefaultReminderMinutes(minutes: Int?) {
        viewModelScope.launch {
            settingsDataStore.setDefaultReminderMinutes(minutes)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsDataStore.setAppLanguage(language)
        }
    }

    fun setThemeStyle(style: AppThemeStyle) {
        viewModelScope.launch {
            settingsDataStore.setThemeStyle(style)
        }
    }

    fun setWidgetStyle(style: WidgetStyle) {
        viewModelScope.launch {
            settingsDataStore.setWidgetStyle(style)
            widgetRefresher.refreshAll()
        }
    }

    fun sendTestNotification() {
        alarmController.sendTestNotification()
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
