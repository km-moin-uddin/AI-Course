package com.aipath.app.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreUserPrefsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : UserPrefsRepository {

    override val prefs: Flow<UserPrefs> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it.toUserPrefs() }
        .distinctUntilChanged()

    override suspend fun update(transform: (UserPrefs) -> UserPrefs) {
        dataStore.edit { stored ->
            val updated = transform(stored.toUserPrefs())
            stored[Keys.ONBOARDING_DONE] = updated.onboardingDone
            stored[Keys.GOAL] = updated.goal
            stored[Keys.INTERESTS] = updated.interests
            stored[Keys.DAILY_MINUTES] = updated.dailyMinutes
            stored[Keys.REMINDER_ENABLED] = updated.reminderEnabled
            stored[Keys.REMINDER_TIME] = updated.reminderTimeMinutes
            stored[Keys.NAME] = updated.name
            stored[Keys.CUSTOM_INTEREST] = updated.customInterest
            stored[Keys.MENTOR_INTERESTED] = updated.mentorInterested
            stored[Keys.PREMIUM_INTERESTED] = updated.premiumInterested
            val lastTrack = updated.lastTrackId
            if (lastTrack == null) {
                stored.remove(Keys.LAST_TRACK)
            } else {
                stored[Keys.LAST_TRACK] = lastTrack
            }
        }
    }

    private fun Preferences.toUserPrefs(): UserPrefs {
        val defaults = UserPrefs()
        return UserPrefs(
            onboardingDone = this[Keys.ONBOARDING_DONE] ?: defaults.onboardingDone,
            goal = this[Keys.GOAL] ?: defaults.goal,
            interests = this[Keys.INTERESTS] ?: defaults.interests,
            dailyMinutes = this[Keys.DAILY_MINUTES]
                ?.takeIf { it in UserPrefs.DAILY_MINUTE_OPTIONS } ?: defaults.dailyMinutes,
            reminderEnabled = this[Keys.REMINDER_ENABLED] ?: defaults.reminderEnabled,
            reminderTimeMinutes = this[Keys.REMINDER_TIME]
                ?.takeIf { it in 0 until 24 * 60 } ?: defaults.reminderTimeMinutes,
            name = this[Keys.NAME] ?: defaults.name,
            lastTrackId = this[Keys.LAST_TRACK],
            customInterest = this[Keys.CUSTOM_INTEREST] ?: defaults.customInterest,
            mentorInterested = this[Keys.MENTOR_INTERESTED] ?: defaults.mentorInterested,
            premiumInterested = this[Keys.PREMIUM_INTERESTED] ?: defaults.premiumInterested,
        )
    }

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val GOAL = stringPreferencesKey("goal")
        val INTERESTS = stringSetPreferencesKey("interests")
        val DAILY_MINUTES = intPreferencesKey("daily_minutes")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_TIME = intPreferencesKey("reminder_time_minutes")
        val NAME = stringPreferencesKey("name")
        val LAST_TRACK = stringPreferencesKey("last_track_id")
        val CUSTOM_INTEREST = stringPreferencesKey("custom_interest")
        val MENTOR_INTERESTED = booleanPreferencesKey("mentor_interested")
        val PREMIUM_INTERESTED = booleanPreferencesKey("premium_interested")
    }
}
