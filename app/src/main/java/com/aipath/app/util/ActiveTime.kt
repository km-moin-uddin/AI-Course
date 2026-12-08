package com.aipath.app.util

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect

/**
 * Reports how long the screen was in the foreground each time it pauses or leaves
 * (lesson minutes, BUILD_SPEC.md 8.3).
 */
@Composable
fun TrackActiveTime(onElapsed: (millis: Long) -> Unit) {
    val report by rememberUpdatedState(onElapsed)
    LifecycleResumeEffect(Unit) {
        val start = SystemClock.elapsedRealtime()
        onPauseOrDispose { report(SystemClock.elapsedRealtime() - start) }
    }
}
