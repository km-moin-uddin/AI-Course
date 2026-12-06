package com.aipath.app.feature.quiz

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PlaceholderScreen

/** Route `quiz/{lessonId}` (BUILD_SPEC.md 4.7). M1 placeholder; built in M4. */
@Composable
fun QuizScreen(lessonId: String, onClose: () -> Unit, onFinish: () -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_quiz), onBack = onClose) {
        PillButton(text = stringResource(R.string.action_continue), onClick = onFinish, showArrow = true)
    }
}
