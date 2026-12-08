package com.aipath.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BadgeRulesTest {

    private val catalog = testCatalog()

    @Test
    fun nothingEarnedAtStart() {
        assertEquals(emptySet<String>(), BadgeRules.fromProgress(catalog, emptySet(), 0))
    }

    @Test
    fun firstLessonAndStreakBadges() {
        val earned = BadgeRules.fromProgress(catalog, setOf("earn.basics.01"), 5)
        assertEquals(setOf(BadgeRules.FIRST_LESSON, BadgeRules.STREAK_3, BadgeRules.STREAK_5), earned)
    }

    @Test
    fun trackDoneWhenAllLessonsOfAnyTrackAreDone() {
        val earned = BadgeRules.fromProgress(catalog, setOf("study.smart.01", "study.smart.02"), 1)
        assertTrue(BadgeRules.TRACK_DONE in earned)
    }

    @Test
    fun firstOfferNeedsEveryPracticeItemOfLessonFour() {
        assertTrue(BadgeRules.earnsFirstOffer("earn.basics.04", 0b1111, 4))
        assertFalse(BadgeRules.earnsFirstOffer("earn.basics.04", 0b0111, 4))
        assertFalse(BadgeRules.earnsFirstOffer("earn.basics.03", 0b1111, 4))
        assertFalse(BadgeRules.earnsFirstOffer("earn.basics.04", 0, 0))
    }
}
