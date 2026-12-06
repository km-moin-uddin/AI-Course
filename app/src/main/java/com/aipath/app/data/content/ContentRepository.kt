package com.aipath.app.data.content

import kotlinx.coroutines.flow.Flow

/**
 * Content access for screens (BUILD_SPEC.md 7.4). The demo reads bundled assets;
 * Phase 1 adds a cache-first remote implementation behind the same interface.
 */
interface ContentRepository {
    fun catalog(): Flow<Catalog>
    fun config(): Flow<AppConfig>
    fun pillars(locale: AppLocale): Flow<List<PillarText>>
    fun tracks(locale: AppLocale): Flow<List<TrackText>>
    fun prompts(locale: AppLocale): Flow<List<PromptItem>>
    suspend fun lesson(id: String, locale: AppLocale): LessonResult
}

sealed interface LessonResult {
    /** [isFallback] is true when the requested locale was missing and English was loaded. */
    data class Ok(val lesson: Lesson, val isFallback: Boolean) : LessonResult

    /** No file for this id in the requested locale or in the fallback. */
    data object Missing : LessonResult

    /** A file exists but does not parse; the screen shows a friendly error card. */
    data class Broken(val reason: String) : LessonResult
}
