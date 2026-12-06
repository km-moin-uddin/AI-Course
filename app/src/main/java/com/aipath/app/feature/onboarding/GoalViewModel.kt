package com.aipath.app.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.data.prefs.UserPrefs
import com.aipath.app.data.prefs.UserPrefsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GoalOption(val pillarId: String, val title: String, val subtitle: String)

data class GoalUiState(
    val options: List<GoalOption> = emptyList(),
    val selected: String = UserPrefs.DEFAULT_GOAL,
)

@HiltViewModel
class GoalViewModel @Inject constructor(
    private val prefs: UserPrefsRepository,
    private val content: ContentRepository,
) : ViewModel() {

    private val locale = MutableStateFlow<AppLocale?>(null)
    private val selected = MutableStateFlow(UserPrefs.DEFAULT_GOAL)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val options = locale.filterNotNull().flatMapLatest { loc ->
        combine(content.catalog(), content.pillars(loc)) { catalog, texts ->
            catalog.pillars.sortedBy { it.order }.mapNotNull { pillar ->
                texts.firstOrNull { it.id == pillar.id }?.let {
                    GoalOption(pillar.id, it.goalTitle, it.goalSubtitle)
                }
            }
        }.catch { emit(emptyList()) }
    }

    val uiState: StateFlow<GoalUiState> = combine(options, selected) { opts, sel ->
        GoalUiState(options = opts, selected = sel)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalUiState())

    init {
        // Start from the saved goal (default earn) so going back keeps the choice.
        viewModelScope.launch { selected.value = prefs.prefs.first().goal }
    }

    fun setLocale(value: AppLocale) {
        locale.value = value
    }

    fun select(pillarId: String) {
        selected.value = pillarId
    }

    fun confirm(onSaved: () -> Unit) {
        viewModelScope.launch {
            val goal = selected.value
            prefs.update { it.copy(goal = goal) }
            onSaved()
        }
    }
}
