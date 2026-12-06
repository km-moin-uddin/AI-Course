package com.aipath.app.data.content

import kotlinx.serialization.json.Json

/** Reads raw content files by path relative to the `content/` folder, e.g. `bn/prompts.json`. */
fun interface ContentSource {
    /** Returns the file text, or null when the file does not exist. */
    fun read(path: String): String?
}

/** File paths inside the content folder (BUILD_SPEC.md 6.2). */
object ContentPaths {
    const val CATALOG = "catalog.json"
    const val CONFIG = "config.json"
    fun pillars(locale: AppLocale) = "${locale.code}/pillars.json"
    fun tracks(locale: AppLocale) = "${locale.code}/tracks.json"
    fun prompts(locale: AppLocale) = "${locale.code}/prompts.json"
    fun lesson(id: String, locale: AppLocale) = "${locale.code}/lessons/$id.json"
}

object ContentJson {
    /** Used by the app: tolerates new fields added by later content versions. */
    val lenient = Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    /** Used by the validator: an unknown key is most likely a typo. */
    val strict = Json {
        ignoreUnknownKeys = false
    }
}

/** Logs content problems without tying the data layer to android.util.Log. */
fun interface ContentLogger {
    fun error(message: String, cause: Throwable?)
}
