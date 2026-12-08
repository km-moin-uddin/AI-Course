package com.aipath.app.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.data.progress.ProgressRepository
import com.aipath.app.domain.BadgeRules
import com.aipath.app.domain.ChartBar
import com.aipath.app.domain.ProgressStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class Period { WEEK, MONTH }

data class PillarProgressUi(val id: String, val name: String, val done: Int, val total: Int)

data class ProgressUiState(
    val loading: Boolean = true,
    val period: Period = Period.WEEK,
    val totalXp: Int = 0,
    /** Minutes this week or this month, following [period]. */
    val minutes: Int = 0,
    val lessonsDone: Int = 0,
    val bars: List<ChartBar> = emptyList(),
    val pillars: List<PillarProgressUi> = emptyList(),
    /** Earned badge ids in display order. */
    val badges: List<String> = emptyList(),
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val content: ContentRepository,
    private val progress: ProgressRepository,
) : ViewModel() {

    private val locale = MutableStateFlow<AppLocale?>(null)
    private val period = MutableStateFlow(Period.WEEK)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ProgressUiState> = locale.filterNotNull().flatMapLatest { loc ->
        combine(
            content.catalog(),
            content.pillars(loc),
            progress.progress(),
            period,
        ) { catalog, pillarTexts, snapshot, selected ->
            val today = snapshot.today
            val minutesByDay = snapshot.days.associate { it.day to it.minutes }
            val completed = snapshot.completed
            val touched = snapshot.lessons.keys

            val pillars = catalog.pillars.sortedBy { it.order }.mapNotNull { pillar ->
                val ids = catalog.tracks.filter { it.pillar == pillar.id }.flatMap { t -> t.lessons.map { it.id } }
                if (ids.none { it in touched }) return@mapNotNull null
                PillarProgressUi(
                    id = pillar.id,
                    name = pillarTexts.firstOrNull { it.id == pillar.id }?.name.orEmpty(),
                    done = ids.count { it in completed },
                    total = ids.size,
                )
            }

            ProgressUiState(
                loading = false,
                period = selected,
                totalXp = snapshot.totalXp,
                minutes = when (selected) {
                    Period.WEEK -> ProgressStats.minutesThisWeek(minutesByDay, today)
                    Period.MONTH -> ProgressStats.minutesThisMonth(minutesByDay, today)
                },
                lessonsDone = snapshot.lessons.values.count { it.everCompleted },
                bars = when (selected) {
                    Period.WEEK -> ProgressStats.weekBars(minutesByDay, today)
                    Period.MONTH -> ProgressStats.monthBars(minutesByDay, today)
                },
                pillars = pillars,
                badges = BadgeRules.all.filter { it in snapshot.badges },
            )
        }
    }
        .catch { emit(ProgressUiState(loading = false)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState())

    fun setLocale(value: AppLocale) {
        locale.value = value
    }

    fun setPeriod(value: Period) {
        period.value = value
    }
}
