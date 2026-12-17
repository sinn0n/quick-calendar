package com.oshiro.quickcalendar.domain.ports

import com.oshiro.quickcalendar.domain.model.AppSettings
import com.oshiro.quickcalendar.domain.model.Task
import java.time.LocalDate

interface TaskAlarmController {
    fun scheduleTaskReminder(task: Task)
    fun cancelTaskReminder(taskId: Long)
    suspend fun rescheduleAllTasks()
    fun scheduleDailySummary(settings: AppSettings)
    fun cancelDailySummary()
    fun sendTestNotification()
    fun snoozeTask(taskId: Long, targetDate: LocalDate, snoozeMinutes: Int = 15)
}

interface WidgetRefresher {
    suspend fun refreshAll()
}
