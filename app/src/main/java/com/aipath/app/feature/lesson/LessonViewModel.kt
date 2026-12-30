package com.aipath.app.feature.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.data.content.Lesson
import com.aipath.app.data.content.LessonResult
import com.aipath.app.data.progress.ProgressRepository
import com.aipath.app.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The five lesson parts (BUILD_SPEC.md 4.6). Parts with no content are skipped. */
enum class LessonPart { GOAL, STEPS, PATHS, TIPS, PRACTICE }

enum class PathMode { FREE, PAID }

sealed interface LessonUiState {
    data object Loading : LessonUiState
    data object Error : LessonUiState

    data class Ready(
        val lesson: Lesson,
        /** Content language shown now; may differ from the app language. */
        val locale: AppLocale,
        /** The requested language was missing and English was loaded. */
        val isFallback: Boolean,
        val number: Int,
        val minutes: Int,
        val level: String,
        val parts: List<LessonPart>,
        val currentPart: Int,
        val mode: PathMode,
        val practiceMask: Int,
        val chatGptUrl: String,
    ) : LessonUiState {
        val isLastPart: Boolean get() = currentPart >= parts.lastIndex
        fun isPracticeDone(index: Int): Boolean = (practiceMask and (1 shl index)) != 0
    }
}

private data class Loaded(
    val locale: AppLocale,
    val result: LessonResult,
    val number: Int,
    val minutes: Int,
    val level: String,
    val chatGptUrl: String,
)

@HiltViewModel
class LessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val content: ContentRepository,
    private val progress: ProgressRepository,
) : ViewModel() {

    val lessonId: String = savedStateHandle.toRoute<Route.Lesson>().lessonId

    private val appLocale = MutableStateFlow<AppLocale?>(null)

    /** Per-lesson language override from the EN/বাংলা chip. */
    private val override = MutableStateFlow<AppLocale?>(null)
    private val part = MutableStateFlow<Int?>(null)
    private val mode = MutableStateFlow(PathMode.FREE)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val loaded = combine(appLocale.filterNotNull(), override) { app, chosen -> chosen ?: app }
        .distinctUntilChanged()
        .mapLatest { locale -> load(locale) }

    val uiState: StateFlow<LessonUiState> = combine(
        loaded,
        progress.progress(),
        part.filterNotNull(),
        mode,
    ) { data, snapshot, partIndex, pathMode ->
        val ok = data.result as? LessonResult.Ok
        val state: LessonUiState = if (ok == null) {
            LessonUiState.Error
        } else {
            readyState(data, ok, snapshot.lesson(lessonId)?.practiceMask ?: 0, partIndex, pathMode)
        }
        state
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LessonUiState.Loading)

    private fun readyState(
        data: Loaded,
        ok: LessonResult.Ok,
        practiceMask: Int,
        partIndex: Int,
        pathMode: PathMode,
    ): LessonUiState.Ready {
        val parts = partsOf(ok.lesson)
        return LessonUiState.Ready(
            lesson = ok.lesson,
            locale = data.locale,
            isFallback = ok.isFallback,
            number = data.number,
            minutes = data.minutes,
            level = data.level,
            parts = parts,
            currentPart = partIndex.coerceIn(0, parts.lastIndex),
            mode = pathMode,
            practiceMask = practiceMask,
            chatGptUrl = data.chatGptUrl,
        )
    }

    init {
        viewModelScope.launch {
            // Resume where the user left off (lastPart is reset to 0 when a lesson is completed).
            part.value = progress.progress().first().lesson(lessonId)?.lastPart ?: 0
            progress.startLesson(lessonId)
        }
    }

    fun setAppLocale(value: AppLocale) {
        appLocale.value = value
    }

    /** Switches only this lesson between Bangla and English. */
    fun toggleLanguage() {
        val current = (uiState.value as? LessonUiState.Ready)?.locale ?: return
        override.value = if (current == AppLocale.BN) AppLocale.EN else AppLocale.BN
    }

    fun goTo(index: Int) {
        val ready = uiState.value as? LessonUiState.Ready ?: return
        val target = index.coerceIn(0, ready.parts.lastIndex)
        if (target == part.value) return
        part.value = target
        viewModelScope.launch { progress.savePart(lessonId, target) }
    }

    /** Next part, or [onStartQuiz] with the content language when on the last part. */
    fun next(onStartQuiz: (locale: String) -> Unit) {
        val ready = uiState.value as? LessonUiState.Ready ?: return
        if (ready.isLastPart) onStartQuiz(ready.locale.code) else goTo(ready.currentPart + 1)
    }

    fun previous() {
        val ready = uiState.value as? LessonUiState.Ready ?: return
        goTo(ready.currentPart - 1)
    }

    fun setMode(value: PathMode) {
        mode.value = value
    }

    fun setPractice(index: Int, done: Boolean) {
        val ready = uiState.value as? LessonUiState.Ready ?: return
        viewModelScope.launch {
            progress.setPractice(lessonId, index, done, ready.lesson.practice.size)
        }
    }

    /** Prompt copied or opened in an AI app (first-prompt badge). */
    fun onPromptUsed() {
        viewModelScope.launch { progress.recordPromptUse() }
    }

    fun addActiveTime(millis: Long) {
        viewModelScope.launch { progress.addActiveTime(lessonId, millis) }
    }

    private suspend fun load(locale: AppLocale): Loaded {
        val catalog = runCatching { content.catalog().first() }.getOrNull()
        val track = catalog?.trackOfLesson(lessonId)
        val index = track?.lessons?.indexOfFirst { it.id == lessonId } ?: -1
        val entry = track?.lessons?.getOrNull(index)
        val url = runCatching { content.config().first().aiApps.chatgpt }.getOrNull() ?: DEFAULT_CHATGPT_URL
        return Loaded(
            locale = locale,
            result = content.lesson(lessonId, locale),
            number = index + 1,
            minutes = entry?.minutes ?: 0,
            level = entry?.level.orEmpty(),
            chatGptUrl = url,
        )
    }

    companion object {
        private const val DEFAULT_CHATGPT_URL = "https://chatgpt.com/"

        fun partsOf(lesson: Lesson): List<LessonPart> = buildList {
            add(LessonPart.GOAL)
            if (lesson.steps.isNotEmpty() || lesson.prompt != null) add(LessonPart.STEPS)
            if (lesson.freePath != null || lesson.paidPath != null) add(LessonPart.PATHS)
            if (lesson.proTips.isNotEmpty() || lesson.example != null) add(LessonPart.TIPS)
            if (lesson.practice.isNotEmpty() || lesson.honesty.isNotEmpty() || lesson.earningLink.isNotBlank()) {
                add(LessonPart.PRACTICE)
            }
        }
    }
}
