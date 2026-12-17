package com.oshiro.quickcalendar.notification

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.oshiro.quickcalendar.data.local.QuickCalendarDatabase
import com.oshiro.quickcalendar.data.repository.SettingsRepository
import com.oshiro.quickcalendar.data.repository.TaskRepositoryImpl
import com.oshiro.quickcalendar.domain.model.AppLanguage
import com.oshiro.quickcalendar.domain.model.AppSettings
import com.oshiro.quickcalendar.domain.model.AppThemeStyle
import com.oshiro.quickcalendar.domain.model.RecurrenceType
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.TaskInstance
import com.oshiro.quickcalendar.domain.model.WidgetStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class NotificationAndAlarmTest {

    private lateinit var context: Context
    private lateinit var database: QuickCalendarDatabase
    private lateinit var repository: TaskRepositoryImpl
    private lateinit var notificationHelper: NotificationHelper
    private lateinit var scheduler: TaskAlarmScheduler

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, QuickCalendarDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TaskRepositoryImpl(database.taskDao())
        notificationHelper = NotificationHelper(context)
        val fakeSettings = object : SettingsRepository {
            private val flow = MutableStateFlow(AppSettings())
            override val settingsFlow: Flow<AppSettings> = flow
            override suspend fun getSettingsOnce(): AppSettings = flow.value
            override suspend fun setDailySummaryEnabled(enabled: Boolean) = Unit
            override suspend fun setDailySummaryTime(hour: Int, minute: Int) = Unit
            override suspend fun setFirstDayOfWeek(dayOfWeek: DayOfWeek) = Unit
            override suspend fun setDefaultReminderMinutes(minutes: Int?) = Unit
            override suspend fun setAppLanguage(language: AppLanguage) = Unit
            override suspend fun setThemeStyle(style: AppThemeStyle) = Unit
            override suspend fun setWidgetStyle(style: WidgetStyle) = Unit
        }
        scheduler = TaskAlarmScheduler(context, repository, fakeSettings, notificationHelper)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `computeNextTrigger applies reminder offset and advances recurring tasks`() {
        val now = LocalDateTime.of(2026, 12, 18, 10, 0)
        val task = Task(
            id = 1L,
            title = "Team call",
            date = LocalDate.of(2026, 12, 18),
            startTime = LocalTime.of(10, 30),
            reminderOffsetMinutes = 15
        )
        val result = scheduler.computeNextTrigger(task, now)
        assertNotNull(result)
        assertEquals(LocalDate.of(2026, 12, 18), result!!.first)
        assertEquals(LocalDateTime.of(2026, 12, 18, 10, 15), result.second)

        // Recurring daily task whose today trigger already passed should schedule for tomorrow
        val recurring = Task(
            id = 2L,
            title = "Morning vitamins",
            date = LocalDate.of(2026, 12, 1),
            startTime = LocalTime.of(8, 0),
            reminderOffsetMinutes = 0,
            recurrenceType = RecurrenceType.DAILY
        )
        val nextRecurring = scheduler.computeNextTrigger(recurring, now)
        assertNotNull(nextRecurring)
        assertEquals(LocalDate.of(2026, 12, 19), nextRecurring!!.first)
        assertEquals(LocalDateTime.of(2026, 12, 19, 8, 0), nextRecurring.second)

        // Disabled reminder yields null
        val noReminder = task.copy(reminderOffsetMinutes = null)
        assertNull(scheduler.computeNextTrigger(noReminder, now))
    }

    @Test
    fun `scheduler schedules and cancels exact alarms in AlarmManager`() = runTest {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = shadowOf(alarmManager)

        val futureTask = Task(
            id = 42L,
            title = "Dentist",
            date = LocalDate.now().plusDays(2),
            startTime = LocalTime.of(15, 0),
            reminderOffsetMinutes = 30
        )

        scheduler.scheduleTaskReminder(futureTask)
        assertEquals(1, shadowAlarmManager.scheduledAlarms.size)

        scheduler.cancelTaskReminder(42L)
        assertEquals(0, shadowAlarmManager.scheduledAlarms.size)

        scheduler.snoozeTask(42L, futureTask.date, snoozeMinutes = 15)
        assertEquals(1, shadowAlarmManager.scheduledAlarms.size)

        scheduler.scheduleDailySummary(AppSettings(dailySummaryEnabled = true, dailySummaryHour = 8, dailySummaryMinute = 30))
        assertEquals(2, shadowAlarmManager.scheduledAlarms.size)

        scheduler.cancelDailySummary()
        assertEquals(1, shadowAlarmManager.scheduledAlarms.size)
    }

    @Test
    fun `notification channels and quick action buttons are created properly`() {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNotificationManager = shadowOf(notificationManager)

        notificationHelper.ensureChannels()
        assertNotNull(notificationManager.getNotificationChannel(NotificationHelper.CHANNEL_REMINDERS))
        assertNotNull(notificationManager.getNotificationChannel(NotificationHelper.CHANNEL_DAILY_SUMMARY))

        val task = Task(
            id = 7L,
            title = "Submit quarterly report",
            date = LocalDate.now(),
            startTime = LocalTime.of(16, 0),
            reminderOffsetMinutes = 15
        )
        notificationHelper.showTaskReminder(task, task.date)

        val posted = shadowNotificationManager.getNotification(NotificationHelper.taskNotificationId(7L))
        assertNotNull(posted)
        assertEquals(2, posted.actions.size) // Done + Snooze

        // Daily summary with quick-done actions
        notificationHelper.showDailySummary(
            today = LocalDate.now(),
            pendingTasks = listOf(
                TaskInstance(task = task, targetDate = task.date, isCompleted = false)
            )
        )
        val summary = shadowNotificationManager.getNotification(NotificationHelper.DAILY_SUMMARY_NOTIFICATION_ID)
        assertNotNull(summary)
        assertTrue(summary.actions.isNotEmpty())
    }
}
