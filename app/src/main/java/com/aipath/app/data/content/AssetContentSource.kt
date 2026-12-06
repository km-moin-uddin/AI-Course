package com.aipath.app.data.content

import android.content.res.AssetManager
import java.io.FileNotFoundException

/** Reads files from `app/src/main/assets/content/`. */
class AssetContentSource(private val assets: AssetManager) : ContentSource {
    override fun read(path: String): String? =
        try {
            assets.open("$ROOT/$path").bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (e: FileNotFoundException) {
            null
        }

    private companion object {
        const val ROOT = "content"
    }
}
