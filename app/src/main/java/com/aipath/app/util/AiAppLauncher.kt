package com.aipath.app.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Copies a prompt and opens an AI app or site (BUILD_SPEC.md 7.6). Android opens the
 * official app when it is installed and handles the link, otherwise the browser.
 * M6 adds the Gemini target and the first-prompt badge.
 */
object AiAppLauncher {
    private const val CLIP_LABEL = "AI Path prompt"

    fun copy(context: Context, text: String) {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(CLIP_LABEL, text))
    }

    /** Copies [prompt], then opens [url]. Returns false if nothing can open the link. */
    fun copyAndOpen(context: Context, prompt: String, url: String): Boolean {
        copy(context, prompt)
        return openUrl(context, url)
    }

    fun openUrl(context: Context, url: String): Boolean = try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}

/** Opens the Android share sheet with plain text. */
object ShareText {
    fun share(context: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            // No app can share text; nothing to do.
        }
    }
}
