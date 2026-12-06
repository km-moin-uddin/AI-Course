package com.aipath.app.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipath.app.data.prefs.UserPrefs
import com.aipath.app.data.prefs.UserPrefsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InterestsUiState(
    val selected: Set<String> = emptySet(),
    val dailyMinutes: Int = UserPrefs.DEFAULT_DAILY_MINUTES,
)

@HiltViewModel
class InterestsViewModel @Inject constructor(
    private val prefs: UserPrefsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InterestsUiState())
    val uiState: StateFlow<InterestsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = prefs.prefs.first()
            _uiState.value = InterestsUiState(saved.interests, saved.dailyMinutes)
        }
    }

    fun toggle(interestId: String, on: Boolean) {
        _uiState.update { state ->
            state.copy(selected = if (on) state.selected + interestId else state.selected - interestId)
        }
    }

    fun setDailyMinutes(minutes: Int) {
        if (minutes in UserPrefs.DAILY_MINUTE_OPTIONS) _uiState.update { it.copy(dailyMinutes = minutes) }
    }

    /** Saves the choices, marks onboarding done, then calls [onSaved]. */
    fun finish(reminderEnabled: Boolean, onSaved: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            prefs.update {
                it.copy(
                    interests = state.selected,
                    dailyMinutes = state.dailyMinutes,
                    reminderEnabled = reminderEnabled,
                    onboardingDone = true,
                )
            }
            onSaved()
        }
    }
}
