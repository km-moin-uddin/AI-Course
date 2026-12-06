package com.aipath.app.feature.premium

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PlaceholderScreen

/** Route `premium` (BUILD_SPEC.md 4.12). M1 placeholder; M7 turns it into a coming-soon sheet. */
@Composable
fun PremiumScreen(onBack: () -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_premium), onBack = onBack)
}
