package com.oshiro.quickcalendar.domain.voice

import com.oshiro.quickcalendar.domain.model.ParsedTaskInput
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.util.Locale

object VoiceTaskParser {

    private val russianMonths = mapOf(
        "январ" to Month.JANUARY,
        "феврал" to Month.FEBRUARY,
        "март" to Month.MARCH,
        "апрел" to Month.APRIL,
        "ма" to Month.MAY,
        "июн" to Month.JUNE,
        "июл" to Month.JULY,
        "август" to Month.AUGUST,
        "сентябр" to Month.SEPTEMBER,
        "октябр" to Month.OCTOBER,
        "ноябр" to Month.NOVEMBER,
        "декабр" to Month.DECEMBER
    )

    private val englishMonths = mapOf(
        "jan" to Month.JANUARY, "january" to Month.JANUARY,
        "feb" to Month.FEBRUARY, "february" to Month.FEBRUARY,
        "mar" to Month.MARCH, "march" to Month.MARCH,
        "apr" to Month.APRIL, "april" to Month.APRIL,
        "may" to Month.MAY,
        "jun" to Month.JUNE, "june" to Month.JUNE,
        "jul" to Month.JULY, "july" to Month.JULY,
        "aug" to Month.AUGUST, "august" to Month.AUGUST,
        "sep" to Month.SEPTEMBER, "sept" to Month.SEPTEMBER, "september" to Month.SEPTEMBER,
        "oct" to Month.OCTOBER, "october" to Month.OCTOBER,
        "nov" to Month.NOVEMBER, "november" to Month.NOVEMBER,
        "dec" to Month.DECEMBER, "december" to Month.DECEMBER
    )

    private val russianWeekdays = mapOf(
        "понедельник" to DayOfWeek.MONDAY,
        "вторник" to DayOfWeek.TUESDAY,
        "среду" to DayOfWeek.WEDNESDAY,
        "среда" to DayOfWeek.WEDNESDAY,
        "четверг" to DayOfWeek.THURSDAY,
        "пятницу" to DayOfWeek.FRIDAY,
        "пятница" to DayOfWeek.FRIDAY,
        "субботу" to DayOfWeek.SATURDAY,
        "суббота" to DayOfWeek.SATURDAY,
        "воскресенье" to DayOfWeek.SUNDAY
    )

    private val englishWeekdays = mapOf(
        "monday" to DayOfWeek.MONDAY,
        "tuesday" to DayOfWeek.TUESDAY,
        "wednesday" to DayOfWeek.WEDNESDAY,
        "thursday" to DayOfWeek.THURSDAY,
        "friday" to DayOfWeek.FRIDAY,
        "saturday" to DayOfWeek.SATURDAY,
        "sunday" to DayOfWeek.SUNDAY
    )

    private val ruRelativeTimeRegex = Regex(
        """(?i)(?:^|\s)через\s+(полчаса|час|(\d{1,3})\s*(час(?:а|ов)?|минут[уы]?|мин))(?=\s|$|[,.!?])"""
    )
    private val enRelativeTimeRegex = Regex(
        """(?i)(?:^|\s)in\s+(half\s+an\s+hour|an\s+hour|a\s+hour|(\d{1,3})\s*(hours?|hrs?|minutes?|mins?))(?=\s|$|[,.!?])"""
    )

    private val ruRelativeDaysRegex = Regex(
        """(?i)(?:^|\s)(?:на\s+)?через\s+(\d{1,3})\s*(день|дня|дней)(?=\s|$|[,.!?])"""
    )
    private val enRelativeDaysRegex = Regex(
        """(?i)(?:^|\s)in\s+(\d{1,3})\s*days?(?=\s|$|[,.!?])"""
    )

    private val ruNamedDateRegex = Regex(
        """(?i)(?:^|\s)(?:на\s+)?(\d{1,2})\s+(январ[яь]|феврал[яь]|март[а]?|апрел[яь]|ма[яй]|июн[яь]|июл[яь]|август[а]?|сентябр[яь]|октябр[яь]|ноябр[яь]|декабр[яь])(?:\s+(\d{4}))?(?=\s|$|[,.!?])"""
    )
    private val enMonthFirstDateRegex = Regex(
        """(?i)(?:^|\s)(?:on\s+)?(january|jan|february|feb|march|mar|april|apr|may|june|jun|july|jul|august|aug|september|sept|sep|october|oct|november|nov|december|dec)\s+(\d{1,2})(?:st|nd|rd|th)?(?:,?\s+(\d{4}))?(?=\s|$|[,.!?])"""
    )
    private val enDayFirstDateRegex = Regex(
        """(?i)(?:^|\s)(?:on\s+)?(\d{1,2})(?:st|nd|rd|th)?\s+(?:of\s+)?(january|jan|february|feb|march|mar|april|apr|may|june|jun|july|jul|august|aug|september|sept|sep|october|oct|november|nov|december|dec)(?:\s+(\d{4}))?(?=\s|$|[,.!?])"""
    )
    private val numericDateRegex = Regex(
        """(?i)(?:^|\s)(?:на\s+|on\s+)?(\d{1,2})[./](\d{1,2})(?:[./](\d{2,4}))?(?=\s|$|[,.!?])"""
    )

