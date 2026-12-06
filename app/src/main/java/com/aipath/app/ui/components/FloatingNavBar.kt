package com.aipath.app.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aipath.app.R
import com.aipath.app.ui.theme.AppTheme

/** The four bottom tabs (BUILD_SPEC.md 3.2). */
enum class TopTab(@StringRes val label: Int, @DrawableRes val icon: Int) {
    Home(R.string.nav_home, R.drawable.ic_home),
    Learn(R.string.nav_learn, R.drawable.ic_learn),
    Prompts(R.string.nav_prompts, R.drawable.ic_prompts),
    Progress(R.string.nav_progress, R.drawable.ic_progress),
}

/**
 * Floating pill navigation + AI Mentor FAB, matching docs/design/Nav.dc.html:
 * active tab = filled teal pill with icon + label; others = 48dp grey circles.
 */
@Composable
fun FloatingNavBar(
    selected: TopTab,
    onSelect: (TopTab) -> Unit,
    onMentorClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val navLabel = stringResource(R.string.nav_label)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = AppTheme.shapes.pill,
                    ambientColor = colors.shadow.copy(alpha = 0.12f),
                    spotColor = colors.shadow.copy(alpha = 0.12f),
                )
                .clip(AppTheme.shapes.pill)
                .background(colors.surface)
                .padding(8.dp)
                .semantics { contentDescription = navLabel },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopTab.entries.forEach { tab ->
                NavItem(
                    tab = tab,
                    selected = tab == selected,
                    onClick = { onSelect(tab) },
                )
            }
        }
        MentorFab(onClick = onMentorClick)
    }
}

@Composable
private fun NavItem(tab: TopTab, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val label = stringResource(tab.label)
    val container by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.bg,
        animationSpec = tween(150),
        label = "navItemContainer",
    )
    val baseModifier = Modifier
        .height(48.dp)
        .clip(AppTheme.shapes.pill)
        .background(container)
        .selectable(selected = selected, role = Role.Tab, onClick = onClick)

    if (selected) {
        Row(
            modifier = baseModifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(tab.icon),
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.size(20.dp),
            )
            Text(text = label, style = AppTheme.type.label, color = colors.onPrimary, maxLines = 1)
        }
    } else {
        Box(
            modifier = baseModifier
                .size(48.dp)
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(tab.icon),
                contentDescription = null,
                tint = colors.inkSoft,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** 64dp black circle with the two-colour sparkle; opens AI Mentor. */
@Composable
fun MentorFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val description = stringResource(R.string.cd_mentor)
    Box(
        modifier = modifier
            .size(64.dp)
            .shadow(
                elevation = 14.dp,
                shape = AppTheme.shapes.circle,
                ambientColor = colors.shadow.copy(alpha = 0.22f),
                spotColor = colors.shadow.copy(alpha = 0.22f),
            )
            .clip(AppTheme.shapes.circle)
            .background(colors.ink)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_sparkle),
            contentDescription = null,
            modifier = Modifier.size(26.dp),
        )
    }
}
