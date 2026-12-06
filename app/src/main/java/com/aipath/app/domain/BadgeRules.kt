package com.aipath.app.domain

import com.aipath.app.data.content.Catalog

/** Badge ids and rules from BUILD_SPEC.md 8.4. */
object BadgeRules {
    const val FIRST_LESSON = "first_lesson"
    const val STREAK_3 = "streak_3"
    const val STREAK_5 = "streak_5"
    const val STREAK_7 = "streak_7"
    const val FIRST_PROMPT = "first_prompt"
    const val FIRST_OFFER = "first_offer"
    const val TRACK_DONE = "track_done"

    /** Lesson whose practice list, fully ticked, earns [FIRST_OFFER]. */
    const val FIRST_OFFER_LESSON = "earn.basics.04"

    val all = listOf(FIRST_LESSON, STREAK_3, STREAK_5, STREAK_7, FIRST_PROMPT, FIRST_OFFER, TRACK_DONE)

    /** Badges earned from lesson completions and streak. */
    fun fromProgress(catalog: Catalog?, completed: Set<String>, longestStreak: Int): Set<String> = buildSet {
        if (completed.isNotEmpty()) add(FIRST_LESSON)
        if (longestStreak >= 3) add(STREAK_3)
        if (longestStreak >= 5) add(STREAK_5)
        if (longestStreak >= 7) add(STREAK_7)
        if (catalog != null && catalog.tracks.any { track ->
                track.lessons.isNotEmpty() && track.lessons.all { it.id in completed }
            }
        ) {
            add(TRACK_DONE)
        }
    }

    /** True when every practice item of [lessonId] is ticked and it is the first-offer lesson. */
    fun earnsFirstOffer(lessonId: String, practiceMask: Int, practiceCount: Int): Boolean {
        if (lessonId != FIRST_OFFER_LESSON || practiceCount <= 0) return false
        val full = (1 shl practiceCount) - 1
        return (practiceMask and full) == full
    }
}
