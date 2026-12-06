package com.aipath.app.domain

data class Streak(val current: Int, val longest: Int) {
    companion object {
        val NONE = Streak(0, 0)
    }
}

/**
 * Streak rules from BUILD_SPEC.md 8.2: a day counts when at least one lesson was completed
 * that local day. `current` is the run of counted days ending today or yesterday.
 */
object StreakCalculator {

    fun calculate(countedDays: Collection<LocalDay>, today: LocalDay): Streak {
        if (countedDays.isEmpty()) return Streak.NONE
        val days = countedDays.map { it.epochDay }.toSortedSet()

        var longest = 0
        var run = 0
        var previous: Long? = null
        for (day in days) {
            run = if (previous != null && day == previous + 1) run + 1 else 1
            longest = maxOf(longest, run)
            previous = day
        }

        val end = when {
            today.epochDay in days -> today.epochDay
            today.epochDay - 1 in days -> today.epochDay - 1
            else -> return Streak(0, longest)
        }
        var current = 0
        var day = end
        while (day in days) {
            current++
            day--
        }
        return Streak(current, longest)
    }
}
