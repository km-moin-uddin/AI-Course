package com.aipath.app.util

import com.aipath.app.domain.LocalDay
import java.util.TimeZone
import javax.inject.Inject

/** Clock + time zone, injected so day/streak logic can be unit-tested (BUILD_SPEC.md 8.2). */
interface TimeProvider {
    fun nowMillis(): Long
    fun timeZone(): TimeZone
}

/** Today's local calendar day on the device. */
fun TimeProvider.today(): LocalDay = LocalDay.of(nowMillis(), timeZone())

class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun nowMillis(): Long = System.currentTimeMillis()
    override fun timeZone(): TimeZone = TimeZone.getDefault()
}
