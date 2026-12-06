package com.aipath.app.feature.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.data.content.LessonResult
import com.aipath.app.data.content.QuizQuestion
import com.aipath.app.data.progress.CompletionResult
import com.aipath.app.data.progress.ProgressRepository
import com.aipath.app.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizUiState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val locale: AppLocale = AppLocale.BN,
    val questions: List<QuizQuestion> = emptyList(),
    val index: Int = 0,
    /** Option the user tapped for the current question; null = not answered yet. */
    val selected: Int? = null,
    val correctCount: Int = 0,
    /** XP is shown on correct answers only when this is the lesson's first completion. */
    val earnsXp: Boolean = true,
    val finishing: Boolean = false,
) {
    val question: QuizQuestion? get() = questions.getOrNull(index)
    val isLast: Boolean get() = index >= questions.lastIndex
    val answeredCorrectly: Boolean get() = question?.let { selected == it.answer } ?: false
}

@HiltViewModel
class QuizViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val content: ContentRepository,
    private val progress: ProgressRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.Quiz>()
    val lessonId: String = route.lessonId

    private val _uiState = MutableStateFlow(QuizUiState(locale = AppLocale.fromCode(route.locale)))
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val result = content.lesson(lessonId, AppLocale.fromCode(route.locale))
            val everCompleted = progress.progress().first().lesson(lessonId)?.everCompleted ?: false
            _uiState.update {
                if (result is LessonResult.Ok) {
                    it.copy(loading = false, questions = result.lesson.quiz, earnsXp = !everCompleted)
                } else {
                    it.copy(loading = false, error = true)
                }
            }
        }
    }

    /** One tap = answer; later taps on the same question are ignored. */
    fun answer(option: Int) {
        _uiState.update { state ->
            val question = state.question ?: return@update state
            if (state.selected != null || option !in question.options.indices) return@update state
            state.copy(
                selected = option,
                correctCount = state.correctCount + if (option == question.answer) 1 else 0,
            )
        }
    }

    /** Next question, or saves the result and calls [onFinished] after the last one. */
    fun next(onFinished: (CompletionResult) -> Unit) {
        val state = _uiState.value
        if (state.finishing) return
        if (state.questions.isNotEmpty() && state.selected == null) return
        if (!state.isLast && state.questions.isNotEmpty()) {
            _uiState.update { it.copy(index = it.index + 1, selected = null) }
            return
        }
        _uiState.update { it.copy(finishing = true) }
        viewModelScope.launch {
            val result = progress.completeLesson(lessonId, state.correctCount, state.questions.size)
            onFinished(result)
        }
    }

    fun addActiveTime(millis: Long) {
        viewModelScope.launch { progress.addActiveTime(lessonId, millis) }
    }
}
