package com.aipath.app.data.content

import android.content.Context
import android.util.Log
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ContentModule {

    @Binds
    abstract fun bindContentRepository(impl: AssetContentRepository): ContentRepository

    companion object {
        @Provides
        @Singleton
        fun provideContentSource(@ApplicationContext context: Context): ContentSource =
            AssetContentSource(context.assets)

        @Provides
        fun provideContentLogger(): ContentLogger = ContentLogger { message, cause ->
            Log.e("AiPathContent", message, cause)
        }

        @Provides
        @Named(AssetContentRepository.IO_DISPATCHER)
        fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
    }
}
