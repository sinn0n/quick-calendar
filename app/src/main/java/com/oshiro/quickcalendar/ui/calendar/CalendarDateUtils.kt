package com.oshiro.quickcalendar.ui.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

object CalendarDateUtils {

    fun orderedDaysOfWeek(firstDayOfWeek: DayOfWeek): List<DayOfWeek> {
        val all = DayOfWeek.entries
        val startIndex = all.indexOf(firstDayOfWeek)
        return (0 until 7).map { offset -> all[(startIndex + offset) % 7] }
    }

    fun buildMonthGrid(yearMonth: YearMonth, firstDayOfWeek: DayOfWeek): List<LocalDate> {
        val firstOfMonth = yearMonth.atDay(1)
        val gridStart = firstOfMonth.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val lastOfMonth = yearMonth.atEndOfMonth()
        val lastDayOfWeek = orderedDaysOfWeek(firstDayOfWeek).last()
        val gridEnd = lastOfMonth.with(TemporalAdjusters.nextOrSame(lastDayOfWeek))

        val dates = mutableListOf<LocalDate>()
        var cursor = gridStart
        while (!cursor.isAfter(gridEnd)) {
            dates.add(cursor)
            cursor = cursor.plusDays(1)
        }
        return dates
    }

    fun buildWeekDates(anchorDate: LocalDate, firstDayOfWeek: DayOfWeek): List<LocalDate> {
        val weekStart = anchorDate.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        return (0L..6L).map { weekStart.plusDays(it) }
    }
}
