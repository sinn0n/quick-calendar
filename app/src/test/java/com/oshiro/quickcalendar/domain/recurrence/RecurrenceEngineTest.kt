package com.oshiro.quickcalendar.domain.recurrence

import com.oshiro.quickcalendar.domain.model.RecurrenceType
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.WeekdayBitmask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class RecurrenceEngineTest {

    @Test
    fun `weekday bitmask round trip preserves all combinations`() {
        val days = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY)
        val mask = WeekdayBitmask.toBitmask(days)
        assertEquals(days, WeekdayBitmask.fromBitmask(mask))
        assertEquals(emptySet<DayOfWeek>(), WeekdayBitmask.fromBitmask(0))
    }

    @Test
    fun `non-recurring task occurs only on its exact date`() {
        val date = LocalDate.of(2026, 12, 17)
        val task = Task(title = "Buy milk", date = date, recurrenceType = RecurrenceType.NONE)

        assertTrue(RecurrenceEngine.occursOn(task, date))
        assertFalse(RecurrenceEngine.occursOn(task, date.minusDays(1)))
        assertFalse(RecurrenceEngine.occursOn(task, date.plusDays(1)))
        assertEquals(listOf(date), RecurrenceEngine.expandTask(task, date.minusDays(5), date.plusDays(5)))
    }

    @Test
    fun `daily and custom days respect interval and end date`() {
        val start = LocalDate.of(2026, 12, 1)
        val end = LocalDate.of(2026, 12, 10)
        val task = Task(
            title = "Water plants",
            date = start,
            recurrenceType = RecurrenceType.CUSTOM_DAYS,
            recurrenceInterval = 3,
            recurrenceEndDate = end
        )

        val occurrences = RecurrenceEngine.expandTask(task, LocalDate.of(2026, 11, 28), LocalDate.of(2026, 12, 20))
        assertEquals(
            listOf(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 4),
                LocalDate.of(2026, 12, 7),
                LocalDate.of(2026, 12, 10)
            ),
            occurrences
        )
        assertFalse(RecurrenceEngine.occursOn(task, LocalDate.of(2026, 12, 13)))
    }

    @Test
    fun `weekly recurrence supports multiple selected weekdays and interval`() {
        // 2026-12-07 is Monday
        val start = LocalDate.of(2026, 12, 7)
        val task = Task(
            title = "Gym",
            date = start,
            recurrenceType = RecurrenceType.WEEKLY,
            recurrenceInterval = 2,
            recurrenceDaysOfWeek = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
        )

        val occurrences = RecurrenceEngine.expandTask(task, LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 27))
        assertEquals(
            listOf(
                LocalDate.of(2026, 12, 7),  // Week 0 Mon
                LocalDate.of(2026, 12, 9),  // Week 0 Wed
                LocalDate.of(2026, 12, 11), // Week 0 Fri
                LocalDate.of(2026, 12, 21), // Week 2 Mon
                LocalDate.of(2026, 12, 23), // Week 2 Wed
                LocalDate.of(2026, 12, 25)  // Week 2 Fri
            ),
            occurrences
        )
    }

    @Test
    fun `monthly recurrence clamps day of month for shorter months including leap year`() {
        val start = LocalDate.of(2027, 1, 31)
        val task = Task(
            title = "Pay rent",
            date = start,
            recurrenceType = RecurrenceType.MONTHLY,
            recurrenceInterval = 1
        )

        val occurrences = RecurrenceEngine.expandTask(task, LocalDate.of(2027, 1, 1), LocalDate.of(2028, 3, 5))
        assertTrue(LocalDate.of(2027, 1, 31) in occurrences)
        assertTrue(LocalDate.of(2027, 2, 28) in occurrences)
        assertTrue(LocalDate.of(2027, 3, 31) in occurrences)
        assertTrue(LocalDate.of(2027, 4, 30) in occurrences)
        assertTrue(LocalDate.of(2028, 2, 29) in occurrences) // 2028 is leap year
    }

    @Test
    fun `nextOccurrence finds nearest date and returns null after end date`() {
        val task = Task(
            title = "Standup",
            date = LocalDate.of(2026, 12, 7),
            recurrenceType = RecurrenceType.WEEKLY,
            recurrenceDaysOfWeek = setOf(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY),
            recurrenceEndDate = LocalDate.of(2026, 12, 15)
        )

        assertEquals(LocalDate.of(2026, 12, 8), RecurrenceEngine.nextOccurrence(task, LocalDate.of(2026, 12, 7)))
        assertEquals(LocalDate.of(2026, 12, 15), RecurrenceEngine.nextOccurrence(task, LocalDate.of(2026, 12, 11)))
        assertNull(RecurrenceEngine.nextOccurrence(task, LocalDate.of(2026, 12, 16)))
    }
}
