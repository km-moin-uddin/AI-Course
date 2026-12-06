package com.aipath.app.domain

/** XP rules from BUILD_SPEC.md 8.1. */
object XpRules {
    const val LESSON_FIRST_COMPLETION = 20
    const val CORRECT_ANSWER = 10

    /** Max minutes one lesson adds to a day (BUILD_SPEC.md 8.3). */
    const val MAX_MINUTES_PER_LESSON = 20

    /**
     * XP for finishing a lesson. Only the first completion earns XP, and only answers from
     * that first quiz attempt count. Replays earn 0.
     */
    fun lessonXp(firstCompletion: Boolean, correctAnswers: Int): Int =
        if (!firstCompletion) 0 else LESSON_FIRST_COMPLETION + CORRECT_ANSWER * correctAnswers.coerceAtLeast(0)

    /** Active time on lesson + quiz screens, rounded up to whole minutes, 1..20. */
    fun minutesFor(activeMillis: Long): Int {
        val minutes = (activeMillis.coerceAtLeast(0) + 59_999) / 60_000
        return minutes.toInt().coerceIn(1, MAX_MINUTES_PER_LESSON)
    }
}
