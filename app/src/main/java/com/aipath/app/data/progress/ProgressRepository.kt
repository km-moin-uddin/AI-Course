package com.aipath.app.data.progress

import com.aipath.app.domain.LocalDay
import com.aipath.app.domain.Streak
import kotlinx.coroutines.flow.Flow

enum class LessonStatus { NOT_STARTED, STARTED, COMPLETED }

data class LessonProgress(
    val lessonId: String,
    val status: LessonStatus,
    val lastPart: Int,
    val practiceMask: Int,
    val correct: Int,
    val total: Int,
    val xp: Int,
    /** True once the lesson was completed at least once (survives a track reset). */
    val everCompleted: Boolean,
) {
    val isCompleted: Boolean get() = status == LessonStatus.COMPLETED
    fun isPracticeDone(index: Int): Boolean = index in 0..30 && (practiceMask and (1 shl index)) != 0
}

data class DailyActivity(
    val day: LocalDay,
    val minutes: Int,
    val lessonsDone: Int,
    val xp: Int,
)

/** Everything the screens need about progress (BUILD_SPEC.md 7.4). */
data class ProgressSnapshot(
    val lessons: Map<String, LessonProgress> = emptyMap(),
    val days: List<DailyActivity> = emptyList(),
    val totalXp: Int = 0,
    val streak: Streak = Streak.NONE,
    val badges: Set<String> = emptySet(),
    val today: LocalDay = LocalDay(0),
) {
    val completed: Set<String> = lessons.values.filter { it.isCompleted }.map { it.lessonId }.toSet()

    fun lesson(id: String): LessonProgress? = lessons[id]
    fun lessonsDoneToday(): Int = days.firstOrNull { it.day == today }?.lessonsDone ?: 0
}

data class CompletionResult(
    val xpEarned: Int,
    val correct: Int,
    val total: Int,
    val streak: Int,
    val firstCompletion: Boolean,
    val newBadges: Set<String>,
)

interface ProgressRepository {
    fun progress(): Flow<ProgressSnapshot>
    suspend fun startLesson(lessonId: String)
    suspend fun savePart(lessonId: String, part: Int)
    suspend fun setPractice(lessonId: String, index: Int, done: Boolean, practiceCount: Int)
    suspend fun addActiveTime(lessonId: String, millis: Long)
    suspend fun completeLesson(lessonId: String, correct: Int, total: Int): CompletionResult

    /** "ট্র্যাক রিসেট": clears status, part and practice; earned XP and history stay. */
    suspend fun resetLessons(lessonIds: List<String>)

    /** Saved prompt ids (Prompts tab bookmark). */
    fun bookmarks(): Flow<Set<String>>

    /** Saves the prompt if it is not saved, else removes it. Returns true when it is now saved. */
    suspend fun toggleBookmark(promptId: String): Boolean

    /** A prompt was copied or opened in an AI app; earns the first-prompt badge once. */
    suspend fun recordPromptUse()
}
