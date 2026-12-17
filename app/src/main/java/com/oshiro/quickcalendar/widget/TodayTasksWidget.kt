package com.oshiro.quickcalendar.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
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
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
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
            TodayTasksWidgetContent(context = context, today = today, tasks = tasks)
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

    val whitePrimary = ColorProvider(Color(0xF2FFFFFF))
    val whiteSecondary = ColorProvider(Color(0xCCFFFFFF))
    val whiteDim = ColorProvider(Color(0x70FFFFFF))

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
            .background(ImageProvider(R.drawable.widget_liquid_glass_bg))
            .padding(horizontal = 14.dp, vertical = 12.dp)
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
                    text = "${context.getString(R.string.today)} · $dateLabel",
                    maxLines = 1,
                    style = TextStyle(
                        color = whitePrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Box(
                modifier = GlanceModifier
                    .size(28.dp)
                    .background(ImageProvider(R.drawable.widget_glass_circle_btn))
                    .clickable(actionStartActivity(voiceIntent)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_mic_white),
                    contentDescription = context.getString(R.string.voice_input),
                    modifier = GlanceModifier.size(15.dp)
                )
            }

            Spacer(modifier = GlanceModifier.width(6.dp))

            Box(
                modifier = GlanceModifier
                    .size(28.dp)
                    .background(ImageProvider(R.drawable.widget_glass_circle_btn))
                    .clickable(actionStartActivity(addIntent)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_add_white),
                    contentDescription = context.getString(R.string.add_task),
                    modifier = GlanceModifier.size(16.dp)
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
                    text = context.getString(R.string.widget_no_events_today),
                    style = TextStyle(
                        color = whiteSecondary,
                        fontSize = 13.sp
                    )
                )
            }
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                items(tasks, itemId = { it.task.id }) { instance ->
                    val toggleParams = actionParametersOf(
                        WIDGET_PARAM_TASK_ID to instance.task.id,
                        WIDGET_PARAM_EPOCH_DAY to today.toEpochDay()
                    )
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .background(ImageProvider(R.drawable.widget_glass_item_bg))
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .clickable(actionRunCallback<ToggleTaskActionCallback>(toggleParams)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (instance.isCompleted) "☑" else "☐",
                            style = TextStyle(
                                color = if (instance.isCompleted) whiteDim else whitePrimary,
                                fontSize = 15.sp
                            )
                        )
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = instance.task.title,
                                maxLines = 1,
                                style = TextStyle(
                                    color = if (instance.isCompleted) whiteDim else whitePrimary,
                                    fontSize = 13.sp,
                                    textDecoration = if (instance.isCompleted) TextDecoration.LineThrough
                                    else TextDecoration.None
                                )
                            )
                            instance.task.startTime?.let { start ->
                                Text(
                                    text = start.format(timeFormatter),
                                    style = TextStyle(
                                        color = whiteSecondary,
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
        val taskId = parameters[WIDGET_PARAM_TASK_ID] ?: return
        val epochDay = parameters[WIDGET_PARAM_EPOCH_DAY] ?: LocalDate.now().toEpochDay()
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

internal val WIDGET_PARAM_TASK_ID = ActionParameters.Key<Long>("task_id")
internal val WIDGET_PARAM_EPOCH_DAY = ActionParameters.Key<Long>("epoch_day")
