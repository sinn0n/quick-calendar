package com.oshiro.quickcalendar.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.oshiro.quickcalendar.MainActivity
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.TaskInstance
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun ensureChannels() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            context.getString(R.string.channel_reminders_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_reminders_desc)
            enableVibration(true)
        }

        val summaryChannel = NotificationChannel(
            CHANNEL_DAILY_SUMMARY,
            context.getString(R.string.channel_daily_summary_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_daily_summary_desc)
            enableVibration(true)
        }

        manager.createNotificationChannel(reminderChannel)
        manager.createNotificationChannel(summaryChannel)
    }

    fun showTaskReminder(task: Task, targetDate: LocalDate) {
        ensureChannels()
        if (!canPostNotifications()) return

        val notificationId = taskNotificationId(task.id)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_OPEN_EPOCH_DAY, targetDate.toEpochDay())
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val doneIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_MARK_TASK_DONE
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TARGET_EPOCH_DAY, targetDate.toEpochDay())
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(EXTRA_FROM_SUMMARY, false)
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 1,
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SNOOZE_TASK
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TARGET_EPOCH_DAY, targetDate.toEpochDay())
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subtitle = task.startTime?.let {
            context.getString(R.string.notification_task_starting, it.format(timeFormatter))
        } ?: context.getString(R.string.notification_task_all_day)

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_stat_calendar)
            .setContentTitle(task.title)
            .setContentText(subtitle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                R.drawable.ic_stat_calendar,
                context.getString(R.string.notification_action_done),
                donePendingIntent
            )
            .addAction(
                R.drawable.ic_stat_calendar,
                context.getString(R.string.notification_action_snooze),
                snoozePendingIntent
            )
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    fun showDailySummary(today: LocalDate, pendingTasks: List<TaskInstance>) {
        ensureChannels()
        if (!canPostNotifications()) return

        if (pendingTasks.isEmpty()) {
            cancelNotification(DAILY_SUMMARY_NOTIFICATION_ID)
            return
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_OPEN_EPOCH_DAY, today.toEpochDay())
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            DAILY_SUMMARY_NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val inboxStyle = NotificationCompat.InboxStyle()
            .setBigContentTitle(context.getString(R.string.notification_daily_title, pendingTasks.size))

        pendingTasks.take(6).forEach { instance ->
            val prefix = instance.task.startTime?.format(timeFormatter)?.let { "$it · " } ?: ""
            inboxStyle.addLine("$prefix${instance.task.title}")
        }

        val firstSummaryLine = pendingTasks.take(3).joinToString(", ") { it.task.title }
        val builder = NotificationCompat.Builder(context, CHANNEL_DAILY_SUMMARY)
            .setSmallIcon(R.drawable.ic_stat_calendar)
            .setContentTitle(context.getString(R.string.notification_daily_title, pendingTasks.size))
            .setContentText(firstSummaryLine)
            .setStyle(inboxStyle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(false)

        // Add up to 2 quick-complete buttons right in the daily summary notification
        pendingTasks.take(2).forEachIndexed { idx, instance ->
            val shortTitle = instance.task.title.take(18)
            val doneIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_MARK_TASK_DONE
                putExtra(EXTRA_TASK_ID, instance.task.id)
                putExtra(EXTRA_TARGET_EPOCH_DAY, today.toEpochDay())
                putExtra(EXTRA_NOTIFICATION_ID, DAILY_SUMMARY_NOTIFICATION_ID)
                putExtra(EXTRA_FROM_SUMMARY, true)
            }
            val donePi = PendingIntent.getBroadcast(
                context,
                DAILY_SUMMARY_ACTION_BASE + idx,
                doneIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                R.drawable.ic_stat_calendar,
                context.getString(R.string.notification_mark_first_done, shortTitle),
                donePi
            )
        }

        NotificationManagerCompat.from(context).notify(DAILY_SUMMARY_NOTIFICATION_ID, builder.build())
    }

    fun showTestNotification() {
        ensureChannels()
        if (!canPostNotifications()) return

        val sampleTask = Task(
            id = TEST_TASK_ID,
            title = context.getString(R.string.app_name) + " — Test",
            date = LocalDate.now()
        )
        showTaskReminder(sampleTask, LocalDate.now())
    }

    fun cancelNotification(notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }

    private fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    companion object {
        const val CHANNEL_REMINDERS = "task_reminders"
        const val CHANNEL_DAILY_SUMMARY = "daily_summary"

        const val ACTION_MARK_TASK_DONE = "com.oshiro.quickcalendar.ACTION_MARK_TASK_DONE"
        const val ACTION_SNOOZE_TASK = "com.oshiro.quickcalendar.ACTION_SNOOZE_TASK"

        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TARGET_EPOCH_DAY = "extra_target_epoch_day"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_FROM_SUMMARY = "extra_from_summary"

        const val DAILY_SUMMARY_NOTIFICATION_ID = 900_001
        private const val DAILY_SUMMARY_ACTION_BASE = 910_000
        private const val TEST_TASK_ID = -99L

        fun taskNotificationId(taskId: Long): Int = (10_000 + (taskId.hashCode() and 0x0FFF_FFFF))
    }
}
