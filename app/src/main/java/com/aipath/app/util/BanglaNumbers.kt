package com.aipath.app.util

/**
 * Maps ASCII digits to Bangla digits (০–৯) explicitly, without relying on device locale
 * data (BUILD_SPEC.md section 9). Non-digit characters are kept as they are.
 */
object BanglaNumbers {
    private const val BANGLA_ZERO = '০' // U+09E6

    fun format(value: Int): String = toBanglaDigits(value.toString())

    fun format(value: Long): String = toBanglaDigits(value.toString())

    fun toBanglaDigits(text: String): String = buildString(text.length) {
        for (c in text) {
            append(if (c in '0'..'9') BANGLA_ZERO + (c - '0') else c)
        }
    }

    /** Formats for the current UI language: Bangla digits when [isBangla], ASCII otherwise. */
    fun formatFor(value: Int, isBangla: Boolean): String =
        if (isBangla) format(value) else value.toString()
}
