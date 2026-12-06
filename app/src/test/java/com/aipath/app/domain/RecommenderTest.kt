package com.aipath.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecommenderTest {

    private val catalog = testCatalog()

    @Test
    fun interestsMoveMatchingTracksFirst() {
        assertEquals(
            listOf("earn.basics", "earn.design"),
            Recommender.orderedTracks(catalog, "earn", emptySet()).map { it.id },
        )
        assertEquals(
            listOf("earn.design", "earn.basics"),
            Recommender.orderedTracks(catalog, "earn", setOf("design")).map { it.id },
        )
    }

    @Test
    fun learnTabOpensLastTrackElseGoalTrack() {
        assertEquals("study.smart", Recommender.learnTrack(catalog, "study.smart", "earn", emptySet()))
        assertEquals("earn.basics", Recommender.learnTrack(catalog, null, "earn", emptySet()))
        assertEquals("earn.design", Recommender.learnTrack(catalog, "gone.track", "earn", setOf("design")))
    }

    @Test
    fun continueLessonIsFirstUnfinishedInLastTrack() {
        val completed = setOf("study.smart.01")
        assertEquals("study.smart.02", Recommender.continueLesson(catalog, "study.smart", "earn", emptySet(), completed))
    }

    @Test
    fun continueLessonFallsBackToGoalPillar() {
        assertEquals("earn.basics.01", Recommender.continueLesson(catalog, null, "earn", emptySet(), emptySet()))
        val lastTrackDone = setOf("study.smart.01", "study.smart.02")
        assertEquals("earn.basics.01", Recommender.continueLesson(catalog, "study.smart", "earn", emptySet(), lastTrackDone))
    }

    @Test
    fun continueLessonIsNullWhenAllDone() {
        val all = catalog.lessonIds().toSet()
        assertNull(Recommender.continueLesson(catalog, null, "earn", emptySet(), all))
    }

    @Test
    fun nextInTrack() {
        assertEquals("earn.basics.02", Recommender.nextInTrack(catalog, "earn.basics.01"))
        assertNull(Recommender.nextInTrack(catalog, "earn.basics.03"))
        assertNull(Recommender.nextInTrack(catalog, "missing"))
    }
}
