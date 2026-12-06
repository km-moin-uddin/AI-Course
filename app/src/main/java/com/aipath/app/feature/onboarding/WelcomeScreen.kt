package com.aipath.app.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PlaceholderScreen

/** Route `welcome` (BUILD_SPEC.md 4.1). M1 placeholder; built in M3. */
@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_welcome)) {
        PillButton(text = stringResource(R.string.action_start), onClick = onStart, showArrow = true)
    }
}
