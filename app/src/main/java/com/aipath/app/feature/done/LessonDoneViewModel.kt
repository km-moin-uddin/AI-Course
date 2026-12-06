package com.aipath.app.feature.done

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.data.content.LessonResult
import com.aipath.app.data.progress.ProgressRepository
import com.aipath.app.domain.Recommender
import com.aipath.app.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LessonDoneUiState(
    val loading: Boolean = true,
    val locale: AppLocale = AppLocale.BN,
    val title: String = "",
    val doneMessage: String = "",
    val outcomes: List<String> = emptyList(),
    val xp: Int = 0,
    val correct: Int = 0,
    val total: Int = 0,
    val streak: Int = 0,
    val nextLessonId: String? = null,
    val nextTitle: String? = null,
)

private data class DoneContent(
    val title: String,
    val doneMessage: String,
    val outcomes: List<String>,
    val nextLessonId: String?,
    val nextTitle: String?,
)

@HiltViewModel
class LessonDoneViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val content: ContentRepository,
    progress: ProgressRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.LessonDone>()
    private val locale = AppLocale.fromCode(route.locale)
    private val doneContent = MutableStateFlow<DoneContent?>(null)

    val uiState: StateFlow<LessonDoneUiState> = combine(
        doneContent,
        progress.progress().map { it.streak.current },
    ) { data, streak ->
        LessonDoneUiState(
            loading = data == null,
            locale = locale,
            title = data?.title.orEmpty(),
            doneMessage = data?.doneMessage.orEmpty(),
            outcomes = data?.outcomes.orEmpty(),
            xp = route.xp,
            correct = route.correct,
            total = route.total,
            streak = streak,
            nextLessonId = data?.nextLessonId,
            nextTitle = data?.nextTitle,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LessonDoneUiState(locale = locale))

    init {
        viewModelScope.launch { doneContent.value = load() }
    }

    private suspend fun load(): DoneContent {
        val lesson = (content.lesson(route.lessonId, locale) as? LessonResult.Ok)?.lesson
        val catalog = runCatching { content.catalog().first() }.getOrNull()
        // Only follow nextLessonId when it exists in the catalog; else the next one in the track.
        val nextId = lesson?.nextLessonId?.takeIf { id -> catalog?.lessonIds()?.contains(id) == true }
            ?: catalog?.let { Recommender.nextInTrack(it, route.lessonId) }
        val nextTitle = nextId?.let { (content.lesson(it, locale) as? LessonResult.Ok)?.lesson?.title }
        return DoneContent(
            title = lesson?.title.orEmpty(),
            doneMessage = lesson?.doneMessage.orEmpty(),
            outcomes = lesson?.outcomes.orEmpty(),
            nextLessonId = nextId,
            nextTitle = nextTitle,
        )
    }
}
