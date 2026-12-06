package com.aipath.app.domain

enum class LessonState {
    /** Completed at least once. */
    DONE,

    /** The next lesson to do in this track (expanded card on the Path screen). */
    CURRENT,

    /** Open but not the next one (only after content changes); shown as a normal row. */
    AVAILABLE,

    /** The previous lesson is not completed yet. */
    LOCKED,
}

/** Unlock rules from BUILD_SPEC.md 8.5. */
object UnlockRules {

    /** States for a track's lessons, in track order. */
    fun states(lessonIds: List<String>, completed: Set<String>): List<LessonState> {
        var currentGiven = false
        return lessonIds.mapIndexed { index, id ->
            val unlocked = index == 0 || lessonIds[index - 1] in completed
            when {
                id in completed -> LessonState.DONE
                !unlocked -> LessonState.LOCKED
                !currentGiven -> LessonState.CURRENT.also { currentGiven = true }
                else -> LessonState.AVAILABLE
            }
        }
    }

    /** Lesson 1 of every track is open; lesson n+1 opens when lesson n is completed. */
    fun isUnlocked(lessonIds: List<String>, lessonId: String, completed: Set<String>): Boolean {
        val index = lessonIds.indexOf(lessonId)
        if (index < 0) return false
        return index == 0 || lessonIds[index - 1] in completed || lessonId in completed
    }
}
