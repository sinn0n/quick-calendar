package com.oshiro.quickcalendar.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class Subtask(
    val id: Long = 0L,
    val taskId: Long = 0L,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

data class Task(
    val id: Long = 0L,
    val title: String,
    val description: String? = null,
    val date: LocalDate,
    val startTime: LocalTime? = null,
    val durationMinutes: Int? = null,
    val reminderOffsetMinutes: Int? = null,
    val recurrenceType: RecurrenceType = RecurrenceType.NONE,
    val recurrenceInterval: Int = 1,
    val recurrenceDaysOfWeek: Set<DayOfWeek> = emptySet(),
    val recurrenceEndDate: LocalDate? = null,
    val subtasks: List<Subtask> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
) {
    val isAllDay: Boolean get() = startTime == null
    val isRecurring: Boolean get() = recurrenceType != RecurrenceType.NONE
    val endTime: LocalTime?
        get() = if (startTime != null && durationMinutes != null && durationMinutes > 0) {
            startTime.plusMinutes(durationMinutes.toLong())
        } else {
            null
        }
}

data class TaskInstance(
    val task: Task,
    val targetDate: LocalDate,
    val isCompleted: Boolean,
    val completedAt: Long? = null
)

data class ParsedTaskInput(
    val title: String,
    val date: LocalDate? = null,
    val time: LocalTime? = null
)

enum class CalendarViewMode {
    MONTH,
    WEEK
}

enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    RU("ru"),
    EN("en");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag.equals(tag, ignoreCase = true) } ?: SYSTEM
    }
}

enum class AppThemeStyle {
    BENTO_SOFT,
    LIQUID_GLASS,
    EDITORIAL,
    AURORA_OLED;

    val isDark: Boolean
        get() = this == LIQUID_GLASS || this == AURORA_OLED

    companion object {
        fun fromName(name: String?): AppThemeStyle =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: BENTO_SOFT
    }
}

enum class WidgetStyle {
    LIQUID_GLASS,
    BENTO_SOFT,
    LIQUID_DARK,
    EDITORIAL,
    AURORA_OLED;

    companion object {
        fun fromName(name: String?): WidgetStyle =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: LIQUID_GLASS
    }
}

data class AppSettings(
    val dailySummaryEnabled: Boolean = true,
    val dailySummaryHour: Int = 8,
    val dailySummaryMinute: Int = 30,
    val firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val defaultReminderMinutes: Int? = 15,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val themeStyle: AppThemeStyle = AppThemeStyle.BENTO_SOFT,
    val widgetStyle: WidgetStyle = WidgetStyle.LIQUID_GLASS
)
