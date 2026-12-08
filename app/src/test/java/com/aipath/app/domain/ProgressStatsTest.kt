package com.aipath.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressStatsTest {

    private val today = LocalDay.of(2026, 12, 8) // a Tuesday; its week starts Sat 2026-12-05

    @Test
    fun monthBoundaries() {
        assertEquals(LocalDay.of(2026, 12, 1), today.firstOfMonth())
        assertEquals(LocalDay.of(2026, 12, 31), today.lastOfMonth())
        assertEquals(LocalDay.of(2028, 2, 29), LocalDay.of(2028, 2, 10).lastOfMonth())
        assertEquals(2026, today.year)
        assertEquals(12, today.month)
        assertEquals(8, today.dayOfMonth)
    }

    @Test
    fun weekBarsRunSaturdayToFridayWithTodayMarked() {
        val minutes = mapOf(LocalDay.of(2026, 12, 5) to 7, today to 12, LocalDay.of(2026, 12, 4) to 99)
        val bars = ProgressStats.weekBars(minutes, today)
        assertEquals(7, bars.size)
        assertEquals(LocalDay.of(2026, 12, 5), bars.first().start)
        assertEquals(LocalDay.of(2026, 12, 11), bars.last().start)
        assertEquals(listOf(7, 0, 0, 12, 0, 0, 0), bars.map { it.minutes })
        assertEquals(listOf(false, false, false, true, false, false, false), bars.map { it.isCurrent })
        assertEquals(19, ProgressStats.minutesThisWeek(minutes, today))
    }

    @Test
    fun monthBarsSplitIntoSevenDayBlocks() {
        val minutes = mapOf(
            LocalDay.of(2026, 12, 1) to 5,
            LocalDay.of(2026, 12, 8) to 10,
            LocalDay.of(2026, 12, 31) to 3,
            LocalDay.of(2026, 11, 30) to 50,
        )
        val bars = ProgressStats.monthBars(minutes, today)
        assertEquals(5, bars.size)
        assertEquals(listOf(1, 8, 15, 22, 29), bars.map { it.start.dayOfMonth })
        assertEquals(listOf(7, 14, 21, 28, 31), bars.map { it.end.dayOfMonth })
        assertEquals(listOf(5, 10, 0, 0, 3), bars.map { it.minutes })
        assertTrue(bars[1].isCurrent)
        assertEquals(18, ProgressStats.minutesThisMonth(minutes, today))
    }

    @Test
    fun februaryHasFourBars() {
        val bars = ProgressStats.monthBars(emptyMap(), LocalDay.of(2027, 2, 14))
        assertEquals(4, bars.size)
        assertEquals(28, bars.last().end.dayOfMonth)
    }
}
