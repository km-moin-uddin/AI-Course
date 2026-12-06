package com.aipath.app.data.content

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssetContentRepositoryTest {

    private val real = FileContentSource()
    private val logger = RecordingLogger()

    private fun repo(source: ContentSource = real) =
        AssetContentRepository(source, logger, Dispatchers.Unconfined)

    @Test
    fun loadsCatalogWithAllPillars() = runBlocking {
        val catalog = repo().catalog().first()
        assertEquals(listOf("earn", "study", "pro", "daily"), catalog.pillars.sortedBy { it.order }.map { it.id })
        assertEquals(6, catalog.track("earn.basics")!!.lessons.size)
    }

    @Test
    fun loadsBanglaLessonWithoutFallback() = runBlocking {
        val result = repo().lesson("earn.basics.04", AppLocale.BN)
        assertTrue(result is LessonResult.Ok)
        result as LessonResult.Ok
        assertFalse(result.isFallback)
        assertEquals("ফ্রি AI দিয়ে আপনার প্রথম ফ্রিল্যান্স সার্ভিস", result.lesson.title)
        assertEquals(4, result.lesson.quiz.size)
        assertEquals(1, result.lesson.promptStep)
    }

    @Test
    fun missingBanglaLessonFallsBackToEnglish() = runBlocking {
        val source = MapContentSource(mapOf("bn/lessons/earn.basics.04.json" to null), base = real)
        val result = repo(source).lesson("earn.basics.04", AppLocale.BN)
        assertTrue(result is LessonResult.Ok)
        result as LessonResult.Ok
        assertTrue(result.isFallback)
        assertEquals("Build Your First Freelance Service with Free AI", result.lesson.title)
    }

    @Test
    fun unknownLessonIsMissing() = runBlocking {
        assertEquals(LessonResult.Missing, repo().lesson("earn.basics.99", AppLocale.BN))
        assertTrue(logger.messages.isNotEmpty())
    }

    @Test
    fun brokenLessonIsReportedNotThrown() = runBlocking {
        val source = MapContentSource(mapOf("bn/lessons/earn.basics.04.json" to "{ broken"), base = real)
        val result = repo(source).lesson("earn.basics.04", AppLocale.BN)
        assertTrue(result is LessonResult.Broken)
        assertTrue(logger.messages.isNotEmpty())
    }

    @Test
    fun lessonWithWrongIdIsBroken() = runBlocking {
        val other = real.read("bn/lessons/earn.basics.01.json")
        val source = MapContentSource(mapOf("bn/lessons/earn.basics.04.json" to other), base = real)
        assertTrue(repo(source).lesson("earn.basics.04", AppLocale.BN) is LessonResult.Broken)
    }

    @Test
    fun promptsFallBackToEnglishWhenLocaleFileMissing() = runBlocking {
        val source = MapContentSource(mapOf("bn/prompts.json" to null), base = real)
        val prompts = repo(source).prompts(AppLocale.BN).first()
        assertEquals(8, prompts.size)
        assertEquals("Find service ideas", prompts.first { it.id == "p.earn.ideas" }.title)
    }

    @Test
    fun banglaAndEnglishPromptsHaveSameIds() = runBlocking {
        val bn = repo().prompts(AppLocale.BN).first().map { it.id }
        val en = repo().prompts(AppLocale.EN).first().map { it.id }
        assertEquals(en.toSet(), bn.toSet())
    }

    @Test
    fun configHasAiAppUrls() = runBlocking {
        val config = repo().config().first()
        assertEquals("https://chatgpt.com/", config.aiApps.chatgpt)
        assertFalse(config.features.mentor)
    }

    @Test
    fun localeFromCodeDefaultsToBangla() {
        assertEquals(AppLocale.EN, AppLocale.fromCode("en"))
        assertEquals(AppLocale.BN, AppLocale.fromCode("bn"))
        assertEquals(AppLocale.BN, AppLocale.fromCode("fr"))
        assertEquals(AppLocale.BN, AppLocale.fromCode(null))
    }
}
