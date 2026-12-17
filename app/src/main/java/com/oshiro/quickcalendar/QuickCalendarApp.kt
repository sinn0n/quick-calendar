package com.oshiro.quickcalendar

import android.app.Application
import com.oshiro.quickcalendar.domain.ports.TaskAlarmController
import com.oshiro.quickcalendar.notification.NotificationHelper
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class QuickCalendarApp : Application() {

    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var alarmController: TaskAlarmController

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        notificationHelper.ensureChannels()
        appScope.launch {
            runCatching { alarmController.rescheduleAllTasks() }
        }
    }
}
