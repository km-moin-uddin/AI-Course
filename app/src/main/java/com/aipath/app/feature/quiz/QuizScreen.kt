package com.aipath.app.feature.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.R
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.progress.CompletionResult
import com.aipath.app.domain.XpRules
import com.aipath.app.ui.components.CircleIconButton
import com.aipath.app.ui.components.FeedbackCard
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PillButtonStyle
import com.aipath.app.ui.components.ProgressBar
import com.aipath.app.ui.components.QuizOption
import com.aipath.app.ui.components.QuizOptionState
import com.aipath.app.ui.components.StepPill
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.ui.theme.LocalAppTypography
import com.aipath.app.ui.theme.appTypography
import com.aipath.app.util.BanglaNumbers
import com.aipath.app.util.TrackActiveTime

/** Route `quiz/{lessonId}` (BUILD_SPEC.md 4.7, docs/design/Quiz.dc.html). */
@Composable
fun QuizScreen(
    onClose: () -> Unit,
    onFinished: (CompletionResult, locale: String) -> Unit,
    viewModel: QuizViewModel = hiltViewModel(),
) {
    TrackActiveTime(viewModel::addActiveTime)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    val finish = { result: CompletionResult -> onFinished(result, state.locale.code) }

    // A lesson without questions completes straight away.
    LaunchedEffect(state.loading, state.questions.isEmpty(), state.error) {
        if (!state.loading && !state.error && state.questions.isEmpty()) viewModel.next(finish)
    }

    val isBangla = state.locale == AppLocale.BN
    val type = remember(isBangla) { appTypography(isBangla) }
    fun num(value: Int) = BanglaNumbers.formatFor(value, isBangla)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.bg)
            .safeDrawingPadding(),
    ) {
        val question = state.question
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleIconButton(
                icon = R.drawable.ic_close,
                contentDescription = stringResource(R.string.cd_close_quiz),
                onClick = onClose,
            )
            val total = state.questions.size
            val answered = state.index + if (state.selected != null) 1 else 0
            ProgressBar(
                progress = if (total == 0) 0f else answered.toFloat() / total,
                height = 10.dp,
                modifier = Modifier.weight(1f),
            )
            if (total > 0) {
                StepPill(text = stringResource(R.string.step_of, num(state.index + 1), num(total)))
            }
        }

        if (state.error) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(stringResource(R.string.lesson_error), style = AppTheme.type.h2, color = AppTheme.colors.ink)
                PillButton(text = stringResource(R.string.cd_back), onClick = onClose, style = PillButtonStyle.Secondary)
            }
        } else {
            CompositionLocalProvider(LocalAppTypography provides type) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    if (question != null) {
                        QuestionCard(
                            label = stringResource(R.string.quiz_question_label, num(state.index + 1)),
                            question = question.q,
                            hint = question.hint,
                        )
                        val letters = stringResource(R.string.quiz_letters)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            question.options.forEachIndexed { index, option ->
                                QuizOption(
                                    letter = letters.getOrNull(index)?.toString() ?: num(index + 1),
                                    text = option,
                                    state = optionState(index, state.selected, question.answer),
                                    enabled = state.selected == null,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.answer(index)
                                    },
                                )
                            }
                        }
                        if (state.selected != null) {
                            if (state.answeredCorrectly) {
                                FeedbackCard(
                                    correct = true,
                                    title = if (state.earnsXp) {
                                        stringResource(R.string.quiz_correct_xp, num(XpRules.CORRECT_ANSWER))
                                    } else {
                                        stringResource(R.string.quiz_correct)
                                    },
                                    body = question.explain,
                                )
                            } else {
                                FeedbackCard(
                                    correct = false,
                                    title = stringResource(R.string.quiz_wrong),
                                    body = question.wrongExplain.ifBlank { question.explain },
                                )
                            }
                        }
                    }
                }
            }

            PillButton(
                text = stringResource(R.string.action_continue),
                onClick = { if (state.selected != null) viewModel.next(finish) },
                showArrow = true,
                large = true,
                style = if (state.selected != null) PillButtonStyle.Primary else PillButtonStyle.Secondary,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp),
            )
        }
    }
}

@Composable
private fun QuestionCard(label: String, question: String, hint: String) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.hero)
            .background(colors.studyTint)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
            color = colors.studyStrong,
        )
        Text(
            text = question,
            style = AppTheme.type.h1.copy(fontSize = 23.sp),
            color = colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        if (hint.isNotBlank()) {
            Text(
                text = hint,
                style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal, lineHeight = 1.55.em),
                color = colors.studyBody,
            )
        }
    }
}

private fun optionState(index: Int, selected: Int?, answer: Int): QuizOptionState = when {
    selected == null -> QuizOptionState.Idle
    index == selected && index == answer -> QuizOptionState.Correct
    index == selected -> QuizOptionState.Wrong
    index == answer -> QuizOptionState.RevealedCorrect
    else -> QuizOptionState.Dimmed
}
