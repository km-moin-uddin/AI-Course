package com.aipath.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.data.content.LessonResult
import com.aipath.app.data.prefs.UserPrefsRepository
import com.aipath.app.data.progress.LessonStatus
import com.aipath.app.data.progress.ProgressRepository
import com.aipath.app.domain.DailyGoal
import com.aipath.app.domain.Greeting
import com.aipath.app.domain.LocalDay
import com.aipath.app.domain.Recommender
import com.aipath.app.util.TimeProvider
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
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class DayMark { DONE, TODAY, TODAY_DONE, MISSED, FUTURE }

data class WeekDayUi(val day: LocalDay, val mark: DayMark)

data class ContinueUi(
    val lessonId: String,
    val trackId: String,
    val pillarName: String,
    /** Null when the lesson file cannot be read; the screen shows "লেসন {n}". */
    val title: String?,
    /** 1-based position of the lesson in its track. */
    val position: Int,
    val trackSize: Int,
    val doneInTrack: Int,
    val started: Boolean,
)

data class PillarCardUi(
    val id: String,
    val name: String,
    val trackCount: Int,
    /** Track opened when the card is tapped (interest-matching first). */
    val firstTrackId: String?,
)

data class HomeUiState(
    val loading: Boolean = true,
    val name: String = "",
    val greeting: Greeting = Greeting.MORNING,
    val streak: Int = 0,
    val doneToday: Int = 0,
    val goalToday: Int = 2,
    val week: List<WeekDayUi> = emptyList(),
    /** Null when every lesson of the goal pillar and last track is done. */
    val continueLesson: ContinueUi? = null,
    val pillars: List<PillarCardUi> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val content: ContentRepository,
    private val progress: ProgressRepository,
    private val prefs: UserPrefsRepository,
    private val time: TimeProvider,
) : ViewModel() {

    private val locale = MutableStateFlow<AppLocale?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = locale.filterNotNull().flatMapLatest { loc ->
        combine(content.catalog(), prefs.prefs, progress.progress()) { catalog, user, snapshot ->
            Triple(catalog, user, snapshot)
        }.mapLatest { (catalog, user, snapshot) ->
            val pillarTexts = content.pillars(loc).first()
            val today = snapshot.today
            val learnedDays = snapshot.days.filter { it.lessonsDone > 0 }.map { it.day }.toSet()
            val weekStart = today.weekStartSaturday()
            val week = (0 until 7).map { offset ->
                val day = weekStart + offset
                val learned = day in learnedDays
                val mark = when {
                    day == today -> if (learned) DayMark.TODAY_DONE else DayMark.TODAY
                    day > today -> DayMark.FUTURE
                    learned -> DayMark.DONE
                    else -> DayMark.MISSED
                }
                WeekDayUi(day, mark)
            }

            val continueId = Recommender.continueLesson(
                catalog, user.lastTrackId, user.goal, user.interests, snapshot.completed,
            )
            val continueUi = continueId?.let { id ->
                val track = catalog.trackOfLesson(id) ?: return@let null
                val lesson = (content.lesson(id, loc) as? LessonResult.Ok)?.lesson
                val row = snapshot.lesson(id)
                ContinueUi(
                    lessonId = id,
                    trackId = track.id,
                    pillarName = pillarTexts.firstOrNull { it.id == track.pillar }?.name.orEmpty(),
                    title = lesson?.title,
                    position = track.lessons.indexOfFirst { it.id == id } + 1,
                    trackSize = track.lessons.size,
                    doneInTrack = track.lessons.count { it.id in snapshot.completed },
                    started = row != null && row.status == LessonStatus.STARTED && row.lastPart > 0,
                )
            }

            HomeUiState(
                loading = false,
                name = user.name.trim(),
                greeting = Greeting.at(time.nowMillis(), time.timeZone()),
                streak = snapshot.streak.current,
                doneToday = snapshot.lessonsDoneToday(),
                goalToday = DailyGoal.lessonsFor(user.dailyMinutes),
                week = week,
                continueLesson = continueUi,
                pillars = catalog.pillars.sortedBy { it.order }.map { pillar ->
                    PillarCardUi(
                        id = pillar.id,
                        name = pillarTexts.firstOrNull { it.id == pillar.id }?.name.orEmpty(),
                        trackCount = catalog.tracks.count { it.pillar == pillar.id },
                        firstTrackId = Recommender.orderedTracks(catalog, pillar.id, user.interests).firstOrNull()?.id,
                    )
                },
            )
        }
    }
        .catch { emit(HomeUiState(loading = false)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun setLocale(value: AppLocale) {
        locale.value = value
    }
}
