package com.aipath.app.domain

import java.util.Calendar
import java.util.TimeZone

/** Daily reminder rules (BUILD_SPEC.md 8.6). Pure, so they are unit-tested. */
object ReminderRules {

    enum class Message { MINUTES_LEFT, NEXT_LESSON, START_TODAY }

    /** Remind only after onboarding, when enabled, and when today's goal is not met yet. */
    fun shouldNotify(enabled: Boolean, onboardingDone: Boolean, lessonsDoneToday: Int, dailyGoal: Int): Boolean =
        enabled && onboardingDone && lessonsDoneToday < dailyGoal

    /** Minutes still to learn today, at least 1. */
    fun minutesLeft(dailyMinutes: Int, minutesToday: Int): Int = (dailyMinutes - minutesToday).coerceAtLeast(1)

    /**
     * Copy rotates by day so the reminder does not repeat itself; never guilt-tripping.
     * Without a next lesson (everything done) the minutes line is used.
     */
    fun message(today: LocalDay, hasNextLesson: Boolean, minutesToday: Int): Message = when {
        minutesToday == 0 && today.epochDay % 3 == 2L -> Message.START_TODAY
        hasNextLesson && today.epochDay % 2 == 1L -> Message.NEXT_LESSON
        else -> Message.MINUTES_LEFT
    }

    /** Milliseconds from [nowMillis] to the next [minutesOfDay] (local time in [zone]), 1 min..24 h. */
    fun delayUntilNext(nowMillis: Long, zone: TimeZone, minutesOfDay: Int): Long {
        val next = Calendar.getInstance(zone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, (minutesOfDay / 60).coerceIn(0, 23))
            set(Calendar.MINUTE, (minutesOfDay % 60).coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis + 60_000L) add(Calendar.DAY_OF_MONTH, 1)
        }
        return next.timeInMillis - nowMillis
    }
}
