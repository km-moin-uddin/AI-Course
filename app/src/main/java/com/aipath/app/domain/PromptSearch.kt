package com.aipath.app.domain

import com.aipath.app.data.content.PromptItem
import java.util.Locale

/** Prompt library filter (BUILD_SPEC.md 4.9): search, category chip and saved-only view. */
object PromptSearch {

    /**
     * Prompts matching every word of [query] in title, body or tags (case-insensitive),
     * in [category] (null = সব), and only saved ones when [savedOnly]. Order is kept.
     */
    fun filter(
        prompts: List<PromptItem>,
        query: String,
        category: String?,
        savedOnly: Boolean,
        saved: Set<String>,
    ): List<PromptItem> {
        val words = query.lowercase(Locale.ROOT).split(Regex("\\s+")).filter { it.isNotBlank() }
        return prompts.filter { prompt ->
            (category == null || prompt.category == category) &&
                (!savedOnly || prompt.id in saved) &&
                words.all { word -> prompt.searchText().contains(word) }
        }
    }

    private fun PromptItem.searchText(): String =
        (listOf(title, body) + tags).joinToString(" ").lowercase(Locale.ROOT)
}
