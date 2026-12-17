package com.oshiro.quickcalendar.ui.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarDateUtilsTest {

    @Test
    fun `orderedDaysOfWeek respects Monday and Sunday start`() {
        val monOrder = CalendarDateUtils.orderedDaysOfWeek(DayOfWeek.MONDAY)
        assertEquals(DayOfWeek.MONDAY, monOrder.first())
        assertEquals(DayOfWeek.SUNDAY, monOrder.last())

        val sunOrder = CalendarDateUtils.orderedDaysOfWeek(DayOfWeek.SUNDAY)
        assertEquals(DayOfWeek.SUNDAY, sunOrder.first())
        assertEquals(DayOfWeek.SATURDAY, sunOrder.last())
    }

    @Test
    fun `buildMonthGrid covers full weeks aligned to firstDayOfWeek`() {
        val dec2026 = YearMonth.of(2026, 12)
        val gridMon = CalendarDateUtils.buildMonthGrid(dec2026, DayOfWeek.MONDAY)
        assertEquals(0, gridMon.size % 7)
        assertEquals(DayOfWeek.MONDAY, gridMon.first().dayOfWeek)
        assertEquals(DayOfWeek.SUNDAY, gridMon.last().dayOfWeek)
        assertTrue(dec2026.atDay(1) in gridMon)
        assertTrue(dec2026.atEndOfMonth() in gridMon)

        val gridSun = CalendarDateUtils.buildMonthGrid(dec2026, DayOfWeek.SUNDAY)
        assertEquals(0, gridSun.size % 7)
        assertEquals(DayOfWeek.SUNDAY, gridSun.first().dayOfWeek)
        assertEquals(DayOfWeek.SATURDAY, gridSun.last().dayOfWeek)
    }

    @Test
    fun `buildWeekDates always returns 7 consecutive days containing anchor`() {
        val anchor = LocalDate.of(2026, 12, 17) // Thursday
        val weekMon = CalendarDateUtils.buildWeekDates(anchor, DayOfWeek.MONDAY)
        assertEquals(7, weekMon.size)
        assertEquals(LocalDate.of(2026, 12, 14), weekMon.first())
        assertEquals(LocalDate.of(2026, 12, 20), weekMon.last())
        assertTrue(anchor in weekMon)

        val weekSun = CalendarDateUtils.buildWeekDates(anchor, DayOfWeek.SUNDAY)
        assertEquals(LocalDate.of(2026, 12, 13), weekSun.first())
        assertEquals(LocalDate.of(2026, 12, 19), weekSun.last())
    }
}