    private val ruWeekdayRegex = Regex(
        """(?i)(?:^|\s)(?:(?:в|во|на)\s+)?(?:(следующ(?:ий|ую|ее)|этот|эту)\s+)?(понедельник|вторник|среду|среда|четверг|пятницу|пятница|субботу|суббота|воскресенье)(?=\s|$|[,.!?])"""
    )
    private val enWeekdayRegex = Regex(
        """(?i)(?:^|\s)(?:(on|this|next)\s+)?(monday|tuesday|wednesday|thursday|friday|saturday|sunday)(?=\s|$|[,.!?])"""
    )

    private val ruRelDayWordRegex = Regex(
        """(?i)(?:^|\s)(?:на\s+)?(послезавтра|завтра|сегодня)(?=\s|$|[,.!?])"""
    )
    private val enRelDayWordRegex = Regex(
        """(?i)(?:^|\s)(?:for\s+|on\s+)?(day\s+after\s+tomorrow|tomorrow|today)(?=\s|$|[,.!?])"""
    )

    private val colonTimeRegex = Regex(
        """(?i)(?:^|\s)(?:(?:в|во|на|к|at)\s+)?(\d{1,2}):(\d{2})(?:\s*(am|pm|a\.m\.|p\.m\.|утра|дня|вечера|ночи))?(?=\s|$|[,.!?])"""
    )
    private val enAmPmTimeRegex = Regex(
        """(?i)(?:^|\s)(?:at\s+)?(\d{1,2})(?::(\d{2}))?\s*(am|pm|a\.m\.|p\.m\.)(?=\s|$|[,.!?])"""
    )
    private val ruWordTimeRegex = Regex(
        """(?i)(?:^|\s)(?:(?:в|во|на|к)\s+)?(\d{1,2})\s*(утра|дня|вечера|ночи|часов|часа|час)(?=\s|$|[,.!?])"""
    )
    private val prepHourOnlyRegex = Regex(
        """(?i)(?:^|\s)(?:в|во|at)\s+(\d{1,2})(?=\s|$|[,.!?])"""
    )
    private val specialTimeRegex = Regex(
        """(?i)(?:^|\s)(?:(?:в|at)\s+)?(полдень|полночь|noon|midnight)(?=\s|$|[,.!?])"""
    )

