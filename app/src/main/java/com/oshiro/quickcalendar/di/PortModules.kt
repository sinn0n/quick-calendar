package com.oshiro.quickcalendar.di

import com.oshiro.quickcalendar.domain.model.AppSettings
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.ports.TaskAlarmController
import com.oshiro.quickcalendar.domain.ports.WidgetRefresher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PortModules {

    @Provides
    @Singleton
    fun provideTaskAlarmController(): TaskAlarmController = object : TaskAlarmController {
        override fun scheduleTaskReminder(task: Task) = Unit
        override fun cancelTaskReminder(taskId: Long) = Unit
        override suspend fun rescheduleAllTasks() = Unit
        override fun scheduleDailySummary(settings: AppSettings) = Unit
        override fun cancelDailySummary() = Unit
        override fun sendTestNotification() = Unit
        override fun snoozeTask(taskId: Long, targetDate: LocalDate, snoozeMinutes: Int) = Unit
    }

    @Provides
    @Singleton
    fun provideWidgetRefresher(): WidgetRefresher = object : WidgetRefresher {
        override suspend fun refreshAll() = Unit
    }
}
