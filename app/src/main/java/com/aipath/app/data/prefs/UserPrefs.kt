package com.aipath.app.data.prefs

import kotlinx.coroutines.flow.Flow

/**
 * Settings kept on the phone (BUILD_SPEC.md 7.4). The app language is not stored here:
 * Android keeps it as the per-app locale (see util/AppLanguage).
 */
data class UserPrefs(
    val onboardingDone: Boolean = false,
    /** Pillar id picked on the Goal screen. */
    val goal: String = DEFAULT_GOAL,
    /** Interest ids from the Interests screen (see data/content InterestIds). */
    val interests: Set<String> = emptySet(),
    /** 5, 10 or 15. */
    val dailyMinutes: Int = DEFAULT_DAILY_MINUTES,
    val reminderEnabled: Boolean = true,
    /** Minutes after midnight, local time. Default 20:00. */
    val reminderTimeMinutes: Int = DEFAULT_REMINDER_TIME,
    /** Optional display name, local only. */
    val name: String = "",
    /** Track last opened on the Path screen; the Learn tab reopens it (BUILD_SPEC.md 8.5). */
    val lastTrackId: String? = null,
    /** Free text from the "অন্যান্য" chip on Interests (profession or interest), local only. */
    val customInterest: String = "",
    /** "আমাকে জানাবেন" on the coming-soon sheets (measures interest, local only). */
    val mentorInterested: Boolean = false,
    val premiumInterested: Boolean = false,
) {
    companion object {
        const val DEFAULT_GOAL = "earn"
        const val DEFAULT_DAILY_MINUTES = 10
        const val DEFAULT_REMINDER_TIME = 20 * 60
        val DAILY_MINUTE_OPTIONS = listOf(5, 10, 15)
    }
}

interface UserPrefsRepository {
    val prefs: Flow<UserPrefs>
    suspend fun update(transform: (UserPrefs) -> UserPrefs)
}
