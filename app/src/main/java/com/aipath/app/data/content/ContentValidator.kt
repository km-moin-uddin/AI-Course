package com.aipath.app.data.content

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.builtins.ListSerializer

/**
 * Checks bundled content (BUILD_SPEC.md 6.5). Errors fail the build (via the unit test);
 * warnings are printed only. Runs on plain JVM so CI can use it without a device.
 */
class ContentValidator(private val source: ContentSource) {

    data class Report(val errors: List<String>, val warnings: List<String>) {
        val isValid: Boolean get() = errors.isEmpty()
    }

    private val errors = mutableListOf<String>()
    private val warnings = mutableListOf<String>()

    fun validate(): Report {
        errors.clear()
        warnings.clear()

        parse(ContentPaths.CONFIG, AppConfig.serializer())
        val catalog = parse(ContentPaths.CATALOG, Catalog.serializer())
            ?: return Report(errors.toList(), warnings.toList())

        checkCatalog(catalog)
        val lessonIds = catalog.lessonIds()

        for (locale in AppLocale.entries) {
            checkTexts(catalog, locale)
            for (id in lessonIds) {
                val path = ContentPaths.lesson(id, locale)
                if (source.read(path) == null) {
                    if (locale == AppLocale.FALLBACK) {
                        errors += "$path: lesson in catalog.json has no ${locale.code} file"
                    } else {
                        warnings += "$path: missing, app will show the ${AppLocale.FALLBACK.code} version"
                    }
                    continue
                }
                parse(path, Lesson.serializer())?.let { checkLesson(path, id, it, lessonIds.toSet()) }
            }
        }
        checkPrompts()
        return Report(errors.toList(), warnings.toList())
    }

    private fun checkCatalog(catalog: Catalog) {
        val trackIds = catalog.tracks.map { it.id }
        duplicates(trackIds).forEach { errors += "catalog.json: duplicate track id '$it'" }
        duplicates(catalog.lessonIds()).forEach { errors += "catalog.json: duplicate lesson id '$it'" }
        duplicates(catalog.pillars.map { it.id }).forEach { errors += "catalog.json: duplicate pillar id '$it'" }

        val pillarIds = catalog.pillars.map { it.id }.toSet()
        for (pillar in catalog.pillars) {
            for (trackId in pillar.tracks) {
                val track = catalog.track(trackId)
                if (track == null) {
                    errors += "catalog.json: pillar '${pillar.id}' lists unknown track '$trackId'"
                } else if (track.pillar != pillar.id) {
                    errors += "catalog.json: track '$trackId' is listed under '${pillar.id}' but says pillar '${track.pillar}'"
                }
            }
        }
        for (track in catalog.tracks) {
            if (track.pillar !in pillarIds) errors += "catalog.json: track '${track.id}' has unknown pillar '${track.pillar}'"
            if (track.lessons.isEmpty()) errors += "catalog.json: track '${track.id}' has no lessons"
            (track.interests - InterestIds.all.toSet()).forEach {
                errors += "catalog.json: track '${track.id}' has unknown interest '$it'"
            }
            track.lessons.filter { it.minutes <= 0 }.forEach {
                errors += "catalog.json: lesson '${it.id}' has minutes ${it.minutes}"
            }
        }
    }

    private fun checkTexts(catalog: Catalog, locale: AppLocale) {
        val pillars = parse(ContentPaths.pillars(locale), ListSerializer(PillarText.serializer()))
        val tracks = parse(ContentPaths.tracks(locale), ListSerializer(TrackText.serializer()))
        pillars?.let { list ->
            val missing = catalog.pillars.map { it.id } - list.map { it.id }.toSet()
            missing.forEach { errors += "${ContentPaths.pillars(locale)}: no text for pillar '$it'" }
        }
        tracks?.let { list ->
            val missing = catalog.tracks.map { it.id } - list.map { it.id }.toSet()
            missing.forEach { errors += "${ContentPaths.tracks(locale)}: no text for track '$it'" }
        }
    }

    private fun checkLesson(path: String, expectedId: String, lesson: Lesson, allIds: Set<String>) {
        if (lesson.id != expectedId) errors += "$path: id is '${lesson.id}', file name says '$expectedId'"
        if (lesson.title.isBlank()) errors += "$path: title is empty"
        if (lesson.steps.isEmpty()) errors += "$path: needs at least one step"
        if (lesson.quiz.isEmpty()) errors += "$path: needs at least one quiz question"

        lesson.promptStep?.let { step ->
            if (step !in lesson.steps.indices) {
                errors += "$path: promptStep $step is out of range (0..${lesson.steps.lastIndex})"
            }
            if (lesson.prompt.isNullOrBlank()) errors += "$path: promptStep is set but prompt is empty"
        }
        lesson.quiz.forEachIndexed { i, q ->
            if (q.options.size < 2) errors += "$path: quiz[$i] has fewer than 2 options"
            if (q.answer !in q.options.indices) errors += "$path: quiz[$i].answer ${q.answer} is out of range"
        }
        lesson.freePath?.tools?.forEachIndexed { i, tool ->
            if (tool.kind !in FreeToolKinds.all) errors += "$path: freePath.tools[$i].kind '${tool.kind}' is unknown"
        }
        lesson.nextLessonId?.let { next ->
            if (next !in allIds) errors += "$path: nextLessonId '$next' is not in catalog.json"
        }
        if (!lesson.isDraft) {
            if (lesson.honesty.isEmpty()) errors += "$path: a finished lesson must end with honesty notes"
            if (lesson.example != null && !lesson.example.isIllustrative) {
                warnings += "$path: example is marked as real (isIllustrative=false); make sure it is"
            }
        }
    }

    private fun checkPrompts() {
        val idsByLocale = AppLocale.entries.associateWith { locale ->
            val list = parse(ContentPaths.prompts(locale), ListSerializer(PromptItem.serializer()))
            list?.let { prompts ->
                duplicates(prompts.map { it.id }).forEach {
                    errors += "${ContentPaths.prompts(locale)}: duplicate prompt id '$it'"
                }
                prompts.filter { it.category !in setOf("earn", "study", "pro", "daily") }.forEach {
                    errors += "${ContentPaths.prompts(locale)}: prompt '${it.id}' has unknown category '${it.category}'"
                }
                prompts.map { it.id }.toSet()
            }
        }
        val fallbackIds = idsByLocale[AppLocale.FALLBACK] ?: return
        for ((locale, ids) in idsByLocale) {
            if (ids == null || locale == AppLocale.FALLBACK) continue
            if (ids != fallbackIds) {
                warnings += "${ContentPaths.prompts(locale)}: ids differ from ${AppLocale.FALLBACK.code} " +
                    "(only here: ${ids - fallbackIds}, only in ${AppLocale.FALLBACK.code}: ${fallbackIds - ids})"
            }
        }
    }

    /** Strict parse: unknown keys and missing required fields are errors. */
    private fun <T> parse(path: String, strategy: DeserializationStrategy<T>): T? {
        val text = source.read(path)
        if (text == null) {
            errors += "$path: file is missing"
            return null
        }
        return try {
            ContentJson.strict.decodeFromString(strategy, text)
        } catch (e: Exception) {
            errors += "$path: does not parse: ${e.message?.lineSequence()?.firstOrNull()}"
            null
        }
    }

    private fun duplicates(ids: List<String>): Set<String> =
        ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
}
