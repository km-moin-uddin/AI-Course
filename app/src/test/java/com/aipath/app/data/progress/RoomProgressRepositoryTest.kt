package com.aipath.app.data.progress

import com.aipath.app.data.content.AssetContentRepository
import com.aipath.app.data.content.FileContentSource
import com.aipath.app.data.content.RecordingLogger
import com.aipath.app.domain.BadgeRules
import com.aipath.app.domain.LocalDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomProgressRepositoryTest {

    private val dao = FakeProgressDao()
    private val time = FakeTime(LocalDay.of(2026, 12, 6))
    private val content = AssetContentRepository(FileContentSource(), RecordingLogger(), Dispatchers.Unconfined)
    private val repo = RoomProgressRepository(dao, DirectTransactionRunner, time, content)

    @Test
    fun firstCompletionEarnsLessonAndAnswerXp() = runBlocking {
        repo.startLesson("earn.basics.04")
        val result = repo.completeLesson("earn.basics.04", correct = 3, total = 4)

        assertEquals(50, result.xpEarned)
        assertTrue(result.firstCompletion)
        assertEquals(1, result.streak)
        assertTrue(BadgeRules.FIRST_LESSON in result.newBadges)

        val snapshot = repo.progress().first()
        assertEquals(50, snapshot.totalXp)
        assertEquals(setOf("earn.basics.04"), snapshot.completed)
        assertEquals(1, snapshot.lessonsDoneToday())
    }

    @Test
    fun replayEarnsNoXpButCountsForTheDay() = runBlocking {
        repo.completeLesson("earn.basics.01", correct = 1, total = 1)
        val replay = repo.completeLesson("earn.basics.01", correct = 1, total = 1)

        assertEquals(0, replay.xpEarned)
        assertFalse(replay.firstCompletion)
        assertTrue(replay.newBadges.isEmpty())
        val snapshot = repo.progress().first()
        assertEquals(30, snapshot.totalXp)
        assertEquals(2, snapshot.lessonsDoneToday())
    }

    @Test
    fun streakGrowsOverConsecutiveDays() = runBlocking {
        repo.completeLesson("earn.basics.01", 0, 1)
        time.day = time.day + 1
        repo.completeLesson("earn.basics.02", 0, 1)
        time.day = time.day + 1
        val third = repo.completeLesson("earn.basics.03", 0, 1)

        assertEquals(3, third.streak)
        assertTrue(BadgeRules.STREAK_3 in third.newBadges)
    }

    @Test
    fun activeTimeBecomesMinutesOnCompletion() = runBlocking {
        repo.startLesson("earn.basics.01")
        repo.addActiveTime("earn.basics.01", 4 * 60_000L + 10_000L)
        repo.completeLesson("earn.basics.01", 1, 1)

        val today = repo.progress().first().days.single()
        assertEquals(5, today.minutes)
        assertEquals(0L, dao.lesson("earn.basics.01")!!.activeMs)
    }

    @Test
    fun practiceIsSavedPerItemAndFullListEarnsFirstOffer() = runBlocking {
        repeat(3) { repo.setPractice("earn.basics.04", it, done = true, practiceCount = 4) }
        repo.setPractice("earn.basics.04", 1, done = false, practiceCount = 4)

        var lesson = repo.progress().first().lesson("earn.basics.04")!!
        assertTrue(lesson.isPracticeDone(0))
        assertFalse(lesson.isPracticeDone(1))
        assertFalse(BadgeRules.FIRST_OFFER in repo.progress().first().badges)

        repo.setPractice("earn.basics.04", 1, done = true, practiceCount = 4)
        repo.setPractice("earn.basics.04", 3, done = true, practiceCount = 4)
        lesson = repo.progress().first().lesson("earn.basics.04")!!
        assertEquals(0b1111, lesson.practiceMask)
        assertTrue(BadgeRules.FIRST_OFFER in repo.progress().first().badges)
    }

    @Test
    fun resetClearsProgressButNeverPaysXpTwice() = runBlocking {
        repo.savePart("earn.basics.01", 2)
        repo.completeLesson("earn.basics.01", 1, 1)
        repo.resetLessons(listOf("earn.basics.01"))

        val afterReset = repo.progress().first()
        assertTrue(afterReset.completed.isEmpty())
        assertEquals(30, afterReset.totalXp)
        assertTrue(afterReset.lesson("earn.basics.01")!!.everCompleted)

        val again = repo.completeLesson("earn.basics.01", 1, 1)
        assertEquals(0, again.xpEarned)
    }

    @Test
    fun savePartIsRememberedAndResetOnCompletion() = runBlocking {
        repo.startLesson("earn.basics.04")
        repo.savePart("earn.basics.04", 3)
        assertEquals(3, repo.progress().first().lesson("earn.basics.04")!!.lastPart)

        repo.completeLesson("earn.basics.04", 4, 4)
        assertEquals(0, repo.progress().first().lesson("earn.basics.04")!!.lastPart)
    }

    @Test
    fun bookmarksToggle() = runBlocking {
        assertTrue(repo.toggleBookmark("p.earn.ideas"))
        assertEquals(setOf("p.earn.ideas"), repo.bookmarks().first())
        assertFalse(repo.toggleBookmark("p.earn.ideas"))
        assertTrue(repo.bookmarks().first().isEmpty())
    }

    @Test
    fun promptUseEarnsFirstPromptBadgeOnce() = runBlocking {
        repo.recordPromptUse()
        repo.recordPromptUse()
        assertEquals(setOf(BadgeRules.FIRST_PROMPT), repo.progress().first().badges)
    }
}
