package com.aipath.app.feature.path

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.data.content.LessonResult
import com.aipath.app.data.prefs.UserPrefsRepository
import com.aipath.app.data.progress.LessonStatus
import com.aipath.app.data.progress.ProgressRepository
import com.aipath.app.domain.LessonState
import com.aipath.app.domain.Recommender
import com.aipath.app.domain.UnlockRules
import com.aipath.app.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PathLessonUi(
    val id: String,
    /** 1-based position in the track. */
    val number: Int,
    /** Null when the lesson file cannot be read; the screen shows "লেসন {n}". */
    val title: String?,
    val summary: String,
    val minutes: Int,
    val state: LessonState,
    val started: Boolean,
)

data class PathUiState(
    val loading: Boolean = true,
    val missing: Boolean = false,
    val trackId: String = "",
    val pillarId: String = "",
    val pillarName: String = "",
    val trackOrder: Int = 1,
    val trackTitle: String = "",
    val outcome: String = "",
    val lessons: List<PathLessonUi> = emptyList(),
) {
    val doneCount: Int get() = lessons.count { it.state == LessonState.DONE }
}

@HiltViewModel
class PathViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val content: ContentRepository,
    private val progress: ProgressRepository,
    private val prefs: UserPrefsRepository,
) : ViewModel() {

    private val requestedTrack: String? = savedStateHandle.toRoute<Route.Path>().trackId
    private val locale = MutableStateFlow<AppLocale?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<PathUiState> = locale.filterNotNull().flatMapLatest { loc ->
        flow {
            val catalog = content.catalog().first()
            val saved = prefs.prefs.first()
            val trackId = requestedTrack
                ?: Recommender.learnTrack(catalog, saved.lastTrackId, saved.goal, saved.interests)
            val track = trackId?.let { catalog.track(it) }
            if (track == null) {
                emit(PathUiState(loading = false, missing = true))
                return@flow
            }
            if (saved.lastTrackId != track.id) prefs.update { it.copy(lastTrackId = track.id) }

            val pillarName = content.pillars(loc).first().firstOrNull { it.id == track.pillar }?.name.orEmpty()
            val trackText = content.tracks(loc).first().firstOrNull { it.id == track.id }
            val texts = track.lessons.associate { lesson ->
                lesson.id to (content.lesson(lesson.id, loc) as? LessonResult.Ok)?.lesson
            }
            val ids = track.lessons.map { it.id }

            emitAll(
                progress.progress().map { snapshot ->
                    val states = UnlockRules.states(ids, snapshot.completed)
                    PathUiState(
                        loading = false,
                        trackId = track.id,
                        pillarId = track.pillar,
                        pillarName = pillarName,
                        trackOrder = track.order,
                        trackTitle = trackText?.title.orEmpty(),
                        outcome = trackText?.outcome.orEmpty(),
                        lessons = track.lessons.mapIndexed { index, lesson ->
                            val text = texts[lesson.id]
                            PathLessonUi(
                                id = lesson.id,
                                number = index + 1,
                                title = text?.title,
                                summary = text?.summary.orEmpty(),
                                minutes = lesson.minutes,
                                state = states[index],
                                started = snapshot.lesson(lesson.id)?.let {
                                    it.status == LessonStatus.STARTED && it.lastPart > 0
                                } ?: false,
                            )
                        },
                    )
                },
            )
        }
    }
        .catch { emit(PathUiState(loading = false, missing = true)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PathUiState())

    fun setLocale(value: AppLocale) {
        locale.value = value
    }

    fun resetTrack() {
        val ids = uiState.value.lessons.map { it.id }
        if (ids.isEmpty()) return
        viewModelScope.launch { progress.resetLessons(ids) }
    }
}
