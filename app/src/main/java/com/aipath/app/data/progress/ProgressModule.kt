package com.aipath.app.data.progress

import android.content.Context
import androidx.room.Room
import com.aipath.app.util.SystemTimeProvider
import com.aipath.app.util.TimeProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProgressModule {

    @Binds
    abstract fun bindProgressRepository(impl: RoomProgressRepository): ProgressRepository

    @Binds
    abstract fun bindTransactionRunner(impl: RoomTransactionRunner): TransactionRunner

    @Binds
    abstract fun bindTimeProvider(impl: SystemTimeProvider): TimeProvider

    companion object {
        @Provides
        @Singleton
        fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "ai_path.db").build()

        @Provides
        fun provideProgressDao(db: AppDatabase): ProgressDao = db.progressDao()
    }
}
