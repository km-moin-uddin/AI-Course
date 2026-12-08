package com.aipath.app.domain

/** Daily goal from BUILD_SPEC.md 8.3: 5 min → 1 lesson, 10 → 2, 15 → 3. */
object DailyGoal {
    fun lessonsFor(dailyMinutes: Int): Int = (dailyMinutes / 5).coerceIn(1, 3)
}
