package com.aipath.app.feature.path

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aipath.app.R
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PlaceholderScreen
import com.aipath.app.navigation.DemoIds

/** Route `path/{trackId}` (BUILD_SPEC.md 4.5). M1 placeholder; built in M4. */
@Composable
fun PathScreen(trackId: String, onOpenLesson: (lessonId: String) -> Unit) {
    PlaceholderScreen(title = stringResource(R.string.title_path), hasFloatingNav = true) {
        PillButton(
            text = stringResource(R.string.action_start_lesson),
            onClick = { onOpenLesson(DemoIds.FIRST_LESSON) },
        )
    }
}
