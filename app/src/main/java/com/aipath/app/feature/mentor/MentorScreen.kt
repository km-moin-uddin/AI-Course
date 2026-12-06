package com.aipath.app.feature.mentor

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PlaceholderScreen

/** Route `mentor` (BUILD_SPEC.md 4.10). M1 placeholder; M7 turns it into a coming-soon sheet. */
@Composable
fun MentorScreen(onBack: () -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_mentor), onBack = onBack)
}
