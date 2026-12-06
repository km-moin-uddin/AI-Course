package com.aipath.app.feature.lesson

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PlaceholderScreen

/** Route `lesson/{lessonId}` (BUILD_SPEC.md 4.6). M1 placeholder; built in M4. */
@Composable
fun LessonScreen(lessonId: String, onClose: () -> Unit, onStartQuiz: () -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_lesson), onBack = onClose) {
        PillButton(text = stringResource(R.string.action_start_quiz), onClick = onStartQuiz, showArrow = true)
    }
}
