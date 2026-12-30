package com.aipath.app.data.reminders

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.aipath.app.data.prefs.UserPrefsRepository
import com.aipath.app.domain.ReminderRules
import com.aipath.app.util.TimeProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps one daily WorkManager job in step with the reminder settings: scheduled near the
 * chosen time when reminders are on, cancelled when off (BUILD_SPEC.md 8.6).
 */
@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefs: UserPrefsRepository,
    private val time: TimeProvider,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Call once from Application.onCreate. */
    fun start() {
        ReminderWorker.ensureChannel(context)
        scope.launch {
            prefs.prefs
                .map { Triple(it.onboardingDone, it.reminderEnabled, it.reminderTimeMinutes) }
                .distinctUntilChanged()
                .collect { (onboarded, enabled, minutes) ->
                    if (onboarded && enabled) schedule(minutes) else cancel()
                }
        }
    }

    private fun schedule(minutesOfDay: Int) {
        val delay = ReminderRules.delayUntilNext(time.nowMillis(), time.timeZone(), minutesOfDay)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        // Re-enqueue so the first run lands at the (possibly new) chosen time.
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, request)
    }

    private fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private companion object {
        const val WORK_NAME = "daily_reminder"
    }
}
