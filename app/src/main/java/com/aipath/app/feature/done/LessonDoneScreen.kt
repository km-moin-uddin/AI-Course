package com.aipath.app.feature.done

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PlaceholderScreen

/** Route `lessonDone/{lessonId}` (BUILD_SPEC.md 4.8). M1 placeholder; built in M4. */
@Composable
fun LessonDoneScreen(lessonId: String, onGoHome: () -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_done)) {
        PillButton(text = stringResource(R.string.action_go_home), onClick = onGoHome)
    }
}
