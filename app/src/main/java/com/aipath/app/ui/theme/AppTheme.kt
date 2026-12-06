package com.aipath.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.aipath.app.R

/**
 * App theme. The font family follows the language the resources resolved to
 * (`font_locale` in strings.xml), so Bangla UI always uses bundled Hind Siliguri.
 */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val isBangla = stringResource(R.string.font_locale) == "bn"
    val colors = LightAppColors
    val typography = remember(isBangla) { appTypography(isBangla) }

    val colorScheme = lightColorScheme(
        primary = colors.primary,
        onPrimary = colors.onPrimary,
        background = colors.bg,
        onBackground = colors.ink,
        surface = colors.surface,
        onSurface = colors.ink,
        surfaceVariant = colors.surfaceMuted,
        onSurfaceVariant = colors.inkSoft,
        outline = colors.divider,
        error = colors.error,
    )
    val materialTypography = Typography(
        displaySmall = typography.display,
        headlineMedium = typography.h1,
        titleLarge = typography.h2,
        titleMedium = typography.title,
        bodyLarge = typography.body,
        bodyMedium = typography.body,
        labelLarge = typography.label,
        labelMedium = typography.caption,
        labelSmall = typography.micro,
    )

    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalAppTypography provides typography,
        LocalAppShapes provides AppShapes(),
        LocalAppSpacing provides AppSpacing(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = materialTypography,
            content = content,
        )
    }
}

/** Accessors for the app tokens: `AppTheme.colors.primary`, `AppTheme.type.h1`, … */
object AppTheme {
    val colors: AppColors
        @Composable @ReadOnlyComposable get() = LocalAppColors.current
    val type: AppTypography
        @Composable @ReadOnlyComposable get() = LocalAppTypography.current
    val shapes: AppShapes
        @Composable @ReadOnlyComposable get() = LocalAppShapes.current
    val spacing: AppSpacing
        @Composable @ReadOnlyComposable get() = LocalAppSpacing.current
}
