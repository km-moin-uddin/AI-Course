package com.aipath.app.data.progress

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import javax.inject.Inject

@Database(
    entities = [
        LessonProgressEntity::class,
        DailyActivityEntity::class,
        BookmarkEntity::class,
        BadgeEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
}

/** Runs a block in one database transaction; a plain call in unit tests. */
interface TransactionRunner {
    suspend fun <R> inTransaction(block: suspend () -> R): R
}

class RoomTransactionRunner @Inject constructor(private val db: AppDatabase) : TransactionRunner {
    override suspend fun <R> inTransaction(block: suspend () -> R): R = db.withTransaction(block)
}
