package com.aipath.app.feature.done

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.R
import com.aipath.app.data.content.AppLocale
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PillButtonStyle
import com.aipath.app.ui.components.StatTile
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.util.BanglaNumbers
import com.aipath.app.util.ShareText
import com.aipath.app.util.currentAppLocale

/** Route `lessonDone/{lessonId}` (BUILD_SPEC.md 4.8, docs/design/Done.dc.html). */
@Composable
fun LessonDoneScreen(
    onNextLesson: (lessonId: String) -> Unit,
    onBackToPath: () -> Unit,
    onGoHome: () -> Unit,
    viewModel: LessonDoneViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = AppTheme.colors
    val context = LocalContext.current
    // Numbers follow the app language here (this screen's text comes from string resources).
    val isBangla = currentAppLocale() == AppLocale.BN
    fun num(value: Int) = BanglaNumbers.formatFor(value, isBangla)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .safeDrawingPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppTheme.shapes.heroLarge)
                    .background(colors.surface)
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.mascot_celebrate),
                    contentDescription = null,
                    modifier = Modifier.size(width = 220.dp, height = 150.dp),
                )
                Text(
                    text = stringResource(R.string.title_done),
                    style = AppTheme.type.display.copy(fontSize = 27.sp),
                    color = colors.ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = state.doneMessage.ifBlank { stringResource(R.string.done_default_message) },
                    style = AppTheme.type.body.copy(lineHeight = 1.55.em),
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    value = stringResource(R.string.done_xp_value, num(state.xp)),
                    label = stringResource(R.string.done_xp_label),
                    container = colors.earnTint,
                    valueColor = colors.primaryDark,
                    labelColor = colors.earnBody,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    value = stringResource(R.string.done_streak_value, num(state.streak)),
                    label = stringResource(R.string.done_streak_label),
                    container = colors.streakTint,
                    valueColor = colors.streakStrong,
                    labelColor = colors.warmBody,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    value = stringResource(R.string.step_of, num(state.correct), num(state.total)),
                    label = stringResource(R.string.done_correct_label),
                    container = colors.studyTint,
                    valueColor = colors.studyStrong,
                    labelColor = colors.studyBody,
                    modifier = Modifier.weight(1f),
                )
            }

            if (state.outcomes.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppTheme.shapes.hero)
                        .background(colors.surface)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.done_outcomes_title),
                        style = AppTheme.type.title.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                        color = colors.ink,
                    )
                    state.outcomes.forEach { outcome ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(AppTheme.shapes.circle)
                                    .background(colors.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_check),
                                    contentDescription = null,
                                    tint = colors.onPrimary,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                            Text(
                                text = outcome,
                                style = AppTheme.type.label,
                                color = colors.ink,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val nextId = state.nextLessonId
            if (nextId != null) {
                PillButton(
                    text = stringResource(R.string.done_next, state.nextTitle ?: ""),
                    onClick = { onNextLesson(nextId) },
                    large = true,
                )
            } else {
                PillButton(
                    text = stringResource(R.string.done_back_to_path),
                    onClick = onBackToPath,
                    large = true,
                )
            }
            val shareText = stringResource(R.string.share_text, state.title)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PillButton(
                    text = stringResource(R.string.action_go_home),
                    onClick = onGoHome,
                    style = PillButtonStyle.Secondary,
                    modifier = Modifier.weight(1f),
                )
                ShareButton(
                    onClick = { ShareText.share(context, shareText) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ShareButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    PillButton(
        text = stringResource(R.string.action_share),
        onClick = onClick,
        style = PillButtonStyle.Secondary,
        modifier = modifier,
    )
}
