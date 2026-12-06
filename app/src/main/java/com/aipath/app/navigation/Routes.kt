package com.aipath.app.navigation

import kotlinx.serialization.Serializable

/** Type-safe routes for Navigation Compose (BUILD_SPEC.md section 4). */
sealed interface Route {
    @Serializable data object Welcome : Route
    @Serializable data object Goal : Route
    @Serializable data object Interests : Route
    @Serializable data object Home : Route
    @Serializable data class Path(val trackId: String) : Route
    @Serializable data class Lesson(val lessonId: String) : Route
    @Serializable data class Quiz(val lessonId: String) : Route
    @Serializable data class LessonDone(val lessonId: String) : Route
    @Serializable data object Prompts : Route
    @Serializable data object Progress : Route
    @Serializable data object Mentor : Route
    @Serializable data object Premium : Route
    @Serializable data object Settings : Route
}

/** Placeholder ids until the content layer (M2) and recommender (M4) exist. */
object DemoIds {
    const val FIRST_TRACK = "earn.basics"
    const val FIRST_LESSON = "earn.basics.01"
}
