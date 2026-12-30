package com.aipath.app.data.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.aipath.app.MainActivity
import com.aipath.app.R
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.data.content.LessonResult
import com.aipath.app.data.prefs.UserPrefsRepository
import com.aipath.app.data.progress.ProgressRepository
import com.aipath.app.domain.DailyGoal
import com.aipath.app.domain.Recommender
import com.aipath.app.domain.ReminderRules
import com.aipath.app.util.BanglaNumbers
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first

/** Repositories for the worker (plain Worker + entry point, no extra Hilt-Work library). */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReminderEntryPoint {
    fun prefs(): UserPrefsRepository
    fun progress(): ProgressRepository
    fun content(): ContentRepository
}

/**
 * Daily reminder (BUILD_SPEC.md 8.6): skipped when today's goal is met, when reminders are
 * off or when notifications are not allowed. Tapping it opens the app on Home.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val deps = EntryPointAccessors.fromApplication(applicationContext, ReminderEntryPoint::class.java)
        val prefs = deps.prefs().prefs.first()
        val snapshot = deps.progress().progress().first()
        val goal = DailyGoal.lessonsFor(prefs.dailyMinutes)
        if (!ReminderRules.shouldNotify(prefs.reminderEnabled, prefs.onboardingDone, snapshot.lessonsDoneToday(), goal)) {
            return Result.success()
        }
        if (!canNotify(applicationContext)) return Result.success()

        val locale = appLocale()
        val nextTitle = runCatching {
            val catalog = deps.content().catalog().first()
            Recommender.continueLesson(catalog, prefs.lastTrackId, prefs.goal, prefs.interests, snapshot.completed)
                ?.let { id -> (deps.content().lesson(id, locale) as? LessonResult.Ok)?.lesson?.title }
        }.getOrNull()
        val minutesToday = snapshot.days.firstOrNull { it.day == snapshot.today }?.minutes ?: 0
        val isBangla = locale == AppLocale.BN
        val text = when (ReminderRules.message(snapshot.today, nextTitle != null, minutesToday)) {
            ReminderRules.Message.NEXT_LESSON -> applicationContext.getString(R.string.reminder_next_lesson, nextTitle)
            ReminderRules.Message.START_TODAY -> applicationContext.getString(R.string.reminder_start_today)
            ReminderRules.Message.MINUTES_LEFT -> applicationContext.getString(
                R.string.reminder_minutes_left,
                BanglaNumbers.formatFor(ReminderRules.minutesLeft(prefs.dailyMinutes, minutesToday), isBangla),
            )
        }
        show(applicationContext, text)
        return Result.success()
    }

    private fun appLocale(): AppLocale =
        AppLocale.fromCode(AppCompatDelegate.getApplicationLocales()[0]?.language)

    companion object {
        const val CHANNEL_ID = "daily_reminder"
        private const val NOTIFICATION_ID = 1001

        fun canNotify(context: Context): Boolean {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                return false
            }
            return NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = context.getString(R.string.reminder_channel_description) }
            context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }

        private fun show(context: Context, text: String) {
            ensureChannel(context)
            val open = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(context.getString(R.string.app_name))
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            try {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            } catch (e: SecurityException) {
                // Permission was revoked between the check and now; nothing to do.
            }
        }
    }
}
