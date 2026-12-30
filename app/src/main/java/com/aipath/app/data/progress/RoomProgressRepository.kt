package com.aipath.app.data.progress

import com.aipath.app.data.content.Catalog
import com.aipath.app.data.content.ContentRepository
import com.aipath.app.domain.BadgeRules
import com.aipath.app.domain.LocalDay
import com.aipath.app.domain.StreakCalculator
import com.aipath.app.domain.XpRules
import com.aipath.app.util.TimeProvider
import com.aipath.app.util.today
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomProgressRepository @Inject constructor(
    private val dao: ProgressDao,
    private val tx: TransactionRunner,
    private val time: TimeProvider,
    private val content: ContentRepository,
) : ProgressRepository {

    override fun progress(): Flow<ProgressSnapshot> =
        combine(dao.observeLessons(), dao.observeDays(), dao.observeBadges()) { lessons, days, badges ->
            val today = time.today()
            val activity = days.mapNotNull { it.toModel() }.sortedBy { it.day }
            ProgressSnapshot(
                lessons = lessons.associate { it.lessonId to it.toModel() },
                days = activity,
                totalXp = activity.sumOf { it.xp },
                streak = StreakCalculator.calculate(countedDays(activity), today),
                badges = badges.map { it.badgeId }.toSet(),
                today = today,
            )
        }

    override suspend fun startLesson(lessonId: String) {
        tx.inTransaction {
            val row = dao.lesson(lessonId)
            when {
                row == null -> dao.upsertLesson(newRow(lessonId))
                row.status == LessonStatus.NOT_STARTED.name -> dao.upsertLesson(
                    row.copy(status = LessonStatus.STARTED.name, startedAt = time.nowMillis()),
                )
                else -> Unit
            }
        }
    }

    override suspend fun savePart(lessonId: String, part: Int) {
        tx.inTransaction {
            val row = dao.lesson(lessonId) ?: newRow(lessonId)
            dao.upsertLesson(row.copy(lastPart = part.coerceAtLeast(0)))
        }
    }

    override suspend fun setPractice(lessonId: String, index: Int, done: Boolean, practiceCount: Int) {
        if (index !in 0..30) return
        tx.inTransaction {
            val row = dao.lesson(lessonId) ?: newRow(lessonId)
            val bit = 1 shl index
            val mask = if (done) row.practiceMask or bit else row.practiceMask and bit.inv()
            dao.upsertLesson(row.copy(practiceMask = mask))
            if (BadgeRules.earnsFirstOffer(lessonId, mask, practiceCount)) {
                dao.insertBadge(BadgeEntity(BadgeRules.FIRST_OFFER, time.nowMillis()))
            }
            Unit
        }
    }

    override suspend fun addActiveTime(lessonId: String, millis: Long) {
        if (millis <= 0) return
        tx.inTransaction {
            val row = dao.lesson(lessonId) ?: newRow(lessonId)
            dao.upsertLesson(row.copy(activeMs = row.activeMs + millis))
        }
    }

    override suspend fun completeLesson(lessonId: String, correct: Int, total: Int): CompletionResult {
        // Read outside the transaction: assets, not the database.
        val catalog = loadCatalog()
        return tx.inTransaction {
            val now = time.nowMillis()
            val today = time.today()
            val row = dao.lesson(lessonId) ?: newRow(lessonId)
            val firstCompletion = row.firstCompletedAt == null
            val xp = XpRules.lessonXp(firstCompletion, correct)
            val minutes = XpRules.minutesFor(row.activeMs)

            dao.upsertLesson(
                row.copy(
                    status = LessonStatus.COMPLETED.name,
                    lastPart = 0,
                    correct = correct,
                    total = total,
                    xp = row.xp + xp,
                    activeMs = 0,
                    completedAt = now,
                    firstCompletedAt = row.firstCompletedAt ?: now,
                ),
            )

            val key = today.toIsoString()
            val day = dao.day(key) ?: DailyActivityEntity(date = key)
            dao.upsertDay(
                day.copy(
                    minutes = day.minutes + minutes,
                    lessonsDone = day.lessonsDone + 1,
                    xp = day.xp + xp,
                ),
            )

            val activity = dao.days().mapNotNull { it.toModel() }
            val streak = StreakCalculator.calculate(countedDays(activity), today)
            val completed = dao.lessons()
                .filter { it.status == LessonStatus.COMPLETED.name }
                .map { it.lessonId }
                .toSet()
            val before = dao.badges().map { it.badgeId }.toSet()
            val earned = BadgeRules.fromProgress(catalog, completed, streak.longest)
            val newBadges = earned - before
            newBadges.forEach { dao.insertBadge(BadgeEntity(it, now)) }

            CompletionResult(
                xpEarned = xp,
                correct = correct,
                total = total,
                streak = streak.current,
                firstCompletion = firstCompletion,
                newBadges = newBadges,
            )
        }
    }

    override suspend fun resetLessons(lessonIds: List<String>) {
        tx.inTransaction {
            lessonIds.forEach { id ->
                val row = dao.lesson(id) ?: return@forEach
                dao.upsertLesson(
                    row.copy(
                        status = LessonStatus.NOT_STARTED.name,
                        lastPart = 0,
                        practiceMask = 0,
                        correct = 0,
                        total = 0,
                        activeMs = 0,
                        completedAt = null,
                    ),
                )
            }
        }
    }

    override fun bookmarks(): Flow<Set<String>> =
        dao.observeBookmarks().map { rows -> rows.map { it.promptId }.toSet() }

    override suspend fun toggleBookmark(promptId: String): Boolean = tx.inTransaction {
        if (dao.bookmark(promptId) != null) {
            dao.deleteBookmark(promptId)
            false
        } else {
            dao.insertBookmark(BookmarkEntity(promptId, time.nowMillis()))
            true
        }
    }

    override suspend fun recordPromptUse() {
        dao.insertBadge(BadgeEntity(BadgeRules.FIRST_PROMPT, time.nowMillis()))
    }

    private suspend fun loadCatalog(): Catalog? =
        try {
            content.catalog().first()
        } catch (e: Exception) {
            null
        }

    private fun newRow(lessonId: String) = LessonProgressEntity(
        lessonId = lessonId,
        status = LessonStatus.STARTED.name,
        startedAt = time.nowMillis(),
    )

    private fun countedDays(activity: List<DailyActivity>): List<LocalDay> =
        activity.filter { it.lessonsDone > 0 }.map { it.day }
}

private fun LessonProgressEntity.toModel() = LessonProgress(
    lessonId = lessonId,
    status = LessonStatus.entries.firstOrNull { it.name == status } ?: LessonStatus.STARTED,
    lastPart = lastPart,
    practiceMask = practiceMask,
    correct = correct,
    total = total,
    xp = xp,
    everCompleted = firstCompletedAt != null,
)

private fun DailyActivityEntity.toModel(): DailyActivity? =
    LocalDay.parse(date)?.let { DailyActivity(it, minutes, lessonsDone, xp) }
