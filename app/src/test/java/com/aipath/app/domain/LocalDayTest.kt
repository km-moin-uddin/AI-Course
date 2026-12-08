package com.aipath.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.TimeZone

class LocalDayTest {

    @Test
    fun isoStringMatchesJavaTimeAcrossManyYears() {
        var date = LocalDate.of(1999, 12, 25)
        repeat(12_000) {
            val day = LocalDay(date.toEpochDay())
            assertEquals(date.toString(), day.toIsoString())
            assertEquals(day, LocalDay.parse(date.toString()))
            assertEquals(day, LocalDay.of(date.year, date.monthValue, date.dayOfMonth))
            date = date.plusDays(1)
        }
    }

    @Test
    fun localDayFollowsTheTimeZone() {
        // 2026-12-06 20:30 UTC is already 2026-12-07 in Dhaka (UTC+6).
        val instant = ZonedDateTime.of(2026, 12, 6, 20, 30, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli()
        assertEquals("2026-12-06", LocalDay.of(instant, TimeZone.getTimeZone("UTC")).toIsoString())
        assertEquals("2026-12-07", LocalDay.of(instant, TimeZone.getTimeZone("Asia/Dhaka")).toIsoString())
    }

    @Test
    fun weekStartsOnSaturday() {
        val saturday = LocalDay.of(2026, 12, 5)
        assertEquals(0, saturday.dayOfWeekFromSaturday)
        val friday = LocalDay.of(2026, 12, 11)
        assertEquals(6, friday.dayOfWeekFromSaturday)
        assertEquals(saturday, friday.weekStartSaturday())
        assertEquals(saturday, LocalDay.of(2026, 12, 8).weekStartSaturday())
    }

    @Test
    fun parseRejectsBadInput() {
        assertNull(LocalDay.parse("2026-13-01"))
        assertNull(LocalDay.parse("hello"))
        assertNull(LocalDay.parse("2026-12"))
    }
}
