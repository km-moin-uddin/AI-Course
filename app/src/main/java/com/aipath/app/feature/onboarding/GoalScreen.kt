package com.aipath.app.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PlaceholderScreen

/** Route `onboarding/goal` (BUILD_SPEC.md 4.2). M1 placeholder; built in M3. */
@Composable
fun GoalScreen(onBack: () -> Unit, onContinue: () -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_goal), onBack = onBack) {
        PillButton(text = stringResource(R.string.action_continue), onClick = onContinue, showArrow = true)
    }
}
