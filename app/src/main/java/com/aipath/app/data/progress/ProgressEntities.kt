package com.aipath.app.data.progress

import androidx.room.Entity
import androidx.room.PrimaryKey

// Room tables from BUILD_SPEC.md 7.5. `syncedAt` is for Phase 1 sync and unused in the demo.

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    /** [LessonStatus] name. */
    val status: String,
    val lastPart: Int = 0,
    /** Bit i set = practice item i ticked. */
    val practiceMask: Int = 0,
    /** Correct answers / questions in the latest quiz attempt. */
    val correct: Int = 0,
    val total: Int = 0,
    /** XP this lesson has earned (only the first completion earns any). */
    val xp: Int = 0,
    /** Time on lesson + quiz screens since the last completion. */
    val activeMs: Long = 0,
    val startedAt: Long,
    val completedAt: Long? = null,
    /** Kept when a track is reset, so XP is never earned twice for the same lesson. */
    val firstCompletedAt: Long? = null,
    val syncedAt: Long? = null,
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    /** Local date, "yyyy-MM-dd". */
    @PrimaryKey val date: String,
    val minutes: Int = 0,
    val lessonsDone: Int = 0,
    val xp: Int = 0,
    val syncedAt: Long? = null,
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val promptId: String,
    val createdAt: Long,
)

@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val badgeId: String,
    val earnedAt: Long,
)
