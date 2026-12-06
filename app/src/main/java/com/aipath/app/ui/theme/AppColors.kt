package com.aipath.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Colour tokens from BUILD_SPEC.md section 5.1. Screens read colours only from here
 * (via [AppTheme.colors]), so a dark palette can be swapped in later.
 */
@Immutable
data class AppColors(
    val bg: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val ink: Color,
    val inkSoft: Color,
    val muted: Color,
    val divider: Color,
    /** Unselected radio/check ring (Goal cards). */
    val outlineStrong: Color,
    /** Inactive page dot. */
    val dotInactive: Color,
    val primary: Color,
    val primaryDark: Color,
    val onPrimary: Color,
    val earnTint: Color,
    val earnInk: Color,
    val studyTint: Color,
    val studyInk: Color,
    val proTint: Color,
    val proInk: Color,
    val dailyTint: Color,
    val dailyInk: Color,
    val streakTint: Color,
    val streakInk: Color,
    val flame: Color,
    val error: Color,
    val errorTint: Color,
    val promptCard: Color,
    val onPromptCard: Color,
    val promptLabel: Color,
    /** Body text on the mint (earn) tint, e.g. correct-answer feedback. */
    val earnBody: Color,
    /** Label and body text on the lilac (study) tint: quiz card, stat tile. */
    val studyStrong: Color,
    val studyBody: Color,
    /** Title / body on warm tints: Pro tip card, wrong-answer feedback. */
    val warmTitle: Color,
    val warmBody: Color,
    /** Streak stat value on the amber tint. */
    val streakStrong: Color,
    /** Lock icon on locked lesson rows. */
    val lockedIcon: Color,
    /** Outline button on the dark prompt card. */
    val promptOutline: Color,
    /** Shadow colour for the floating nav and FAB (ink at full alpha; alpha applied at use). */
    val shadow: Color,
)

val LightAppColors = AppColors(
    bg = Color(0xFFF3F4F1),
    surface = Color(0xFFFFFFFF),
    surfaceMuted = Color(0xFFECEBE6),
    ink = Color(0xFF14161A),
    inkSoft = Color(0xFF45484E),
    muted = Color(0xFF5B5F66),
    divider = Color(0xFFE1DFD8),
    outlineStrong = Color(0xFFB9B6AE),
    dotInactive = Color(0xFFD5D3CC),
    primary = Color(0xFF0F766E),
    primaryDark = Color(0xFF0B4F4A),
    onPrimary = Color(0xFFFFFFFF),
    earnTint = Color(0xFFDDF1EC),
    earnInk = Color(0xFF0F766E),
    studyTint = Color(0xFFE9E4FA),
    studyInk = Color(0xFF5B45C2),
    proTint = Color(0xFFFCE7DA),
    proInk = Color(0xFFB4501F),
    dailyTint = Color(0xFFDCEBFA),
    dailyInk = Color(0xFF1D5FA8),
    streakTint = Color(0xFFFEF0D7),
    streakInk = Color(0xFFB45309),
    flame = Color(0xFFF59E0B),
    error = Color(0xFFC2410C),
    errorTint = Color(0xFFFCE7DA),
    promptCard = Color(0xFF14161A),
    onPromptCard = Color(0xFFF2F1EC),
    promptLabel = Color(0xFF9FD4CD),
    earnBody = Color(0xFF134E4A),
    studyStrong = Color(0xFF4A3699),
    studyBody = Color(0xFF3F3A55),
    warmTitle = Color(0xFF7C2D12),
    warmBody = Color(0xFF78350F),
    streakStrong = Color(0xFF92400E),
    lockedIcon = Color(0xFF6F6C65),
    promptOutline = Color(0xFF3A3C42),
    shadow = Color(0xFF14161A),
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

/** Pillar tint (background) for a pillar id from catalog.json. */
fun AppColors.pillarTint(pillarId: String): Color = when (pillarId) {
    "earn" -> earnTint
    "study" -> studyTint
    "pro" -> proTint
    "daily" -> dailyTint
    else -> surfaceMuted
}

/** Pillar ink (icon/text) for a pillar id from catalog.json. */
fun AppColors.pillarInk(pillarId: String): Color = when (pillarId) {
    "earn" -> earnInk
    "study" -> studyInk
    "pro" -> proInk
    "daily" -> dailyInk
    else -> inkSoft
}

/** Strong text on a pillar tint (labels, counts). */
fun AppColors.pillarStrong(pillarId: String): Color = when (pillarId) {
    "earn" -> primaryDark
    "study" -> studyStrong
    "pro" -> warmTitle
    "daily" -> dailyInk
    else -> ink
}

/** Body text on a pillar tint. */
fun AppColors.pillarBody(pillarId: String): Color = when (pillarId) {
    "earn" -> earnBody
    "study" -> studyBody
    "pro" -> warmBody
    else -> inkSoft
}
