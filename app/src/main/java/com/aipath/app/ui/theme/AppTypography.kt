package com.aipath.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.aipath.app.R

/** Bundled fonts (SIL OFL). Hind Siliguri has no 800 weight; ExtraBold falls back to Bold. */
val HindSiliguri = FontFamily(
    Font(R.font.hind_siliguri_regular, FontWeight.Normal),
    Font(R.font.hind_siliguri_medium, FontWeight.Medium),
    Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold),
)

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
)

/** Type scale from BUILD_SPEC.md section 5.2. */
@Immutable
data class AppTypography(
    val display: TextStyle,
    val h1: TextStyle,
    val h2: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val label: TextStyle,
    val caption: TextStyle,
    val micro: TextStyle,
)

/**
 * Builds the type scale for one font family. Bangla text needs line height ≥ 1.5×
 * (BUILD_SPEC.md section 9), so [minLineHeight] raises tighter styles when [isBangla].
 */
fun appTypography(isBangla: Boolean): AppTypography {
    val family = if (isBangla) HindSiliguri else PlusJakartaSans
    val minLineHeight = if (isBangla) 1.5f else 0f

    fun style(size: Int, weight: FontWeight, lineHeight: Float? = null): TextStyle {
        val lh: TextUnit = when {
            lineHeight != null -> maxOf(lineHeight, minLineHeight).em
            isBangla -> minLineHeight.em
            else -> TextUnit.Unspecified
        }
        return TextStyle(
            fontFamily = family,
            fontSize = size.sp,
            fontWeight = weight,
            lineHeight = lh,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )
    }

    return AppTypography(
        display = style(28, FontWeight.ExtraBold, 1.3f),
        h1 = style(25, FontWeight.ExtraBold, 1.35f),
        h2 = style(18, FontWeight.ExtraBold, 1.4f),
        title = style(16, FontWeight.Bold),
        body = style(15, FontWeight.Normal, 1.6f),
        label = style(14, FontWeight.SemiBold),
        caption = style(12, FontWeight.Medium),
        micro = style(11, FontWeight.SemiBold),
    )
}

val LocalAppTypography = staticCompositionLocalOf { appTypography(isBangla = true) }
