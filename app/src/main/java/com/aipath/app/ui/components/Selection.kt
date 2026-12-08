package com.aipath.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aipath.app.R
import com.aipath.app.ui.theme.AppTheme

private const val SELECT_ANIM_MS = 150

/** Thin rounded progress bar (8dp track in `divider`, fill in `primary`). */
@Composable
fun ProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    trackColor: Color = AppTheme.colors.divider,
    fillColor: Color = AppTheme.colors.primary,
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(AppTheme.shapes.pill)
            .background(trackColor),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .clip(AppTheme.shapes.pill)
                .background(fillColor),
        )
    }
}

/** Small black pill with white text, e.g. "১/২". */
@Composable
fun StepPill(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
        color = AppTheme.colors.onPrimary,
        modifier = modifier
            .clip(AppTheme.shapes.pill)
            .background(AppTheme.colors.ink)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

/** Onboarding header: back circle, progress bar, step pill (docs/design/Goal.dc.html). */
@Composable
fun StepHeader(
    progress: Float,
    stepLabel: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleIconButton(
            icon = R.drawable.ic_arrow_back,
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBack,
        )
        ProgressBar(progress = progress, modifier = Modifier.weight(1f))
        StepPill(text = stepLabel)
    }
}

/**
 * White card with a 2dp border that turns teal when selected (radio behaviour).
 * Use inside a [selectableGroup] parent.
 */
@Composable
fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = AppTheme.shapes.card,
    contentPadding: Dp = 14.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = AppTheme.colors
    val border by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.surface,
        animationSpec = tween(SELECT_ANIM_MS),
        label = "selectableCardBorder",
    )
    Row(
        modifier = modifier
            .clip(shape)
            .background(colors.surface)
            .border(2.dp, border, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** 26dp check circle: grey ring when off, filled teal with a white check when on. */
@Composable
fun CheckCircle(checked: Boolean, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val ring by animateColorAsState(
        targetValue = if (checked) colors.primary else colors.outlineStrong,
        animationSpec = tween(SELECT_ANIM_MS),
        label = "checkRing",
    )
    val fill by animateColorAsState(
        targetValue = if (checked) colors.primary else colors.surface,
        animationSpec = tween(SELECT_ANIM_MS),
        label = "checkFill",
    )
    Box(
        modifier = modifier
            .size(26.dp)
            .clip(AppTheme.shapes.circle)
            .background(fill)
            .border(2.dp, ring, AppTheme.shapes.circle),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

/** 44dp multi-select pill chip: ink fill when selected (docs/design/Interests.dc.html). */
@Composable
fun ChoiceChip(
    text: String,
    selected: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val container by animateColorAsState(
        targetValue = if (selected) colors.ink else colors.surface,
        animationSpec = tween(SELECT_ANIM_MS),
        label = "chipContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else colors.ink,
        animationSpec = tween(SELECT_ANIM_MS),
        label = "chipContent",
    )
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(AppTheme.shapes.pill)
            .background(container)
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = onToggle)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = AppTheme.type.label, color = content)
    }
}

/** Two-or-more option segmented pill (language toggle on Welcome). */
@Composable
fun SegmentedToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    groupDescription: String? = null,
    /** Full-width variant: segments share the width equally (free/paid toggle on the Lesson). */
    fillWidth: Boolean = false,
    selectedContainer: Color = AppTheme.colors.ink,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .clip(AppTheme.shapes.pill)
            .background(colors.surface)
            .padding(if (fillWidth) 5.dp else 3.dp)
            .selectableGroup()
            .then(
                if (groupDescription != null) {
                    Modifier.semantics { contentDescription = groupDescription }
                } else {
                    Modifier
                },
            ),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val container by animateColorAsState(
                targetValue = if (selected) selectedContainer else colors.surface,
                animationSpec = tween(SELECT_ANIM_MS),
                label = "segment$index",
            )
            Box(
                modifier = Modifier
                    .then(if (fillWidth) Modifier.weight(1f) else Modifier)
                    .defaultMinSize(minHeight = if (fillWidth) 42.dp else 40.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(container)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = 13.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = if (fillWidth) AppTheme.type.label.copy(fontWeight = FontWeight.Bold) else AppTheme.type.label,
                    color = if (selected) colors.onPrimary else colors.inkSoft,
                )
            }
        }
    }
}
