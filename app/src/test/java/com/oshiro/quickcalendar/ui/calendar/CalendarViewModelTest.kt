package com.oshiro.quickcalendar.ui.calendar

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.oshiro.quickcalendar.data.local.QuickCalendarDatabase
import com.oshiro.quickcalendar.data.repository.SettingsRepository
import com.oshiro.quickcalendar.data.repository.TaskRepositoryImpl
import com.oshiro.quickcalendar.domain.model.AppLanguage
import com.oshiro.quickcalendar.domain.model.AppSettings
import com.oshiro.quickcalendar.domain.model.AppThemeStyle
import com.oshiro.quickcalendar.domain.model.CalendarViewMode
import com.oshiro.quickcalendar.domain.model.ParsedTaskInput
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.WidgetStyle
import com.oshiro.quickcalendar.domain.ports.TaskAlarmController
import com.oshiro.quickcalendar.domain.ports.WidgetRefresher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.Executor

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CalendarViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var database: QuickCalendarDatabase
    private lateinit var repository: TaskRepositoryImpl
    private lateinit var fakeSettings: FakeSettingsRepository
    private lateinit var fakeAlarmController: FakeAlarmController
    private lateinit var fakeWidgetRefresher: FakeWidgetRefresher
    private lateinit var viewModel: CalendarViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val directExecutor = Executor { it.run() }
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, QuickCalendarDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(directExecutor)
            .setTransactionExecutor(directExecutor)
            .build()
        repository = TaskRepositoryImpl(database.taskDao())
        fakeSettings = FakeSettingsRepository()
        fakeAlarmController = FakeAlarmController()
        fakeWidgetRefresher = FakeWidgetRefresher()
        viewModel = CalendarViewModel(
            taskRepository = repository,
            settingsDataStore = fakeSettings,
            alarmController = fakeAlarmController,
            widgetRefresher = fakeWidgetRefresher
        )
    }

    @After
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `voice input prefills draft and saving schedules alarm and refreshes widgets`() = runTest {
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        val targetDate = LocalDate.now().plusDays(1)
        val targetTime = LocalTime.of(18, 30)
        viewModel.applyParsedVoiceInput(
            ParsedTaskInput(title = "Buy milk", date = targetDate, time = targetTime)
        )
        advanceUntilIdle()

        val draft = viewModel.uiState.value.editorDraft
        assertNotNull(draft)
        assertEquals("Buy milk", draft!!.title)
        assertEquals(targetDate, draft.date)
        assertEquals(targetTime, draft.startTime)
        assertTrue(draft.fromVoiceHint)

        assertTrue(viewModel.saveCurrentDraft())
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.editorDraft)
        assertEquals(1, fakeAlarmController.scheduledTasks.size)
        assertEquals("Buy milk", fakeAlarmController.scheduledTasks.single().title)
        assertTrue(fakeWidgetRefresher.refreshCount >= 1)

        val savedTasks = repository.getTasksForDateOnce(targetDate)
        assertEquals(1, savedTasks.size)
        assertEquals("Buy milk", savedTasks.single().task.title)
        collectJob.cancel()
    }

    @Test
    fun `empty title cannot be saved`() = runTest {
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.openNewTaskEditor()
        viewModel.updateDraft { it.copy(title = "   ") }
        advanceUntilIdle()

        assertFalse(viewModel.saveCurrentDraft())
        assertNotNull(viewModel.uiState.value.editorDraft)
        collectJob.cancel()
    }

    @Test
    fun `view mode switches between month and week and navigates periods`() = runTest {
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        val initialDate = LocalDate.of(2026, 12, 17)
        viewModel.selectDate(initialDate)
        advanceUntilIdle()

        viewModel.navigateNext()
        advanceUntilIdle()
        assertEquals(2027, viewModel.uiState.value.visibleMonth.year)
        assertEquals(1, viewModel.uiState.value.visibleMonth.monthValue)

        viewModel.setViewMode(CalendarViewMode.WEEK)
        viewModel.selectDate(initialDate)
        viewModel.navigatePrevious()
        advanceUntilIdle()
        assertEquals(initialDate.minusWeeks(1), viewModel.uiState.value.selectedDate)
        collectJob.cancel()
    }

    @Test
    fun `toggling completion and deleting task updates repository and alarms`() = runTest {
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        val date = LocalDate.now()
        val id = repository.upsertTask(Task(title = "Submit report", date = date, startTime = LocalTime.of(14, 0)))
        val instance = repository.getTasksForDateOnce(date).single()

        viewModel.toggleTaskCompleted(instance)
        advanceUntilIdle()
        assertTrue(repository.getTasksForDateOnce(date).single().isCompleted)
        assertTrue(id in fakeAlarmController.canceledIds)

        viewModel.deleteTask(id)
        advanceUntilIdle()
        assertNull(repository.getTaskById(id))
        collectJob.cancel()
    }

    @Test
    fun `switching all four calendar themes updates state cleanly`() = runTest {
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()
        assertEquals(AppThemeStyle.BENTO_SOFT, viewModel.uiState.value.settings.themeStyle)

        for (style in AppThemeStyle.entries) {
            viewModel.setThemeStyle(style)
            advanceUntilIdle()
            assertEquals(style, viewModel.uiState.value.settings.themeStyle)
        }
        collectJob.cancel()
    }

    @Test
    fun `switching all five widget styles updates state and triggers widget refresh`() = runTest {
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()
        assertEquals(WidgetStyle.LIQUID_GLASS, viewModel.uiState.value.settings.widgetStyle)

        val before = fakeWidgetRefresher.refreshCount
        for (style in WidgetStyle.entries) {
            viewModel.setWidgetStyle(style)
            advanceUntilIdle()
            assertEquals(style, viewModel.uiState.value.settings.widgetStyle)
        }
        assertEquals(before + WidgetStyle.entries.size, fakeWidgetRefresher.refreshCount)
        collectJob.cancel()
    }

    private class FakeSettingsRepository : SettingsRepository {
        private val state = MutableStateFlow(AppSettings())
        override val settingsFlow: Flow<AppSettings> = state
        override suspend fun getSettingsOnce(): AppSettings = state.value
        override suspend fun setDailySummaryEnabled(enabled: Boolean) {
            state.value = state.value.copy(dailySummaryEnabled = enabled)
        }
        override suspend fun setDailySummaryTime(hour: Int, minute: Int) {
            state.value = state.value.copy(dailySummaryHour = hour, dailySummaryMinute = minute)
        }
        override suspend fun setFirstDayOfWeek(dayOfWeek: DayOfWeek) {
            state.value = state.value.copy(firstDayOfWeek = dayOfWeek)
        }
        override suspend fun setDefaultReminderMinutes(minutes: Int?) {
            state.value = state.value.copy(defaultReminderMinutes = minutes)
        }
        override suspend fun setAppLanguage(language: AppLanguage) {
            state.value = state.value.copy(appLanguage = language)
        }
        override suspend fun setThemeStyle(style: AppThemeStyle) {
            state.value = state.value.copy(themeStyle = style)
        }
        override suspend fun setWidgetStyle(style: WidgetStyle) {
            state.value = state.value.copy(widgetStyle = style)
        }
    }

    private class FakeAlarmController : TaskAlarmController {
        val scheduledTasks = mutableListOf<Task>()
        val canceledIds = mutableListOf<Long>()
        override fun scheduleTaskReminder(task: Task) { scheduledTasks.add(task) }
        override fun cancelTaskReminder(taskId: Long) { canceledIds.add(taskId) }
        override suspend fun rescheduleAllTasks() = Unit
        override fun scheduleDailySummary(settings: AppSettings) = Unit
        override fun cancelDailySummary() = Unit
        override fun sendTestNotification() = Unit
        override fun snoozeTask(taskId: Long, targetDate: LocalDate, snoozeMinutes: Int) = Unit
    }

    private class FakeWidgetRefresher : WidgetRefresher {
        var refreshCount = 0
        override suspend fun refreshAll() { refreshCount++ }
    }
}
