package com.aipath.app.domain

import com.aipath.app.data.content.PromptItem
import org.junit.Assert.assertEquals
import org.junit.Test

class PromptSearchTest {

    private val prompts = listOf(
        PromptItem("a", "earn", "Find service ideas", "Suggest 5 small services", listOf("freelancing")),
        PromptItem("b", "study", "Understand a hard topic", "Explain [topic] simply", listOf("study")),
        PromptItem("c", "daily", "মাসের বাজেট বানান", "আমার মাসিক আয় [আয়]", listOf("বাজেট")),
    )

    private fun ids(query: String = "", category: String? = null, savedOnly: Boolean = false, saved: Set<String> = emptySet()) =
        PromptSearch.filter(prompts, query, category, savedOnly, saved).map { it.id }

    @Test
    fun emptyQueryReturnsAll() = assertEquals(listOf("a", "b", "c"), ids())

    @Test
    fun searchesTitleBodyAndTagsIgnoringCase() {
        assertEquals(listOf("a"), ids("SERVICE"))
        assertEquals(listOf("b"), ids("explain"))
        assertEquals(listOf("a"), ids("freelancing"))
        assertEquals(listOf("c"), ids("বাজেট"))
    }

    @Test
    fun everyWordMustMatch() {
        assertEquals(listOf("a"), ids("small ideas"))
        assertEquals(emptyList<String>(), ids("small topic"))
    }

    @Test
    fun categoryAndSavedFilters() {
        assertEquals(listOf("b"), ids(category = "study"))
        assertEquals(listOf("c"), ids(savedOnly = true, saved = setOf("c")))
        assertEquals(emptyList<String>(), ids(category = "earn", savedOnly = true, saved = setOf("c")))
    }
}
