package com.oshiro.quickcalendar.domain.recurrence

import com.oshiro.quickcalendar.domain.model.RecurrenceType
import com.oshiro.quickcalendar.domain.model.Task
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

object RecurrenceEngine {

    fun occursOn(task: Task, date: LocalDate): Boolean {
        if (date.isBefore(task.date)) return false
        val endDate = task.recurrenceEndDate
        if (endDate != null && date.isAfter(endDate)) return false

        val interval = task.recurrenceInterval.coerceAtLeast(1)

        return when (task.recurrenceType) {
            RecurrenceType.NONE -> date == task.date

            RecurrenceType.DAILY, RecurrenceType.CUSTOM_DAYS -> {
                val daysBetween = ChronoUnit.DAYS.between(task.date, date)
                daysBetween >= 0 && daysBetween % interval == 0L
            }

            RecurrenceType.WEEKLY -> {
                val targetDays = task.recurrenceDaysOfWeek.ifEmpty { setOf(task.date.dayOfWeek) }
                if (date.dayOfWeek !in targetDays) return false

                val startWeekMonday = task.date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val dateWeekMonday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val weeksBetween = ChronoUnit.WEEKS.between(startWeekMonday, dateWeekMonday)
                weeksBetween >= 0 && weeksBetween % interval == 0L
            }

            RecurrenceType.MONTHLY -> {
                val startYm = YearMonth.from(task.date)
                val targetYm = YearMonth.from(date)
                val monthsBetween = ChronoUnit.MONTHS.between(startYm, targetYm)
                if (monthsBetween < 0 || monthsBetween % interval != 0L) return false

                val expectedDay = task.date.dayOfMonth.coerceAtMost(targetYm.lengthOfMonth())
                date.dayOfMonth == expectedDay
            }
        }
    }

    fun expandTask(task: Task, startDate: LocalDate, endDate: LocalDate): List<LocalDate> {
        if (endDate.isBefore(startDate)) return emptyList()
        if (endDate.isBefore(task.date)) return emptyList()

        val effectiveStart = if (startDate.isBefore(task.date)) task.date else startDate
        val effectiveEnd = task.recurrenceEndDate?.let {
            if (it.isBefore(endDate)) it else endDate
        } ?: endDate

        if (effectiveEnd.isBefore(effectiveStart)) return emptyList()

        if (task.recurrenceType == RecurrenceType.NONE) {
            return if (!task.date.isBefore(effectiveStart) && !task.date.isAfter(effectiveEnd)) {
                listOf(task.date)
            } else {
                emptyList()
            }
        }

        val results = mutableListOf<LocalDate>()
        var cursor = effectiveStart
        while (!cursor.isAfter(effectiveEnd)) {
            if (occursOn(task, cursor)) {
                results.add(cursor)
            }
            cursor = cursor.plusDays(1)
        }
        return results
    }

    fun nextOccurrence(task: Task, fromDate: LocalDate, maxSearchDays: Long = 366 * 2): LocalDate? {
        val start = if (fromDate.isBefore(task.date)) task.date else fromDate
        val limit = task.recurrenceEndDate?.let { end ->
            val maxDate = start.plusDays(maxSearchDays)
            if (end.isBefore(maxDate)) end else maxDate
        } ?: start.plusDays(maxSearchDays)

        if (limit.isBefore(start)) return null

        if (task.recurrenceType == RecurrenceType.NONE) {
            return if (!task.date.isBefore(start)) task.date else null
        }

        var cursor = start
        while (!cursor.isAfter(limit)) {
            if (occursOn(task, cursor)) return cursor
            cursor = cursor.plusDays(1)
        }
        return null
    }
}
