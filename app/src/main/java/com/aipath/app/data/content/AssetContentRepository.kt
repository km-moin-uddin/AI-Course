package com.aipath.app.data.content

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.builtins.ListSerializer
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Reads bundled JSON content. Parsed files are cached in memory (assets never change
 * while the app runs). Missing locale files fall back to English (BUILD_SPEC.md 3.4, 6.2).
 */
@Singleton
class AssetContentRepository @Inject constructor(
    private val source: ContentSource,
    private val logger: ContentLogger,
    @Named(IO_DISPATCHER) private val io: CoroutineDispatcher,
) : ContentRepository {

    private val cache = ConcurrentHashMap<String, Any>()

    override fun catalog(): Flow<Catalog> = flow {
        emit(required(ContentPaths.CATALOG, Catalog.serializer()))
    }.flowOn(io)

    override fun config(): Flow<AppConfig> = flow {
        emit(required(ContentPaths.CONFIG, AppConfig.serializer()))
    }.flowOn(io)

    override fun pillars(locale: AppLocale): Flow<List<PillarText>> = flow {
        emit(localizedList(locale, ContentPaths::pillars, ListSerializer(PillarText.serializer())))
    }.flowOn(io)

    override fun tracks(locale: AppLocale): Flow<List<TrackText>> = flow {
        emit(localizedList(locale, ContentPaths::tracks, ListSerializer(TrackText.serializer())))
    }.flowOn(io)

    override fun prompts(locale: AppLocale): Flow<List<PromptItem>> = flow {
        emit(localizedList(locale, ContentPaths::prompts, ListSerializer(PromptItem.serializer())))
    }.flowOn(io)

    override suspend fun lesson(id: String, locale: AppLocale): LessonResult = withContext(io) {
        val requested = ContentPaths.lesson(id, locale)
        val fallback = ContentPaths.lesson(id, AppLocale.FALLBACK)
        val (path, isFallback) = when {
            source.read(requested) != null -> requested to false
            locale != AppLocale.FALLBACK && source.read(fallback) != null -> fallback to true
            else -> {
                logger.error("Lesson '$id' has no file for ${locale.code} or fallback", null)
                return@withContext LessonResult.Missing
            }
        }
        try {
            val lesson = cached(path, Lesson.serializer())
            if (lesson.id != id) {
                logger.error("Lesson file $path has id '${lesson.id}', expected '$id'", null)
                LessonResult.Broken("id mismatch in $path")
            } else {
                LessonResult.Ok(lesson, isFallback)
            }
        } catch (e: Exception) {
            logger.error("Lesson file $path does not parse", e)
            LessonResult.Broken(e.message ?: "parse error in $path")
        }
    }

    /** Language-neutral file that must exist; a problem here is a build/content bug. */
    private fun <T : Any> required(path: String, strategy: DeserializationStrategy<T>): T =
        try {
            cached(path, strategy)
        } catch (e: Exception) {
            logger.error("Required content file $path is missing or broken", e)
            throw e
        }

    /** Loads a per-locale list, falling back to English; returns empty if both are unusable. */
    private fun <T : Any> localizedList(
        locale: AppLocale,
        pathFor: (AppLocale) -> String,
        strategy: DeserializationStrategy<List<T>>,
    ): List<T> {
        for (candidate in listOf(locale, AppLocale.FALLBACK).distinct()) {
            val path = pathFor(candidate)
            if (source.read(path) == null) continue
            try {
                return cached(path, strategy)
            } catch (e: Exception) {
                logger.error("Content file $path does not parse", e)
            }
        }
        logger.error("No usable ${pathFor(locale)} (or fallback)", null)
        return emptyList()
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : Any> cached(path: String, strategy: DeserializationStrategy<T>): T {
        cache[path]?.let { return it as T }
        val text = source.read(path) ?: throw NoSuchElementException("Missing content file: $path")
        val parsed = ContentJson.lenient.decodeFromString(strategy, text)
        cache[path] = parsed
        return parsed
    }

    companion object {
        const val IO_DISPATCHER = "io"
    }
}
