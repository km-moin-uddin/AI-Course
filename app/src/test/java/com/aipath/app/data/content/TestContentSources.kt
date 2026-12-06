package com.aipath.app.data.content

import java.io.File

/** Reads the real bundled content from disk (unit tests run with the `app/` module as working dir). */
class FileContentSource(private val root: File = File("src/main/assets/content")) : ContentSource {
    init {
        require(root.isDirectory) { "Content folder not found: ${root.absolutePath}" }
    }

    override fun read(path: String): String? =
        File(root, path).takeIf { it.isFile }?.readText(Charsets.UTF_8)
}

/** In-memory content for edge-case tests; can wrap a real source and override files. */
class MapContentSource(
    private val files: Map<String, String?>,
    private val base: ContentSource? = null,
) : ContentSource {
    override fun read(path: String): String? =
        if (path in files) files[path] else base?.read(path)
}

class RecordingLogger : ContentLogger {
    val messages = mutableListOf<String>()
    override fun error(message: String, cause: Throwable?) {
        messages += message
    }
}
