package com.aipath.app.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PillButtonStyle
import com.aipath.app.ui.components.PlaceholderScreen

/** Route `settings` (BUILD_SPEC.md 4.13). M1 placeholder; built in M7. */
@Composable
fun SettingsScreen(onBack: () -> Unit, onOpenPremium: () -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_settings), onBack = onBack) {
        PillButton(
            text = stringResource(R.string.action_open_premium),
            onClick = onOpenPremium,
            style = PillButtonStyle.Secondary,
        )
    }
}
