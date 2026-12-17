package com.oshiro.quickcalendar.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.oshiro.quickcalendar.data.repository.SettingsRepository
import com.oshiro.quickcalendar.data.repository.TaskRepository
import com.oshiro.quickcalendar.domain.ports.TaskAlarmController
import com.oshiro.quickcalendar.domain.ports.WidgetRefresher
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@AndroidEntryPoint
class TaskReminderReceiver : BroadcastReceiver() {

    @Inject lateinit var taskRepository: TaskRepository
    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var alarmController: TaskAlarmController

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
        val epochDay = intent.getLongExtra(NotificationHelper.EXTRA_TARGET_EPOCH_DAY, Long.MIN_VALUE)
        if (taskId <= 0L || epochDay == Long.MIN_VALUE) return

        val targetDate = LocalDate.ofEpochDay(epochDay)
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val task = taskRepository.getTaskById(taskId) ?: return@launch
                val dayInstances = taskRepository.getTasksForDateOnce(targetDate)
                val instance = dayInstances.firstOrNull { it.task.id == taskId }
                if (instance != null && !instance.isCompleted) {
                    notificationHelper.showTaskReminder(task, targetDate)
                }
                if (task.isRecurring) {
                    alarmController.scheduleTaskReminder(task)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

@AndroidEntryPoint
class DailySummaryReceiver : BroadcastReceiver() {

    @Inject lateinit var taskRepository: TaskRepository
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var alarmController: TaskAlarmController

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val settings = settingsRepository.getSettingsOnce()
                if (!settings.dailySummaryEnabled) return@launch

                val today = LocalDate.now()
                val pendingTasks = taskRepository.getTasksForDateOnce(today).filter { !it.isCompleted }
                notificationHelper.showDailySummary(today, pendingTasks)

                // Re-schedule next morning explicitly (more reliable than setRepeating on MagicOS)
                alarmController.scheduleDailySummary(settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {

    @Inject lateinit var taskRepository: TaskRepository
    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var alarmController: TaskAlarmController
    @Inject lateinit var widgetRefresher: WidgetRefresher

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
        val epochDay = intent.getLongExtra(NotificationHelper.EXTRA_TARGET_EPOCH_DAY, LocalDate.now().toEpochDay())
        val notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, -1)
        val fromSummary = intent.getBooleanExtra(NotificationHelper.EXTRA_FROM_SUMMARY, false)

        val targetDate = LocalDate.ofEpochDay(epochDay)

        when (intent.action) {
            NotificationHelper.ACTION_MARK_TASK_DONE -> {
                if (taskId <= 0L) {
                    if (notificationId != -1) notificationHelper.cancelNotification(notificationId)
                    return
                }
                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        taskRepository.setTaskCompleted(taskId, targetDate, true)
                        val task = taskRepository.getTaskById(taskId)
                        if (task != null) {
                            if (task.isRecurring) {
                                alarmController.scheduleTaskReminder(task)
                            } else {
                                alarmController.cancelTaskReminder(task.id)
                            }
                        }
                        if (fromSummary) {
                            val remaining = taskRepository.getTasksForDateOnce(targetDate)
                                .filter { !it.isCompleted }
                            notificationHelper.showDailySummary(targetDate, remaining)
                        } else if (notificationId != -1) {
                            notificationHelper.cancelNotification(notificationId)
                        }
                        widgetRefresher.refreshAll()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            NotificationHelper.ACTION_SNOOZE_TASK -> {
                if (notificationId != -1) {
                    notificationHelper.cancelNotification(notificationId)
                }
                if (taskId > 0L) {
                    alarmController.snoozeTask(taskId, targetDate, SNOOZE_DEFAULT_MINUTES)
                }
            }
        }
    }

    companion object {
        const val SNOOZE_DEFAULT_MINUTES = 15
    }
}

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var alarmController: TaskAlarmController
    @Inject lateinit var widgetRefresher: WidgetRefresher

    override fun onReceive(context: Context, intent: Intent) {
        val validActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED
        )
        if (intent.action !in validActions) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                alarmController.rescheduleAllTasks()
                widgetRefresher.refreshAll()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
