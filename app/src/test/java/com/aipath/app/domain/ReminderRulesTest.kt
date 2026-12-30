package com.aipath.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.TimeZone

class ReminderRulesTest {

    private val dhaka = TimeZone.getTimeZone("Asia/Dhaka")

    private fun millis(h: Int, m: Int) =
        ZonedDateTime.of(2026, 12, 30, h, m, 0, 0, ZoneId.of("Asia/Dhaka")).toInstant().toEpochMilli()

    @Test
    fun skipsWhenGoalMetOrDisabled() {
        assertTrue(ReminderRules.shouldNotify(enabled = true, onboardingDone = true, lessonsDoneToday = 1, dailyGoal = 2))
        assertFalse(ReminderRules.shouldNotify(enabled = true, onboardingDone = true, lessonsDoneToday = 2, dailyGoal = 2))
        assertFalse(ReminderRules.shouldNotify(enabled = false, onboardingDone = true, lessonsDoneToday = 0, dailyGoal = 2))
        assertFalse(ReminderRules.shouldNotify(enabled = true, onboardingDone = false, lessonsDoneToday = 0, dailyGoal = 2))
    }

    @Test
    fun minutesLeftIsAtLeastOne() {
        assertEquals(7, ReminderRules.minutesLeft(10, 3))
        assertEquals(1, ReminderRules.minutesLeft(10, 25))
    }

    @Test
    fun messageRotatesAndFallsBack() {
        val odd = LocalDay(20_001)
        val even = LocalDay(20_000)
        assertEquals(ReminderRules.Message.NEXT_LESSON, ReminderRules.message(odd, hasNextLesson = true, minutesToday = 5))
        assertEquals(ReminderRules.Message.MINUTES_LEFT, ReminderRules.message(even, hasNextLesson = true, minutesToday = 5))
        assertEquals(ReminderRules.Message.MINUTES_LEFT, ReminderRules.message(odd, hasNextLesson = false, minutesToday = 5))
        assertEquals(ReminderRules.Message.START_TODAY, ReminderRules.message(LocalDay(20_003), hasNextLesson = true, minutesToday = 0))
    }

    @Test
    fun delayGoesToTodayOrTomorrow() {
        // 18:30 → 20:00 today = 90 minutes.
        assertEquals(90 * 60_000L, ReminderRules.delayUntilNext(millis(18, 30), dhaka, 20 * 60))
        // 21:00 → 20:00 tomorrow = 23 hours.
        assertEquals(23 * 3_600_000L, ReminderRules.delayUntilNext(millis(21, 0), dhaka, 20 * 60))
        // Exactly at the time → tomorrow, never 0.
        assertEquals(24 * 3_600_000L, ReminderRules.delayUntilNext(millis(20, 0), dhaka, 20 * 60))
    }
}
