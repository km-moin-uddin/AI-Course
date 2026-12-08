package com.aipath.app.domain

import java.util.Calendar
import java.util.TimeZone

/** Home greeting by local hour (BUILD_SPEC.md 4.4). */
enum class Greeting {
    /** 5–11 */
    MORNING,

    /** 12–15 */
    NOON,

    /** 16–17 */
    AFTERNOON,

    /** 18–20 */
    EVENING,

    /** 21–4 */
    NIGHT;

    companion object {
        fun forHour(hour: Int): Greeting = when (hour) {
            in 5..11 -> MORNING
            in 12..15 -> NOON
            in 16..17 -> AFTERNOON
            in 18..20 -> EVENING
            else -> NIGHT
        }

        fun at(epochMillis: Long, zone: TimeZone): Greeting {
            val calendar = Calendar.getInstance(zone).apply { timeInMillis = epochMillis }
            return forHour(calendar.get(Calendar.HOUR_OF_DAY))
        }
    }
}
