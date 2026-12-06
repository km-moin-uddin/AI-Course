package com.aipath.app.ui.components

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aipath.app.ui.theme.AppTheme

/** Snackbar host styled with app tokens (ink pill-ish card, white text). */
@Composable
fun AppSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        Snackbar(
            snackbarData = data,
            shape = AppTheme.shapes.card,
            containerColor = AppTheme.colors.ink,
            contentColor = AppTheme.colors.onPrimary,
        )
    }
}
