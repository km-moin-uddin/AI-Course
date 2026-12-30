package com.aipath.app.data.progress

import com.aipath.app.domain.LocalDay
import com.aipath.app.util.TimeProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.TimeZone

/** In-memory stand-in for the Room DAO, so repository logic runs as a plain JVM test. */
class FakeProgressDao : ProgressDao {
    private val lessonRows = MutableStateFlow<Map<String, LessonProgressEntity>>(emptyMap())
    private val dayRows = MutableStateFlow<Map<String, DailyActivityEntity>>(emptyMap())
    private val badgeRows = MutableStateFlow<Map<String, BadgeEntity>>(emptyMap())

    override fun observeLessons(): Flow<List<LessonProgressEntity>> = lessonRows.map { it.values.toList() }
    override suspend fun lessons(): List<LessonProgressEntity> = lessonRows.value.values.toList()
    override suspend fun lesson(lessonId: String): LessonProgressEntity? = lessonRows.value[lessonId]
    override suspend fun upsertLesson(entity: LessonProgressEntity) {
        lessonRows.value = lessonRows.value + (entity.lessonId to entity)
    }

    override fun observeDays(): Flow<List<DailyActivityEntity>> = dayRows.map { it.values.toList() }
    override suspend fun days(): List<DailyActivityEntity> = dayRows.value.values.toList()
    override suspend fun day(date: String): DailyActivityEntity? = dayRows.value[date]
    override suspend fun upsertDay(entity: DailyActivityEntity) {
        dayRows.value = dayRows.value + (entity.date to entity)
    }

    override fun observeBadges(): Flow<List<BadgeEntity>> = badgeRows.map { it.values.toList() }
    override suspend fun badges(): List<BadgeEntity> = badgeRows.value.values.toList()
    override suspend fun insertBadge(badge: BadgeEntity) {
        if (badge.badgeId !in badgeRows.value) badgeRows.value = badgeRows.value + (badge.badgeId to badge)
    }

    private val bookmarkRows = MutableStateFlow<Map<String, BookmarkEntity>>(emptyMap())

    override fun observeBookmarks(): Flow<List<BookmarkEntity>> = bookmarkRows.map { it.values.toList() }
    override suspend fun bookmark(promptId: String): BookmarkEntity? = bookmarkRows.value[promptId]
    override suspend fun insertBookmark(bookmark: BookmarkEntity) {
        if (bookmark.promptId !in bookmarkRows.value) {
            bookmarkRows.value = bookmarkRows.value + (bookmark.promptId to bookmark)
        }
    }
    override suspend fun deleteBookmark(promptId: String) {
        bookmarkRows.value = bookmarkRows.value - promptId
    }
}

object DirectTransactionRunner : TransactionRunner {
    override suspend fun <R> inTransaction(block: suspend () -> R): R = block()
}

/** Clock fixed at noon UTC on [day]; move it with [day]. */
class FakeTime(var day: LocalDay) : TimeProvider {
    override fun nowMillis(): Long = day.epochDay * 86_400_000L + 12 * 3_600_000L
    override fun timeZone(): TimeZone = TimeZone.getTimeZone("UTC")
}
