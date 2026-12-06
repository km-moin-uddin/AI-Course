package com.aipath.app.navigation

import kotlinx.serialization.Serializable

/** Type-safe routes for Navigation Compose (BUILD_SPEC.md section 4). */
sealed interface Route {
    @Serializable data object Welcome : Route
    @Serializable data object Goal : Route
    @Serializable data object Interests : Route
    @Serializable data object Home : Route
    /** [trackId] null = the Learn tab: last opened track, else the goal pillar's first track. */
    @Serializable data class Path(val trackId: String? = null) : Route
    @Serializable data class Lesson(val lessonId: String) : Route

    /** [locale] is the content language the lesson was read in (it can differ from the UI). */
    @Serializable data class Quiz(val lessonId: String, val locale: String) : Route

    /** Result of the quiz that was just finished. */
    @Serializable data class LessonDone(
        val lessonId: String,
        val locale: String,
        val xp: Int,
        val correct: Int,
        val total: Int,
    ) : Route
    @Serializable data object Prompts : Route
    @Serializable data object Progress : Route
    @Serializable data object Mentor : Route
    @Serializable data object Premium : Route
    @Serializable data object Settings : Route
}

/** Placeholder id for the Home button until the continue card is built (M5). */
object DemoIds {
    const val FIRST_LESSON = "earn.basics.01"
}
