package com.aipath.app.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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

private val ItemSize = 48.dp
private val ItemGap = 6.dp

/** Widest the active pill gets, so it stays the same size on every tab. */
private val MaxActiveWidth = 124.dp

/** Smooth, no-bounce spring used for the pill width and press feedback. */
private fun <T> navSpring() = spring<T>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)

/**
 * Floating pill navigation + AI Mentor FAB (docs/design/Nav.dc.html). The active tab is a
 * teal pill of fixed width; switching tabs animates the width and fades the label, and the
 * shape stays fully rounded the whole time.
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
        BoxWithConstraints(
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
        ) {
            val others = TopTab.entries.size - 1
            val activeWidth = (maxWidth - ItemSize * others - ItemGap * others)
                .coerceIn(ItemSize, MaxActiveWidth)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopTab.entries.forEach { tab ->
                    NavItem(
                        tab = tab,
                        selected = tab == selected,
                        activeWidth = activeWidth,
                        onClick = { onSelect(tab) },
                    )
                }
            }
        }
        MentorFab(onClick = onMentorClick)
    }
}

@Composable
private fun NavItem(tab: TopTab, selected: Boolean, activeWidth: Dp, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val label = stringResource(tab.label)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val width by animateDpAsState(
        targetValue = if (selected) activeWidth else ItemSize,
        animationSpec = navSpring(),
        label = "navItemWidth",
    )
    val container by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.bg,
        animationSpec = tween(220),
        label = "navItemContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else colors.inkSoft,
        animationSpec = tween(220),
        label = "navItemContent",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = navSpring(),
        label = "navItemPress",
    )

    Box(
        modifier = Modifier
            .width(width)
            .height(ItemSize)
            .scale(scale)
            // Height is fixed at 48dp, so a 50% corner keeps the item round at every width.
            .clip(AppTheme.shapes.pill)
            .background(container)
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(tab.icon),
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(20.dp),
            )
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(tween(200, delayMillis = 60)) + expandHorizontally(navSpring()),
                exit = fadeOut(tween(120)) + shrinkHorizontally(navSpring()),
            ) {
                Row {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = AppTheme.type.label,
                        color = content,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 2.dp),
                    )
                }
            }
        }
    }
}

/** 56dp black circle with the two-colour sparkle; opens AI Mentor. Shrinks a little when pressed. */
@Composable
fun MentorFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val description = stringResource(R.string.cd_mentor)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = navSpring(),
        label = "mentorPress",
    )
    val iconRotation by animateFloatAsState(
        targetValue = if (pressed) 20f else 0f,
        animationSpec = navSpring(),
        label = "mentorIconTurn",
    )
    Box(
        modifier = modifier
            .size(56.dp)
            .scale(scale)
            .shadow(
                elevation = 12.dp,
                shape = AppTheme.shapes.circle,
                ambientColor = colors.shadow.copy(alpha = 0.22f),
                spotColor = colors.shadow.copy(alpha = 0.22f),
            )
            .clip(AppTheme.shapes.circle)
            .background(colors.ink)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_sparkle),
            contentDescription = null,
            modifier = Modifier
                .size(22.dp)
                .rotate(iconRotation),
        )
    }
}
