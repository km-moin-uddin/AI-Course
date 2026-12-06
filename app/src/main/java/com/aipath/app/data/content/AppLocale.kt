package com.aipath.app.data.content

/**
 * Content languages. Adding one later (hi, ms, id) = a new entry here plus a content folder
 * and `values-xx/strings.xml` (BUILD_SPEC.md 6.2).
 */
enum class AppLocale(val code: String) {
    BN("bn"),
    EN("en");

    companion object {
        /** Language used when a file is missing in the requested locale. */
        val FALLBACK = EN

        fun fromCode(code: String?): AppLocale =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BN
    }
}
