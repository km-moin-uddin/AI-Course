package com.aipath.app.domain

import java.util.Locale
import java.util.TimeZone

/**
 * A local calendar day as days since 1970-01-01. Pure Kotlin so it works on API 24 without
 * java.time desugaring. Stored in Room as "yyyy-MM-dd" (BUILD_SPEC.md 7.5).
 */
@JvmInline
value class LocalDay(val epochDay: Long) : Comparable<LocalDay> {

    operator fun plus(days: Int): LocalDay = LocalDay(epochDay + days)
    operator fun minus(days: Int): LocalDay = LocalDay(epochDay - days)
    override fun compareTo(other: LocalDay): Int = epochDay.compareTo(other.epochDay)

    /** 0 = Saturday … 6 = Friday (the Bangladesh week starts on Saturday). */
    val dayOfWeekFromSaturday: Int
        get() = Math.floorMod(epochDay + 5, 7L).toInt()

    /** Saturday of the week this day is in. */
    fun weekStartSaturday(): LocalDay = minus(dayOfWeekFromSaturday)

    /** Calendar year, month (1–12) and day of month. */
    val year: Int get() = civil()[0]
    val month: Int get() = civil()[1]
    val dayOfMonth: Int get() = civil()[2]

    /** ISO date, e.g. "2026-12-06". */
    fun toIsoString(): String {
        val (year, month, day) = civil()
        // Locale.ROOT: these strings are database keys and must never use Bangla digits.
        return String.format(Locale.ROOT, "%04d-%02d-%02d", year, month, day)
    }

    /** First day of this day's month. */
    fun firstOfMonth(): LocalDay = minus(dayOfMonth - 1)

    /** Last day of this day's month. */
    fun lastOfMonth(): LocalDay {
        val (y, m, _) = civil()
        return if (m == 12) of(y + 1, 1, 1) - 1 else of(y, m + 1, 1) - 1
    }

    private fun civil(): IntArray {
        // Civil-from-days (H. Hinnant), valid for the proleptic Gregorian calendar.
        val z = epochDay + 719_468
        val era = Math.floorDiv(z, 146_097L)
        val doe = z - era * 146_097
        val yoe = (doe - doe / 1_460 + doe / 36_524 - doe / 146_096) / 365
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val day = doy - (153 * mp + 2) / 5 + 1
        val month = if (mp < 10) mp + 3 else mp - 9
        val year = yoe + era * 400 + if (month <= 2) 1 else 0
        return intArrayOf(year.toInt(), month.toInt(), day.toInt())
    }

    override fun toString(): String = toIsoString()

    companion object {
        private const val MILLIS_PER_DAY = 86_400_000L

        /** The local day of [epochMillis] in [zone] (handles DST and zone changes). */
        fun of(epochMillis: Long, zone: TimeZone): LocalDay {
            val local = epochMillis + zone.getOffset(epochMillis)
            return LocalDay(Math.floorDiv(local, MILLIS_PER_DAY))
        }

        fun of(year: Int, month: Int, day: Int): LocalDay {
            val y = (if (month <= 2) year - 1 else year).toLong()
            val era = Math.floorDiv(y, 400L)
            val yoe = y - era * 400
            val mp = if (month > 2) month - 3 else month + 9
            val doy = (153L * mp + 2) / 5 + day - 1
            val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
            return LocalDay(era * 146_097 + doe - 719_468)
        }

        /** Parses "yyyy-MM-dd"; returns null for anything else. */
        fun parse(text: String): LocalDay? {
            val parts = text.split('-')
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull()?.takeIf { it in 1..12 } ?: return null
            val d = parts[2].toIntOrNull()?.takeIf { it in 1..31 } ?: return null
            return of(y, m, d)
        }
    }
}
