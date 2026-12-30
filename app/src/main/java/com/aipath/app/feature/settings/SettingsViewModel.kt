package com.aipath.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.data.prefs.UserPrefs
import com.aipath.app.data.prefs.UserPrefsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val loaded: Boolean = false,
    val prefs: UserPrefs = UserPrefs(),
    /** Google Form link from config.json; blank or a placeholder means "not added yet". */
    val feedbackUrl: String = "",
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: UserPrefsRepository,
    content: ContentRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        prefs.prefs,
        content.config().map { it.feedbackFormUrl }.catch { emit("") },
    ) { user, feedback ->
        SettingsUiState(loaded = true, prefs = user, feedbackUrl = feedback)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setName(value: String) = save { it.copy(name = value.take(MAX_NAME)) }

    fun setDailyMinutes(value: Int) {
        if (value in UserPrefs.DAILY_MINUTE_OPTIONS) save { it.copy(dailyMinutes = value) }
    }

    fun setReminderEnabled(value: Boolean) = save { it.copy(reminderEnabled = value) }

    fun setReminderTime(minutesOfDay: Int) =
        save { it.copy(reminderTimeMinutes = minutesOfDay.coerceIn(0, 24 * 60 - 1)) }

    private fun save(transform: (UserPrefs) -> UserPrefs) {
        viewModelScope.launch { prefs.update(transform) }
    }

    companion object {
        const val MAX_NAME = 30
    }
}
