package com.oshiro.quickcalendar.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.oshiro.quickcalendar.MainActivity
import com.oshiro.quickcalendar.domain.model.TaskInstance
import com.oshiro.quickcalendar.ui.calendar.CalendarDateUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

class CompactCalendarWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val month = YearMonth.from(today)
        val entryPoint = context.widgetEntryPoint()
        val firstDayOfWeek = runCatching {
            entryPoint.settingsRepository().getSettingsOnce().firstDayOfWeek
        }.getOrDefault(DayOfWeek.MONDAY)

        val gridDates = CalendarDateUtils.buildMonthGrid(month, firstDayOfWeek)
        val tasksByDate = runCatching {
            entryPoint.taskRepository().getTasksInRangeOnce(gridDates.first(), gridDates.last())
        }.getOrDefault(emptyMap())

        provideContent {
            GlanceTheme {
                CompactCalendarWidgetContent(
                    context = context,
                    today = today,
                    month = month,
                    firstDayOfWeek = firstDayOfWeek,
                    gridDates = gridDates,
                    tasksByDate = tasksByDate
                )
            }
        }
    }
}

@Composable
private fun CompactCalendarWidgetContent(
    context: Context,
    today: LocalDate,
    month: YearMonth,
    firstDayOfWeek: DayOfWeek,
    gridDates: List<LocalDate>,
    tasksByDate: Map<LocalDate, List<TaskInstance>>
) {
    val locale = Locale.getDefault()
    val monthTitle = month.month.getDisplayName(JavaTextStyle.FULL_STANDALONE, locale)
        .replaceFirstChar { it.titlecase(locale) } + " ${month.year}"
    val weekdays = CalendarDateUtils.orderedDaysOfWeek(firstDayOfWeek)
    val rows = gridDates.chunked(7)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(20.dp)
            .padding(10.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = monthTitle,
                modifier = GlanceModifier.defaultWeight(),
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            val addIntent = Intent(context, MainActivity::class.java).apply {
                action = MainActivity.ACTION_ADD_TASK
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            Box(
                modifier = GlanceModifier
                    .background(GlanceTheme.colors.primary)
                    .cornerRadius(10.dp)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .clickable(actionStartActivity(addIntent)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    style = TextStyle(
                        color = GlanceTheme.colors.onPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(6.dp))

        Row(modifier = GlanceModifier.fillMaxWidth()) {
            weekdays.forEach { dow ->
                Text(
                    text = dow.getDisplayName(JavaTextStyle.NARROW_STANDALONE, locale),
                    modifier = GlanceModifier.defaultWeight(),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(4.dp))

        rows.forEach { week ->
            Row(
                modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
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

                    val cellMod = if (isToday) {
                        GlanceModifier
                            .defaultWeight()
                            .background(GlanceTheme.colors.primary)
                            .cornerRadius(8.dp)
                            .padding(vertical = 2.dp)
                            .clickable(actionStartActivity(openDayIntent))
                    } else {
                        GlanceModifier
                            .defaultWeight()
                            .padding(vertical = 2.dp)
                            .clickable(actionStartActivity(openDayIntent))
                    }

                    Column(
                        modifier = cellMod,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = date.dayOfMonth.toString(),
                            style = TextStyle(
                                color = when {
                                    isToday -> GlanceTheme.colors.onPrimary
                                    inMonth -> GlanceTheme.colors.onSurface
                                    else -> GlanceTheme.colors.onSurfaceVariant
                                },
                                fontSize = 12.sp,
                                fontWeight = if (isToday || hasPending) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        )
                        if (hasPending) {
                            Text(
                                text = "•",
                                style = TextStyle(
                                    color = if (isToday) GlanceTheme.colors.onPrimary
                                    else GlanceTheme.colors.primary,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

class CompactCalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactCalendarWidget()
}
