package com.oshiro.quickcalendar.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.oshiro.quickcalendar.data.repository.SettingsRepository
import com.oshiro.quickcalendar.data.repository.TaskRepository
import com.oshiro.quickcalendar.domain.model.AppSettings
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.ports.TaskAlarmController
import com.oshiro.quickcalendar.domain.recurrence.RecurrenceEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskAlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val taskRepository: TaskRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationHelper: NotificationHelper
) : TaskAlarmController {

    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun scheduleTaskReminder(task: Task) {
        val offsetMinutes = task.reminderOffsetMinutes
        if (offsetMinutes == null || task.id <= 0L) {
            cancelTaskReminder(task.id)
            return
        }

        val now = LocalDateTime.now()
        val nextTrigger = computeNextTrigger(task, now) ?: run {
            cancelTaskReminder(task.id)
            return
        }

        val triggerMillis = nextTrigger.second.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            action = ACTION_TASK_REMINDER_ALARM
            putExtra(NotificationHelper.EXTRA_TASK_ID, task.id)
            putExtra(NotificationHelper.EXTRA_TARGET_EPOCH_DAY, nextTrigger.first.toEpochDay())
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskAlarmRequestCode(task.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(triggerMillis, pendingIntent)
    }

    override fun cancelTaskReminder(taskId: Long) {
        if (taskId <= 0L) return
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            action = ACTION_TASK_REMINDER_ALARM
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskAlarmRequestCode(taskId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    override fun snoozeTask(taskId: Long, targetDate: LocalDate, snoozeMinutes: Int) {
        if (taskId <= 0L) return
        val triggerMillis = System.currentTimeMillis() + snoozeMinutes.coerceAtLeast(1) * 60_000L
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            action = ACTION_TASK_REMINDER_ALARM
            putExtra(NotificationHelper.EXTRA_TASK_ID, taskId)
            putExtra(NotificationHelper.EXTRA_TARGET_EPOCH_DAY, targetDate.toEpochDay())
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            snoozeRequestCode(taskId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(triggerMillis, pendingIntent)
    }

    override suspend fun rescheduleAllTasks() {
        val tasks = taskRepository.getAllTasksOnce()
        for (task in tasks) {
            if (task.reminderOffsetMinutes != null) {
                scheduleTaskReminder(task)
            }
        }
        val settings = settingsRepository.getSettingsOnce()
        if (settings.dailySummaryEnabled) {
            scheduleDailySummary(settings)
        } else {
            cancelDailySummary()
        }
    }

    override fun scheduleDailySummary(settings: AppSettings) {
        if (!settings.dailySummaryEnabled) {
            cancelDailySummary()
            return
        }
        val now = LocalDateTime.now()
        var target = LocalDateTime.of(
            now.toLocalDate(),
            LocalTime.of(settings.dailySummaryHour.coerceIn(0, 23), settings.dailySummaryMinute.coerceIn(0, 59))
        )
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        val triggerMillis = target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = Intent(context, DailySummaryReceiver::class.java).apply {
            action = ACTION_DAILY_SUMMARY_ALARM
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_SUMMARY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(triggerMillis, pendingIntent)
    }

    override fun cancelDailySummary() {
        val intent = Intent(context, DailySummaryReceiver::class.java).apply {
            action = ACTION_DAILY_SUMMARY_ALARM
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_SUMMARY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    override fun sendTestNotification() {
        notificationHelper.showTestNotification()
    }

    internal fun computeNextTrigger(task: Task, now: LocalDateTime): Pair<LocalDate, LocalDateTime>? {
        val offset = task.reminderOffsetMinutes ?: return null
        val baseTime = task.startTime ?: DEFAULT_ALL_DAY_REMINDER_TIME
        var searchFrom = now.toLocalDate()

        repeat(5) {
            val nextDate = RecurrenceEngine.nextOccurrence(task, searchFrom) ?: return null
            val triggerTime = LocalDateTime.of(nextDate, baseTime).minusMinutes(offset.toLong())
            if (triggerTime.isAfter(now)) {
                return nextDate to triggerTime
            }
            if (!task.isRecurring) return null
            searchFrom = nextDate.plusDays(1)
        }
        return null
    }

    private fun scheduleExactOrFallback(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    companion object {
        const val ACTION_TASK_REMINDER_ALARM = "com.oshiro.quickcalendar.ACTION_TASK_REMINDER_ALARM"
        const val ACTION_DAILY_SUMMARY_ALARM = "com.oshiro.quickcalendar.ACTION_DAILY_SUMMARY_ALARM"
        private const val DAILY_SUMMARY_REQUEST_CODE = 800_001
        private val DEFAULT_ALL_DAY_REMINDER_TIME = LocalTime.of(9, 0)

        fun taskAlarmRequestCode(taskId: Long): Int = (200_000 + (taskId.toInt() and 0xFFFF))
        fun snoozeRequestCode(taskId: Long): Int = (300_000 + (taskId.toInt() and 0xFFFF))
    }
}
