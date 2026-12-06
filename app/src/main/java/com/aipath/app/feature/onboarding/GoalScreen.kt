package com.aipath.app.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.R
import com.aipath.app.ui.components.CheckCircle
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.SelectableCard
import com.aipath.app.ui.components.StepHeader
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.ui.theme.pillarInk
import com.aipath.app.ui.theme.pillarTint
import com.aipath.app.util.currentAppLocale
import com.aipath.app.util.localizedNumber

/** Route `onboarding/goal` (BUILD_SPEC.md 4.2, docs/design/Goal.dc.html). */
@Composable
fun GoalScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit,
    viewModel: GoalViewModel = hiltViewModel(),
) {
    val locale = currentAppLocale()
    LaunchedEffect(locale) { viewModel.setLocale(locale) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    OnboardingScaffold(
        progress = 0.5f,
        stepLabel = stringResource(R.string.step_of, localizedNumber(1), localizedNumber(2)),
        onBack = onBack,
        cta = {
            PillButton(
                text = stringResource(R.string.action_continue),
                onClick = { viewModel.confirm(onSaved = onContinue) },
                showArrow = true,
                large = true,
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.goal_title),
                style = AppTheme.type.display,
                color = AppTheme.colors.ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.goal_body),
                style = AppTheme.type.body,
                color = AppTheme.colors.muted,
            )
        }
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.options.forEach { option ->
                GoalCard(
                    option = option,
                    selected = option.pillarId == state.selected,
                    onClick = { viewModel.select(option.pillarId) },
                )
            }
        }
    }
}

@Composable
private fun GoalCard(option: GoalOption, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    SelectableCard(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(AppTheme.shapes.circle)
                .background(colors.pillarTint(option.pillarId)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(pillarIcon(option.pillarId)),
                contentDescription = null,
                tint = colors.pillarInk(option.pillarId),
                modifier = Modifier.size(24.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = option.title, style = AppTheme.type.title, color = colors.ink)
            Text(
                text = option.subtitle,
                style = AppTheme.type.caption.copy(fontSize = 13.sp),
                color = colors.muted,
            )
        }
        CheckCircle(checked = selected)
    }
}

/** Outline icon for a pillar id. */
fun pillarIcon(pillarId: String): Int = when (pillarId) {
    "earn" -> R.drawable.ic_pillar_earn
    "study" -> R.drawable.ic_learn
    "pro" -> R.drawable.ic_pillar_pro
    else -> R.drawable.ic_home
}

/**
 * Shared layout for the two onboarding steps: header, scrollable body, CTA pinned at the
 * bottom. Scrolls so nothing is clipped at 200% font size.
 */
@Composable
internal fun OnboardingScaffold(
    progress: Float,
    stepLabel: String,
    onBack: () -> Unit,
    cta: @Composable () -> Unit,
    body: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.bg)
            .safeDrawingPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
    ) {
        StepHeader(progress = progress, stepLabel = stepLabel, onBack = onBack)
        Spacer(Modifier.height(22.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            body()
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(12.dp))
        cta()
    }
}
