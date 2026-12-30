package com.aipath.app.feature.prompts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.data.content.PromptItem
import com.aipath.app.data.progress.ProgressRepository
import com.aipath.app.domain.PromptSearch
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Search box, category chip and saved-only toggle. */
data class PromptFilter(
    val query: String = "",
    /** Pillar id, or null for "সব". */
    val category: String? = null,
    val savedOnly: Boolean = false,
)

data class AiLinks(val chatgpt: String = DEFAULT_CHATGPT, val gemini: String = DEFAULT_GEMINI) {
    companion object {
        const val DEFAULT_CHATGPT = "https://chatgpt.com/"
        const val DEFAULT_GEMINI = "https://gemini.google.com/app"
    }
}

data class PromptsUiState(
    val loading: Boolean = true,
    val filter: PromptFilter = PromptFilter(),
    /** Prompts after search, category and saved filters. */
    val prompts: List<PromptItem> = emptyList(),
    val saved: Set<String> = emptySet(),
    val links: AiLinks = AiLinks(),
)

@HiltViewModel
class PromptsViewModel @Inject constructor(
    private val content: ContentRepository,
    private val progress: ProgressRepository,
) : ViewModel() {

    private val locale = MutableStateFlow<AppLocale?>(null)
    private val filter = MutableStateFlow(PromptFilter())

    private val links = content.config()
        .map { AiLinks(chatgpt = it.aiApps.chatgpt, gemini = it.aiApps.gemini) }
        .catch { emit(AiLinks()) }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val all = locale.filterNotNull().flatMapLatest { loc ->
        content.prompts(loc).catch { emit(emptyList()) }
    }

    val uiState: StateFlow<PromptsUiState> = combine(
        all,
        filter,
        progress.bookmarks().catch { emit(emptySet()) },
        links,
    ) { prompts, f, saved, aiLinks ->
        PromptsUiState(
            loading = false,
            filter = f,
            prompts = PromptSearch.filter(prompts, f.query, f.category, f.savedOnly, saved),
            saved = saved,
            links = aiLinks,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PromptsUiState())

    fun setLocale(value: AppLocale) {
        locale.value = value
    }

    fun setQuery(value: String) {
        filter.value = filter.value.copy(query = value.take(MAX_QUERY))
    }

    fun setCategory(value: String?) {
        filter.value = filter.value.copy(category = value)
    }

    fun toggleSavedOnly() {
        filter.value = filter.value.copy(savedOnly = !filter.value.savedOnly)
    }

    /** Calls [onDone] with true when the prompt is now saved. */
    fun toggleBookmark(promptId: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch { onDone(progress.toggleBookmark(promptId)) }
    }

    fun onPromptUsed() {
        viewModelScope.launch { progress.recordPromptUse() }
    }

    private companion object {
        const val MAX_QUERY = 60
    }
}
