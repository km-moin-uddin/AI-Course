package com.aipath.app.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PlaceholderScreen

/** Route `onboarding/interests` (BUILD_SPEC.md 4.3). M1 placeholder; built in M3. */
@Composable
fun InterestsScreen(onBack: () -> Unit, onFinish: () -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_interests), onBack = onBack) {
        PillButton(text = stringResource(R.string.action_build_path), onClick = onFinish)
    }
}
