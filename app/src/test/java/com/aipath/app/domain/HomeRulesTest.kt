package com.aipath.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.TimeZone

class HomeRulesTest {

    @Test
    fun dailyGoalFromMinutes() {
        assertEquals(1, DailyGoal.lessonsFor(5))
        assertEquals(2, DailyGoal.lessonsFor(10))
        assertEquals(3, DailyGoal.lessonsFor(15))
        assertEquals(1, DailyGoal.lessonsFor(0))
    }

    @Test
    fun greetingByHour() {
        assertEquals(Greeting.NIGHT, Greeting.forHour(4))
        assertEquals(Greeting.MORNING, Greeting.forHour(5))
        assertEquals(Greeting.MORNING, Greeting.forHour(11))
        assertEquals(Greeting.NOON, Greeting.forHour(12))
        assertEquals(Greeting.NOON, Greeting.forHour(15))
        assertEquals(Greeting.AFTERNOON, Greeting.forHour(16))
        assertEquals(Greeting.AFTERNOON, Greeting.forHour(17))
        assertEquals(Greeting.EVENING, Greeting.forHour(18))
        assertEquals(Greeting.EVENING, Greeting.forHour(20))
        assertEquals(Greeting.NIGHT, Greeting.forHour(21))
        assertEquals(Greeting.NIGHT, Greeting.forHour(0))
    }

    @Test
    fun greetingUsesLocalTime() {
        // 03:00 UTC is 09:00 in Dhaka.
        val millis = ZonedDateTime.of(2026, 12, 8, 3, 0, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli()
        assertEquals(Greeting.MORNING, Greeting.at(millis, TimeZone.getTimeZone("Asia/Dhaka")))
        assertEquals(Greeting.NIGHT, Greeting.at(millis, TimeZone.getTimeZone("UTC")))
    }
}
