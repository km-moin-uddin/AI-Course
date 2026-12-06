package com.aipath.app.util

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import com.aipath.app.R
import com.aipath.app.data.content.AppLocale

/**
 * Per-app language (BUILD_SPEC.md section 9). Android stores the choice itself
 * (API 33+ natively, older versions via AppCompat's autoStoreLocales).
 */
object AppLanguage {
    /** Switches the whole app; the activity is recreated with the new resources. */
    fun set(locale: AppLocale) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(locale.code))
    }
}

/** The language the UI resources resolved to; content follows the same language. */
@Composable
fun currentAppLocale(): AppLocale = AppLocale.fromCode(stringResource(R.string.font_locale))

/** Formats a number with Bangla digits when the UI is in Bangla. */
@Composable
fun localizedNumber(value: Int): String =
    BanglaNumbers.formatFor(value, isBangla = currentAppLocale() == AppLocale.BN)
