package com.aipath.app.domain

import com.aipath.app.data.content.Catalog
import com.aipath.app.data.content.CatalogTrack

/** Recommendation rules from BUILD_SPEC.md 8.5. */
object Recommender {

    /**
     * A pillar's tracks: tracks whose interests overlap the user's come first, then by
     * catalog order.
     */
    fun orderedTracks(catalog: Catalog, pillarId: String, interests: Set<String>): List<CatalogTrack> =
        catalog.tracks
            .filter { it.pillar == pillarId }
            .sortedWith(
                compareByDescending<CatalogTrack> { track -> track.interests.any { it in interests } }
                    .thenBy { it.order },
            )

    /** Track the Learn tab opens: the last opened one, else the goal pillar's first track. */
    fun learnTrack(catalog: Catalog, lastTrackId: String?, goal: String, interests: Set<String>): String? =
        lastTrackId?.takeIf { catalog.track(it) != null }
            ?: orderedTracks(catalog, goal, interests).firstOrNull()?.id
            ?: catalog.tracks.minByOrNull { it.order }?.id

    /**
     * Lesson for the Home continue card: the first not-completed lesson of the last opened
     * track; otherwise the first not-completed lesson in the goal pillar. Null when all done.
     */
    fun continueLesson(
        catalog: Catalog,
        lastTrackId: String?,
        goal: String,
        interests: Set<String>,
        completed: Set<String>,
    ): String? {
        val lastTrack = lastTrackId?.let { catalog.track(it) }
        val candidates = listOfNotNull(lastTrack) + orderedTracks(catalog, goal, interests)
        return candidates.firstNotNullOfOrNull { track ->
            track.lessons.firstOrNull { it.id !in completed }?.id
        }
    }

    /** Lesson after [lessonId] in its track, or null if it is the last one. */
    fun nextInTrack(catalog: Catalog, lessonId: String): String? {
        val lessons = catalog.trackOfLesson(lessonId)?.lessons ?: return null
        val index = lessons.indexOfFirst { it.id == lessonId }
        return lessons.getOrNull(index + 1)?.id
    }
}
