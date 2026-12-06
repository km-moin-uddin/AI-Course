package com.aipath.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shapes and spacing from BUILD_SPEC.md section 5.3. */
@Immutable
data class AppShapes(
    val pill: Shape = RoundedCornerShape(percent = 50),
    val circle: Shape = CircleShape,
    val card: Shape = RoundedCornerShape(24.dp),
    val hero: Shape = RoundedCornerShape(28.dp),
    val heroLarge: Shape = RoundedCornerShape(32.dp),
)

@Immutable
data class AppSpacing(
    val screenPadding: Dp = 20.dp,
    val screenPaddingTight: Dp = 16.dp,
    val sectionGap: Dp = 20.dp,
    val listGap: Dp = 10.dp,
    /** Bottom padding for tab screens so the floating nav never covers content. */
    val navClearance: Dp = 104.dp,
    val iconButton: Dp = 48.dp,
    val buttonHeight: Dp = 52.dp,
)

val LocalAppShapes = staticCompositionLocalOf { AppShapes() }
val LocalAppSpacing = staticCompositionLocalOf { AppSpacing() }
