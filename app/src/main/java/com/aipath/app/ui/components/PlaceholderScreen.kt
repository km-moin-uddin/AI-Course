package com.aipath.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aipath.app.R
import com.aipath.app.ui.theme.AppTheme

/**
 * M1 stand-in for every route: title, a "built later" note and the buttons needed to
 * tap through the app. Replaced screen by screen in M3–M7.
 */
@Composable
fun PlaceholderScreen(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    hasFloatingNav: Boolean = false,
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    val spacing = AppTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.colors.bg)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenPadding)
            .padding(top = 12.dp, bottom = if (hasFloatingNav) spacing.navClearance else 20.dp),
        verticalArrangement = Arrangement.spacedBy(spacing.listGap),
    ) {
        if (onBack != null) {
            CircleIconButton(
                icon = R.drawable.ic_arrow_back,
                contentDescription = stringResource(R.string.cd_back),
                onClick = onBack,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = AppTheme.type.h1,
            color = AppTheme.colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.placeholder_note),
            style = AppTheme.type.body,
            color = AppTheme.colors.muted,
        )
        Spacer(Modifier.height(spacing.sectionGap))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.listGap),
            content = actions,
        )
    }
}
