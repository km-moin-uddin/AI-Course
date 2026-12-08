package com.aipath.app.domain

import com.aipath.app.domain.LessonState.AVAILABLE
import com.aipath.app.domain.LessonState.CURRENT
import com.aipath.app.domain.LessonState.DONE
import com.aipath.app.domain.LessonState.LOCKED
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnlockRulesTest {

    private val ids = listOf("a", "b", "c", "d")

    @Test
    fun firstLessonIsOpenAtStart() {
        assertEquals(listOf(CURRENT, LOCKED, LOCKED, LOCKED), UnlockRules.states(ids, emptySet()))
    }

    @Test
    fun completingALessonUnlocksTheNext() {
        assertEquals(listOf(DONE, DONE, CURRENT, LOCKED), UnlockRules.states(ids, setOf("a", "b")))
    }

    @Test
    fun allDoneHasNoCurrent() {
        assertEquals(listOf(DONE, DONE, DONE, DONE), UnlockRules.states(ids, ids.toSet()))
    }

    @Test
    fun onlyOneCurrentWhenSeveralAreOpen() {
        // "c" done but "b" not (e.g. after a content change): b is current, d is available.
        assertEquals(listOf(DONE, CURRENT, DONE, AVAILABLE), UnlockRules.states(ids, setOf("a", "c")))
    }

    @Test
    fun isUnlocked() {
        assertTrue(UnlockRules.isUnlocked(ids, "a", emptySet()))
        assertFalse(UnlockRules.isUnlocked(ids, "b", emptySet()))
        assertTrue(UnlockRules.isUnlocked(ids, "b", setOf("a")))
        assertFalse(UnlockRules.isUnlocked(ids, "zzz", setOf("a")))
    }
}
