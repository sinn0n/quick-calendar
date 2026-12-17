package com.oshiro.quickcalendar.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import com.oshiro.quickcalendar.MainActivity
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.domain.model.TaskInstance
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class TodayTasksWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val tasks = runCatching {
            context.widgetEntryPoint().taskRepository().getTasksForDateOnce(today)
        }.getOrDefault(emptyList())

        provideContent {
            GlanceTheme {
                TodayTasksWidgetContent(context = context, today = today, tasks = tasks)
            }
        }
    }
}

@Composable
private fun TodayTasksWidgetContent(
    context: Context,
    today: LocalDate,
    tasks: List<TaskInstance>
) {
    val locale = Locale.getDefault()
    val dateLabel = today.format(DateTimeFormatter.ofPattern("d MMMM", locale))
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    val openTodayIntent = Intent(context, MainActivity::class.java).apply {
        putExtra(MainActivity.EXTRA_OPEN_EPOCH_DAY, today.toEpochDay())
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val addIntent = Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_ADD_TASK
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val voiceIntent = Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_VOICE_TASK
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(20.dp)
            .padding(12.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity(openTodayIntent))
            ) {
                Text(
                    text = context.getString(R.string.today),
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = dateLabel,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                )
            }

            Box(
                modifier = GlanceModifier
                    .background(GlanceTheme.colors.secondaryContainer)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clickable(actionStartActivity(voiceIntent)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "\uD83C\uDFA4",
                    style = TextStyle(fontSize = 14.sp)
                )
            }

            Spacer(modifier = GlanceModifier.width(6.dp))

            Box(
                modifier = GlanceModifier
                    .background(GlanceTheme.colors.primary)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clickable(actionStartActivity(addIntent)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    style = TextStyle(
                        color = GlanceTheme.colors.onPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        if (tasks.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity(openTodayIntent)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = context.getString(R.string.widget_empty_today),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                )
            }
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                items(tasks, itemId = { it.task.id }) { instance ->
                    val toggleParams = actionParametersOf(
                        PARAM_TASK_ID to instance.task.id,
                        PARAM_EPOCH_DAY to today.toEpochDay()
                    )
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(GlanceTheme.colors.surfaceVariant)
                            .cornerRadius(10.dp)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .clickable(actionRunCallback<ToggleTaskActionCallback>(toggleParams)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (instance.isCompleted) "☑" else "☐",
                            style = TextStyle(
                                color = if (instance.isCompleted) GlanceTheme.colors.primary
                                else GlanceTheme.colors.onSurface,
                                fontSize = 16.sp
                            )
                        )
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = instance.task.title,
                                maxLines = 1,
                                style = TextStyle(
                                    color = if (instance.isCompleted) GlanceTheme.colors.onSurfaceVariant
                                    else GlanceTheme.colors.onSurface,
                                    fontSize = 14.sp,
                                    textDecoration = if (instance.isCompleted) TextDecoration.LineThrough
                                    else TextDecoration.None
                                )
                            )
                            instance.task.startTime?.let { start ->
                                Text(
                                    text = start.format(timeFormatter),
                                    style = TextStyle(
                                        color = GlanceTheme.colors.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

class ToggleTaskActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[PARAM_TASK_ID] ?: return
        val epochDay = parameters[PARAM_EPOCH_DAY] ?: LocalDate.now().toEpochDay()
        val targetDate = LocalDate.ofEpochDay(epochDay)

        val entryPoint = context.widgetEntryPoint()
        val repo = entryPoint.taskRepository()
        val alarmController = entryPoint.alarmController()

        val nowCompleted = repo.toggleTaskCompleted(taskId, targetDate)
        val task = repo.getTaskById(taskId)
        if (task != null) {
            if (nowCompleted && !task.isRecurring) {
                alarmController.cancelTaskReminder(task.id)
            } else {
                alarmController.scheduleTaskReminder(task)
            }
        }
        entryPoint.widgetRefresher().refreshAll()
    }
}

class TodayTasksWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayTasksWidget()
}

private val PARAM_TASK_ID = ActionParameters.Key<Long>("task_id")
private val PARAM_EPOCH_DAY = ActionParameters.Key<Long>("epoch_day")
