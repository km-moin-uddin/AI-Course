package com.aipath.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {

    private fun day(y: Int, m: Int, d: Int) = LocalDay.of(y, m, d)

    @Test
    fun noDaysIsZero() {
        assertEquals(Streak(0, 0), StreakCalculator.calculate(emptyList(), day(2026, 12, 6)))
    }

    @Test
    fun firstDayIsOne() {
        val today = day(2026, 12, 6)
        assertEquals(Streak(1, 1), StreakCalculator.calculate(listOf(today), today))
    }

    @Test
    fun streakEndingYesterdayStillCounts() {
        val today = day(2026, 12, 6)
        val days = listOf(today - 3, today - 2, today - 1)
        assertEquals(Streak(3, 3), StreakCalculator.calculate(days, today))
    }

    @Test
    fun gapOlderThanYesterdayResetsCurrentButKeepsLongest() {
        val today = day(2026, 12, 6)
        val days = listOf(today - 6, today - 5, today - 4, today - 3, today - 2)
        assertEquals(Streak(0, 5), StreakCalculator.calculate(days, today))
    }

    @Test
    fun crossesMonthAndYearBoundaries() {
        val days = listOf(day(2026, 12, 30), day(2026, 12, 31), day(2027, 1, 1), day(2027, 1, 2))
        assertEquals(Streak(4, 4), StreakCalculator.calculate(days, day(2027, 1, 2)))
        val march = listOf(day(2028, 2, 28), day(2028, 2, 29), day(2028, 3, 1))
        assertEquals(Streak(3, 3), StreakCalculator.calculate(march, day(2028, 3, 1)))
    }

    @Test
    fun duplicatesAndOrderDoNotMatter() {
        val today = day(2026, 12, 6)
        val days = listOf(today, today - 1, today, today - 1, today - 2)
        assertEquals(Streak(3, 3), StreakCalculator.calculate(days, today))
    }

    @Test
    fun longestIsTheBestRunEver() {
        val today = day(2026, 12, 20)
        val old = (1..7).map { day(2026, 11, it) }
        val recent = listOf(today - 1, today)
        assertEquals(Streak(2, 7), StreakCalculator.calculate(old + recent, today))
    }
}
