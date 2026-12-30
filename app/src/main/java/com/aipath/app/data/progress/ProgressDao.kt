package com.aipath.app.data.progress

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeLessons(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress")
    suspend fun lessons(): List<LessonProgressEntity>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun lesson(lessonId: String): LessonProgressEntity?

    @Upsert
    suspend fun upsertLesson(entity: LessonProgressEntity)

    @Query("SELECT * FROM daily_activity")
    fun observeDays(): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity")
    suspend fun days(): List<DailyActivityEntity>

    @Query("SELECT * FROM daily_activity WHERE date = :date")
    suspend fun day(date: String): DailyActivityEntity?

    @Upsert
    suspend fun upsertDay(entity: DailyActivityEntity)

    @Query("SELECT * FROM badges")
    fun observeBadges(): Flow<List<BadgeEntity>>

    @Query("SELECT * FROM badges")
    suspend fun badges(): List<BadgeEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(badge: BadgeEntity)

    @Query("SELECT * FROM bookmarks")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE promptId = :promptId")
    suspend fun bookmark(promptId: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE promptId = :promptId")
    suspend fun deleteBookmark(promptId: String)
}
