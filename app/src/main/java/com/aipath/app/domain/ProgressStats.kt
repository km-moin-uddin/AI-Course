package com.aipath.app.domain

/** One bar of the Progress chart: minutes learned from [start] to [end] (inclusive). */
data class ChartBar(
    val start: LocalDay,
    val end: LocalDay,
    val minutes: Int,
    /** The bar that contains today (drawn in teal). */
    val isCurrent: Boolean,
)

/** Numbers for the Progress screen (BUILD_SPEC.md 4.11). Pure, so they are unit-tested. */
object ProgressStats {

    /** Seven bars, Saturday → Friday of today's week. */
    fun weekBars(minutesByDay: Map<LocalDay, Int>, today: LocalDay): List<ChartBar> {
        val start = today.weekStartSaturday()
        return (0 until 7).map { offset ->
            val day = start + offset
            ChartBar(day, day, minutesByDay[day] ?: 0, isCurrent = day == today)
        }
    }

    /** Today's calendar month in blocks of 7 days: 1–7, 8–14, 15–21, 22–28, 29–end. */
    fun monthBars(minutesByDay: Map<LocalDay, Int>, today: LocalDay): List<ChartBar> {
        val first = today.firstOfMonth()
        val last = today.lastOfMonth()
        val bars = mutableListOf<ChartBar>()
        var start = first
        while (start <= last) {
            val end = minOf(start + 6, last)
            bars += ChartBar(start, end, minutesBetween(minutesByDay, start, end), today in start..end)
            start = end + 1
        }
        return bars
    }

    fun minutesBetween(minutesByDay: Map<LocalDay, Int>, start: LocalDay, end: LocalDay): Int =
        minutesByDay.entries.filter { it.key in start..end }.sumOf { it.value }

    /** Minutes in today's week (Sat–Fri) or today's month. */
    fun minutesThisWeek(minutesByDay: Map<LocalDay, Int>, today: LocalDay): Int {
        val start = today.weekStartSaturday()
        return minutesBetween(minutesByDay, start, start + 6)
    }

    fun minutesThisMonth(minutesByDay: Map<LocalDay, Int>, today: LocalDay): Int =
        minutesBetween(minutesByDay, today.firstOfMonth(), today.lastOfMonth())
}
