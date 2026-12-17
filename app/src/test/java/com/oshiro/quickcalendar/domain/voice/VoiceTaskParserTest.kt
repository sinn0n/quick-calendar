package com.oshiro.quickcalendar.domain.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class VoiceTaskParserTest {

    // Thursday, Dec 17, 2026 at 10:00
    private val anchor = LocalDateTime.of(2026, 12, 17, 10, 0)

    @Test
    fun `parses Russian tomorrow and 24h colon time`() {
        val result = VoiceTaskParser.parse("Купить молоко завтра в 18:30", anchor)
        assertEquals("Купить молоко", result.title)
        assertEquals(LocalDate.of(2026, 12, 18), result.date)
        assertEquals(LocalTime.of(18, 30), result.time)
    }

    @Test
    fun `parses Russian weekday and morning or evening time`() {
        val morning = VoiceTaskParser.parse("Созвон по проекту в пятницу в 10 утра", anchor)
        assertEquals("Созвон по проекту", morning.title)
        assertEquals(LocalDate.of(2026, 12, 18), morning.date)
        assertEquals(LocalTime.of(10, 0), morning.time)

        val evening = VoiceTaskParser.parse("Встреча с друзьями в субботу в 7 вечера", anchor)
        assertEquals("Встреча с друзьями", evening.title)
        assertEquals(LocalDate.of(2026, 12, 19), evening.date)
        assertEquals(LocalTime.of(19, 0), evening.time)
    }

    @Test
    fun `parses Russian relative time offsets`() {
        val inOneHour = VoiceTaskParser.parse("Выпить таблетку через час", anchor)
        assertEquals("Выпить таблетку", inOneHour.title)
        assertEquals(LocalDate.of(2026, 12, 17), inOneHour.date)
        assertEquals(LocalTime.of(11, 0), inOneHour.time)

        val inHalfHour = VoiceTaskParser.parse("Позвонить маме через полчаса", anchor)
        assertEquals("Позвонить маме", inHalfHour.title)
        assertEquals(LocalTime.of(10, 30), inHalfHour.time)

        val in20Min = VoiceTaskParser.parse("Проверить духовку через 20 минут", anchor)
        assertEquals("Проверить духовку", in20Min.title)
        assertEquals(LocalTime.of(10, 20), in20Min.time)
    }

    @Test
    fun `parses Russian relative days and named month dates`() {
        val afterTomorrow = VoiceTaskParser.parse("Забрать посылку послезавтра", anchor)
        assertEquals("Забрать посылку", afterTomorrow.title)
        assertEquals(LocalDate.of(2026, 12, 19), afterTomorrow.date)
        assertNull(afterTomorrow.time)

        val namedDate = VoiceTaskParser.parse("Сдать отчёт 25 декабря в 14:00", anchor)
        assertEquals("Сдать отчёт", namedDate.title)
        assertEquals(LocalDate.of(2026, 12, 25), namedDate.date)
        assertEquals(LocalTime.of(14, 0), namedDate.time)

        // Past month rolls over to next year
        val rolledDate = VoiceTaskParser.parse("Поздравить коллегу 10 января", anchor)
        assertEquals("Поздравить коллегу", rolledDate.title)
        assertEquals(LocalDate.of(2027, 1, 10), rolledDate.date)
    }

    @Test
    fun `parses Russian numeric date and in N days`() {
        val numeric = VoiceTaskParser.parse("Оплатить интернет 28.12 в 12 часов", anchor)
        assertEquals("Оплатить интернет", numeric.title)
        assertEquals(LocalDate.of(2026, 12, 28), numeric.date)
        assertEquals(LocalTime.of(12, 0), numeric.time)

        val inDays = VoiceTaskParser.parse("Поменять фильтр через 3 дня", anchor)
        assertEquals("Поменять фильтр", inDays.title)
        assertEquals(LocalDate.of(2026, 12, 20), inDays.date)
    }

    @Test
    fun `parses English tomorrow, weekday, am pm, and relative time`() {
        val tomorrow = VoiceTaskParser.parse("Buy coffee tomorrow at 8:15 am", anchor)
        assertEquals("Buy coffee", tomorrow.title)
        assertEquals(LocalDate.of(2026, 12, 18), tomorrow.date)
        assertEquals(LocalTime.of(8, 15), tomorrow.time)

        val monday = VoiceTaskParser.parse("Call Alex on Monday at 3 pm", anchor)
        assertEquals("Call Alex", monday.title)
        assertEquals(LocalDate.of(2026, 12, 21), monday.date)
        assertEquals(LocalTime.of(15, 0), monday.time)

        val inTwoHours = VoiceTaskParser.parse("Review PR in 2 hours", anchor)
        assertEquals("Review PR", inTwoHours.title)
        assertEquals(LocalDate.of(2026, 12, 17), inTwoHours.date)
        assertEquals(LocalTime.of(12, 0), inTwoHours.time)

        val namedEn = VoiceTaskParser.parse("Dentist appointment December 22 at 11:30", anchor)
        assertEquals("Dentist appointment", namedEn.title)
        assertEquals(LocalDate.of(2026, 12, 22), namedEn.date)
        assertEquals(LocalTime.of(11, 30), namedEn.time)
    }

    @Test
    fun `handles plain title without date or time and special noon`() {
        val plain = VoiceTaskParser.parse("Read a book", anchor)
        assertEquals("Read a book", plain.title)
        assertNull(plain.date)
        assertNull(plain.time)

        val noon = VoiceTaskParser.parse("Обед сегодня в полдень", anchor)
        assertEquals("Обед", noon.title)
        assertEquals(LocalDate.of(2026, 12, 17), noon.date)
        assertEquals(LocalTime.NOON, noon.time)
    }
}