    fun parse(rawInput: String, now: LocalDateTime = LocalDateTime.now()): ParsedTaskInput {
        val original = rawInput.trim()
        if (original.isEmpty()) return ParsedTaskInput(title = "")

        var working = original
        var parsedDate: LocalDate? = null
        var parsedTime: LocalTime? = null

        // 1. Relative time ("через час", "через 30 минут", "in 2 hours", "in half an hour")
        ruRelativeTimeRegex.find(working)?.let { match ->
            val token = match.groupValues[1].lowercase(Locale.ROOT)
            val targetDt = when {
                token == "полчаса" -> now.plusMinutes(30)
                token == "час" -> now.plusHours(1)
                else -> {
                    val amount = match.groupValues[2].toLongOrNull() ?: 0L
                    val unit = match.groupValues[3].lowercase(Locale.ROOT)
                    if (unit.startsWith("час")) now.plusHours(amount) else now.plusMinutes(amount)
                }
            }
            parsedDate = targetDt.toLocalDate()
            parsedTime = targetDt.toLocalTime().withSecond(0).withNano(0)
            working = working.removeRange(match.range)
        }

        if (parsedTime == null) {
            enRelativeTimeRegex.find(working)?.let { match ->
                val token = match.groupValues[1].lowercase(Locale.ROOT)
                val targetDt = when {
                    token.startsWith("half") -> now.plusMinutes(30)
                    token.startsWith("an ") || token.startsWith("a ") -> now.plusHours(1)
                    else -> {
                        val amount = match.groupValues[2].toLongOrNull() ?: 0L
                        val unit = match.groupValues[3].lowercase(Locale.ROOT)
                        if (unit.startsWith("h")) now.plusHours(amount) else now.plusMinutes(amount)
                    }
                }
                parsedDate = targetDt.toLocalDate()
                parsedTime = targetDt.toLocalTime().withSecond(0).withNano(0)
                working = working.removeRange(match.range)
            }
        }

        // 2. Explicit dates (named month, numeric date, relative days, weekdays)
        if (parsedDate == null) {
            ruNamedDateRegex.find(working)?.let { match ->
                val day = match.groupValues[1].toIntOrNull()
                val monthWord = match.groupValues[2].lowercase(Locale.ROOT)
                val year = match.groupValues[3].toIntOrNull()
                val month = russianMonths.entries.firstOrNull { monthWord.startsWith(it.key) }?.value
                if (day != null && month != null) {
                    buildDateSafe(day, month, year, now.toLocalDate())?.let {
                        parsedDate = it
                        working = working.removeRange(match.range)
                    }
                }
            }
        }

        if (parsedDate == null) {
            enMonthFirstDateRegex.find(working)?.let { match ->
                val month = englishMonths[match.groupValues[1].lowercase(Locale.ROOT)]
                val day = match.groupValues[2].toIntOrNull()
                val year = match.groupValues[3].toIntOrNull()
                if (day != null && month != null) {
                    buildDateSafe(day, month, year, now.toLocalDate())?.let {
                        parsedDate = it
                        working = working.removeRange(match.range)
                    }
                }
            }
        }

        if (parsedDate == null) {
            enDayFirstDateRegex.find(working)?.let { match ->
                val day = match.groupValues[1].toIntOrNull()
                val month = englishMonths[match.groupValues[2].lowercase(Locale.ROOT)]
                val year = match.groupValues[3].toIntOrNull()
                if (day != null && month != null) {
                    buildDateSafe(day, month, year, now.toLocalDate())?.let {
                        parsedDate = it
                        working = working.removeRange(match.range)
                    }
                }
            }
        }

        if (parsedDate == null) {
            numericDateRegex.find(working)?.let { match ->
                val first = match.groupValues[1].toIntOrNull()
                val second = match.groupValues[2].toIntOrNull()
                val rawYear = match.groupValues[3].toIntOrNull()
                val fullYear = when {
                    rawYear == null -> null
                    rawYear < 100 -> 2000 + rawYear
                    else -> rawYear
                }
                if (first != null && second != null && second in 1..12 && first in 1..31) {
                    buildDateSafe(first, Month.of(second), fullYear, now.toLocalDate())?.let {
                        parsedDate = it
                        working = working.removeRange(match.range)
                    }
                }
            }
        }

        if (parsedDate == null) {
            ruRelativeDaysRegex.find(working)?.let { match ->
                val days = match.groupValues[1].toLongOrNull()
                if (days != null) {
                    parsedDate = now.toLocalDate().plusDays(days)
                    working = working.removeRange(match.range)
                }
            }
        }

        if (parsedDate == null) {
            enRelativeDaysRegex.find(working)?.let { match ->
                val days = match.groupValues[1].toLongOrNull()
                if (days != null) {
                    parsedDate = now.toLocalDate().plusDays(days)
                    working = working.removeRange(match.range)
                }
            }
        }

        if (parsedDate == null) {
            ruRelDayWordRegex.find(working)?.let { match ->
                parsedDate = when (match.groupValues[1].lowercase(Locale.ROOT)) {
                    "сегодня" -> now.toLocalDate()
                    "завтра" -> now.toLocalDate().plusDays(1)
                    "послезавтра" -> now.toLocalDate().plusDays(2)
                    else -> null
                }
                if (parsedDate != null) working = working.removeRange(match.range)
            }
        }

        if (parsedDate == null) {
            enRelDayWordRegex.find(working)?.let { match ->
                val word = match.groupValues[1].lowercase(Locale.ROOT)
                parsedDate = when {
                    word == "today" -> now.toLocalDate()
                    word == "tomorrow" -> now.toLocalDate().plusDays(1)
                    word.startsWith("day") -> now.toLocalDate().plusDays(2)
                    else -> null
                }
                if (parsedDate != null) working = working.removeRange(match.range)
            }
        }

        if (parsedDate == null) {
            ruWeekdayRegex.find(working)?.let { match ->
                val modifier = match.groupValues[1].lowercase(Locale.ROOT)
                val dayWord = match.groupValues[2].lowercase(Locale.ROOT)
                val targetDow = russianWeekdays[dayWord]
                if (targetDow != null) {
                    parsedDate = resolveWeekday(now.toLocalDate(), targetDow, forceNextWeek = modifier.startsWith("следующ"))
                    working = working.removeRange(match.range)
                }
            }
        }

        if (parsedDate == null) {
            enWeekdayRegex.find(working)?.let { match ->
                val modifier = match.groupValues[1].lowercase(Locale.ROOT)
                val dayWord = match.groupValues[2].lowercase(Locale.ROOT)
                val targetDow = englishWeekdays[dayWord]
                if (targetDow != null) {
                    parsedDate = resolveWeekday(now.toLocalDate(), targetDow, forceNextWeek = modifier == "next")
                    working = working.removeRange(match.range)
                }
            }
        }

        // 3. Explicit time
        if (parsedTime == null) {
            colonTimeRegex.find(working)?.let { match ->
                val h = match.groupValues[1].toIntOrNull()
                val m = match.groupValues[2].toIntOrNull()
                val period = match.groupValues[3].lowercase(Locale.ROOT)
                if (h != null && m != null && m in 0..59) {
                    adjustHour(h, period)?.let { adjustedH ->
                        parsedTime = LocalTime.of(adjustedH, m)
                        working = working.removeRange(match.range)
                    }
                }
            }
        }

        if (parsedTime == null) {
            enAmPmTimeRegex.find(working)?.let { match ->
                val h = match.groupValues[1].toIntOrNull()
                val m = match.groupValues[2].toIntOrNull() ?: 0
                val period = match.groupValues[3].lowercase(Locale.ROOT)
                if (h != null && m in 0..59) {
                    adjustHour(h, period)?.let { adjustedH ->
                        parsedTime = LocalTime.of(adjustedH, m)
                        working = working.removeRange(match.range)
                    }
                }
            }
        }

        if (parsedTime == null) {
            ruWordTimeRegex.find(working)?.let { match ->
                val h = match.groupValues[1].toIntOrNull()
                val period = match.groupValues[2].lowercase(Locale.ROOT)
                if (h != null) {
                    adjustHour(h, period)?.let { adjustedH ->
                        parsedTime = LocalTime.of(adjustedH, 0)
                        working = working.removeRange(match.range)
                    }
                }
            }
        }

        if (parsedTime == null) {
            specialTimeRegex.find(working)?.let { match ->
                val word = match.groupValues[1].lowercase(Locale.ROOT)
                parsedTime = if (word == "полдень" || word == "noon") LocalTime.NOON else LocalTime.MIDNIGHT
                working = working.removeRange(match.range)
            }
        }

        if (parsedTime == null) {
            prepHourOnlyRegex.find(working)?.let { match ->
                val h = match.groupValues[1].toIntOrNull()
                if (h != null && h in 0..23) {
                    parsedTime = LocalTime.of(h, 0)
                    working = working.removeRange(match.range)
                }
            }
        }

        val cleanedTitle = cleanTitle(working).ifBlank { original }
        return ParsedTaskInput(
            title = cleanedTitle,
            date = parsedDate,
            time = parsedTime
        )
    }

