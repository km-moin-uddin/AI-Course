package com.aipath.app.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PillButtonStyle
import com.aipath.app.ui.components.PlaceholderScreen

/** Route `home` (BUILD_SPEC.md 4.4). M1 placeholder; built in M5. */
@Composable
fun HomeScreen(onContinueLesson: () -> Unit, onOpenSettings: () -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_home), hasFloatingNav = true) {
        PillButton(
            text = stringResource(R.string.action_start_lesson),
            onClick = onContinueLesson,
            style = PillButtonStyle.Dark,
            showArrow = true,
        )
        PillButton(
            text = stringResource(R.string.action_open_settings),
            onClick = onOpenSettings,
            style = PillButtonStyle.Secondary,
        )
    }
}
