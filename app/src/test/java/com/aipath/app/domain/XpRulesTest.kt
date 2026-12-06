package com.aipath.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class XpRulesTest {

    @Test
    fun lessonPlusThreeOfFourCorrectIsFifty() {
        // The example in BUILD_SPEC.md 8.1 and the Done screen design.
        assertEquals(50, XpRules.lessonXp(firstCompletion = true, correctAnswers = 3))
    }

    @Test
    fun replayEarnsNothing() {
        assertEquals(0, XpRules.lessonXp(firstCompletion = false, correctAnswers = 4))
    }

    @Test
    fun minutesAreRoundedUpAndCapped() {
        assertEquals(1, XpRules.minutesFor(0))
        assertEquals(1, XpRules.minutesFor(30_000))
        assertEquals(2, XpRules.minutesFor(60_001))
        assertEquals(7, XpRules.minutesFor(7 * 60_000))
        assertEquals(20, XpRules.minutesFor(3 * 60 * 60_000))
    }
}