    private fun buildDateSafe(day: Int, month: Month, explicitYear: Int?, today: LocalDate): LocalDate? {
        val targetYear = explicitYear ?: today.year
        val maxDay = YearMonth.of(targetYear, month).lengthOfMonth()
        if (day !in 1..maxDay) return null
        val candidate = LocalDate.of(targetYear, month, day)
        return if (explicitYear == null && candidate.isBefore(today)) {
            val nextYearMax = YearMonth.of(targetYear + 1, month).lengthOfMonth()
            LocalDate.of(targetYear + 1, month, day.coerceAtMost(nextYearMax))
        } else {
            candidate
        }
    }

    private fun resolveWeekday(today: LocalDate, target: DayOfWeek, forceNextWeek: Boolean): LocalDate {
        var diff = target.value - today.dayOfWeek.value
        if (diff <= 0) diff += 7
        if (forceNextWeek && diff < 7) {
            // If user explicitly says "next Monday" while today is Sunday (diff=1), keep upcoming Monday;
            // if today is Monday (diff=7), that's already next Monday.
            if (today.dayOfWeek.value < target.value) {
                diff += 7
            }
        }
        return today.plusDays(diff.toLong())
    }

    private fun adjustHour(hour: Int, period: String): Int? {
        if (hour !in 0..23) return null
        return when {
            period.isEmpty() || period.startsWith("час") -> hour
            period == "am" || period == "a.m." || period == "утра" -> {
                when {
                    hour == 12 -> 0
                    hour in 0..11 -> hour
                    else -> hour
                }
            }
            period == "pm" || period == "p.m." || period == "вечера" || period == "дня" -> {
                when {
                    hour in 1..11 -> hour + 12
                    hour == 12 -> 12
                    else -> hour
                }
            }
            period == "ночи" -> {
                when {
                    hour == 12 -> 0
                    hour in 1..5 -> hour
                    else -> hour
                }
            }
            else -> hour
        }
    }

    private fun cleanTitle(raw: String): String {
        val collapsed = raw
            .replace(Regex("""\s+"""), " ")
            .trim(' ', ',', '.', '-', '–', ':', ';')
            .replace(Regex("""(?i)\s+(в|во|на|к|at|on|in|for)$"""), "")
            .replace(Regex("""(?i)^(в|во|на|к|at|on|in|for)\s+"""), "")
            .trim(' ', ',', '.', '-', '–', ':', ';')

        return collapsed.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString()
        }
    }
}
