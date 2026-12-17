package com.oshiro.quickcalendar.domain.model

import java.time.DayOfWeek

enum class RecurrenceType {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY,
    CUSTOM_DAYS
}

object WeekdayBitmask {
    fun toBitmask(days: Set<DayOfWeek>): Int {
        var mask = 0
        for (day in days) {
            mask = mask or (1 shl (day.value - 1))
        }
        return mask
    }

    fun fromBitmask(mask: Int): Set<DayOfWeek> {
        val result = mutableSetOf<DayOfWeek>()
        for (day in DayOfWeek.entries) {
            if ((mask and (1 shl (day.value - 1))) != 0) {
                result.add(day)
            }
        }
        return result
    }
}
