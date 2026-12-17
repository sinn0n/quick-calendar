package com.oshiro.quickcalendar.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import com.oshiro.quickcalendar.MainActivity
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.VoiceCaptureActivity
import com.oshiro.quickcalendar.domain.model.TaskInstance
import com.oshiro.quickcalendar.domain.model.WidgetStyle
import com.oshiro.quickcalendar.ui.calendar.CalendarDateUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

class CompactCalendarWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val month = YearMonth.from(today)
        val entryPoint = context.widgetEntryPoint()
        val settings = runCatching {
            entryPoint.settingsRepository().getSettingsOnce()
        }.getOrNull()

        val firstDayOfWeek = settings?.firstDayOfWeek ?: DayOfWeek.MONDAY
        val widgetStyle = settings?.widgetStyle ?: WidgetStyle.LIQUID_GLASS

        val gridDates = CalendarDateUtils.buildMonthGrid(month, firstDayOfWeek)
        val tasksByDate = runCatching {
            entryPoint.taskRepository().getTasksInRangeOnce(gridDates.first(), gridDates.last())
        }.getOrDefault(emptyMap())
        val todayTasks = tasksByDate[today].orEmpty()

        provideContent {
            // Observe refresh nonce so Glance reliably pushes updated RemoteViews on MagicOS
            currentState<Preferences>()[WIDGET_REFRESH_NONCE]
            CompactCalendarStyledContent(
                context = context,
                spec = widgetVisualSpecFor(widgetStyle),
                today = today,
                month = month,
                firstDayOfWeek = firstDayOfWeek,
                gridDates = gridDates,
                tasksByDate = tasksByDate,
                todayTasks = todayTasks
            )
        }
    }
}

@Composable
private fun CompactCalendarStyledContent(
    context: Context,
    spec: WidgetVisualSpec,
    today: LocalDate,
    month: YearMonth,
    firstDayOfWeek: DayOfWeek,
    gridDates: List<LocalDate>,
    tasksByDate: Map<LocalDate, List<TaskInstance>>,
    todayTasks: List<TaskInstance>
) {
    val locale = Locale.getDefault()
    val dayMonth = today.format(DateTimeFormatter.ofPattern("d MMMM", locale))
    val shortDow = today.dayOfWeek.getDisplayName(JavaTextStyle.SHORT_STANDALONE, locale)
        .lowercase(locale)
        .trimEnd('.')
    val headerLabel = "$dayMonth $shortDow"

    val weekdays = CalendarDateUtils.orderedDaysOfWeek(firstDayOfWeek)
    val rows = gridDates.chunked(7)
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    val openTodayIntent = Intent(context, MainActivity::class.java).apply {
        putExtra(MainActivity.EXTRA_OPEN_EPOCH_DAY, today.toEpochDay())
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val addIntent = Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_ADD_TASK
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val voiceIntent = Intent(context, VoiceCaptureActivity::class.java).apply {
        action = VoiceCaptureActivity.ACTION_VOICE_CAPTURE
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(spec.backgroundRes))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LEFT COLUMN: Date header + compact mini month grid
        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .fillMaxHeight()
        ) {
            Text(
                text = headerLabel,
                maxLines = 1,
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .clickable(actionStartActivity(openTodayIntent)),
                style = TextStyle(
                    color = spec.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            )

            Spacer(modifier = GlanceModifier.height(5.dp))

            Row(modifier = GlanceModifier.fillMaxWidth()) {
                weekdays.forEach { dow ->
                    Text(
                        text = dow.getDisplayName(JavaTextStyle.NARROW_STANDALONE, locale)
                            .uppercase(locale),
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(
                            color = spec.textSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(2.dp))

            rows.forEach { week ->
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    week.forEach { date ->
                        val inMonth = YearMonth.from(date) == month
                        val isToday = date == today
                        val hasPending = tasksByDate[date].orEmpty().any { !it.isCompleted }
                        val openDayIntent = Intent(context, MainActivity::class.java).apply {
                            putExtra(MainActivity.EXTRA_OPEN_EPOCH_DAY, date.toEpochDay())
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }

                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .clickable(actionStartActivity(openDayIntent)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isToday) {
                                Box(
                                    modifier = GlanceModifier
                                        .size(19.dp)
                                        .background(ImageProvider(spec.todayCircleRes)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        style = TextStyle(
                                            color = spec.todayText,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    )
                                }
                            } else {
                                Text(
                                    text = date.dayOfMonth.toString(),
                                    style = TextStyle(
                                        color = when {
                                            hasPending && inMonth -> spec.accentDot
                                            inMonth -> spec.textPrimary
                                            else -> spec.textDim
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = if (hasPending) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = GlanceModifier.width(12.dp))

        // RIGHT COLUMN: Today's tasks (with instant toggle + strikethrough) + bottom-right buttons
        Box(
            modifier = GlanceModifier
                .defaultWeight()
                .fillMaxHeight()
        ) {
            if (todayTasks.isEmpty()) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .clickable(actionStartActivity(openTodayIntent)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = context.getString(R.string.widget_no_events_today),
                        style = TextStyle(
                            color = spec.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            } else {
                LazyColumn(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(bottom = 32.dp)
                ) {
                    items(
                        items = todayTasks,
                        // Encode completion state in itemId so MagicOS RemoteViewsAdapter always rebinds row
                        itemId = { (it.task.id shl 1) or (if (it.isCompleted) 1L else 0L) }
                    ) { instance ->
                        val toggleParams = actionParametersOf(
                            WIDGET_PARAM_TASK_ID to instance.task.id,
                            WIDGET_PARAM_EPOCH_DAY to today.toEpochDay()
                        )
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable(actionRunCallback<ToggleTaskActionCallback>(toggleParams)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (instance.isCompleted) "☑" else "☐",
                                style = TextStyle(
                                    color = if (instance.isCompleted) spec.checkedAccent else spec.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (instance.isCompleted) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                            Spacer(modifier = GlanceModifier.width(6.dp))
                            Column(modifier = GlanceModifier.defaultWeight()) {
                                Text(
                                    text = instance.task.title,
                                    maxLines = 1,
                                    style = TextStyle(
                                        color = if (instance.isCompleted) spec.textDim else spec.textPrimary,
                                        fontSize = 12.sp,
                                        textDecoration = if (instance.isCompleted) {
                                            TextDecoration.LineThrough
                                        } else {
                                            TextDecoration.None
                                        }
                                    )
                                )
                                instance.task.startTime?.let { start ->
                                    Text(
                                        text = start.format(timeFormatter),
                                        style = TextStyle(
                                            color = if (instance.isCompleted) spec.textDim else spec.textSecondary,
                                            fontSize = 10.sp,
                                            textDecoration = if (instance.isCompleted) {
                                                TextDecoration.LineThrough
                                            } else {
                                                TextDecoration.None
                                            }
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = GlanceModifier.fillMaxSize(),
                contentAlignment = Alignment.BottomEnd
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = GlanceModifier
                            .size(26.dp)
                            .background(ImageProvider(spec.circleButtonRes))
                            .clickable(actionStartActivity(voiceIntent)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            provider = ImageProvider(spec.micIconRes),
                            contentDescription = context.getString(R.string.voice_input),
                            modifier = GlanceModifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Box(
                        modifier = GlanceModifier
                            .size(28.dp)
                            .background(ImageProvider(spec.circleButtonRes))
                            .clickable(actionStartActivity(addIntent)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            provider = ImageProvider(spec.addIconRes),
                            contentDescription = context.getString(R.string.add_task),
                            modifier = GlanceModifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

class CompactCalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactCalendarWidget()
}
