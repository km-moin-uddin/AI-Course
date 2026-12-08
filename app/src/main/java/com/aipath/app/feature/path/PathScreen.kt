package com.aipath.app.feature.path

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.R
import com.aipath.app.domain.LessonState
import com.aipath.app.ui.components.AppSnackbarHost
import com.aipath.app.ui.components.CircleIconButton
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.ProgressBar
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.ui.theme.pillarBody
import com.aipath.app.ui.theme.pillarInk
import com.aipath.app.ui.theme.pillarStrong
import com.aipath.app.ui.theme.pillarTint
import com.aipath.app.util.currentAppLocale
import com.aipath.app.util.localizedNumber
import kotlinx.coroutines.launch

/** Route `path/{trackId}` (BUILD_SPEC.md 4.5, docs/design/Path.dc.html). */
@Composable
fun PathScreen(
    onBack: () -> Unit,
    onOpenLesson: (lessonId: String) -> Unit,
    viewModel: PathViewModel = hiltViewModel(),
) {
    val locale = currentAppLocale()
    LaunchedEffect(locale) { viewModel.setLocale(locale) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lockedMessage = stringResource(R.string.path_locked)
    var showReset by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(AppTheme.colors.bg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = AppTheme.spacing.navClearance),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PathHeader(
                title = state.pillarName,
                onBack = onBack,
                onReset = { showReset = true },
                canReset = state.lessons.isNotEmpty(),
            )
            if (!state.loading && !state.missing) {
                TrackCard(state)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.lessons.forEach { lesson ->
                        LessonRow(
                            lesson = lesson,
                            onOpen = { onOpenLesson(lesson.id) },
                            onLocked = {
                                scope.launch {
                                    snackbar.currentSnackbarData?.dismiss()
                                    snackbar.showSnackbar(lockedMessage)
                                }
                            },
                        )
                    }
                }
            }
        }
        AppSnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(bottom = AppTheme.spacing.navClearance - 16.dp),
        )
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(stringResource(R.string.path_reset_title), style = AppTheme.type.h2) },
            text = {
                Text(
                    stringResource(R.string.path_reset_body),
                    style = AppTheme.type.body,
                    color = AppTheme.colors.inkSoft,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showReset = false
                    viewModel.resetTrack()
                }) {
                    Text(
                        stringResource(R.string.action_reset),
                        style = AppTheme.type.label,
                        color = AppTheme.colors.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) {
                    Text(stringResource(R.string.action_cancel), style = AppTheme.type.label)
                }
            },
            containerColor = AppTheme.colors.surface,
            shape = AppTheme.shapes.card,
        )
    }
}

@Composable
private fun PathHeader(title: String, onBack: () -> Unit, onReset: () -> Unit, canReset: Boolean) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleIconButton(
            icon = R.drawable.ic_arrow_back,
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBack,
        )
        Text(
            text = title,
            style = AppTheme.type.h2,
            color = AppTheme.colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        Box {
            CircleIconButton(
                icon = R.drawable.ic_more,
                contentDescription = stringResource(R.string.cd_more_options),
                onClick = { if (canReset) menuOpen = true },
            )
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                containerColor = AppTheme.colors.surface,
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.path_reset), style = AppTheme.type.label) },
                    onClick = {
                        menuOpen = false
                        onReset()
                    },
                )
            }
        }
    }
}

@Composable
private fun TrackCard(state: PathUiState) {
    val colors = AppTheme.colors
    val total = state.lessons.size
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.hero)
            .background(colors.pillarTint(state.pillarId))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(
                R.string.path_track_label,
                localizedNumber(state.trackOrder),
                localizedNumber(total),
            ),
            style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
            color = colors.pillarStrong(state.pillarId),
        )
        Text(
            text = state.trackTitle,
            style = AppTheme.type.h1.copy(fontSize = 22.sp),
            color = colors.ink,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressBar(
                progress = if (total == 0) 0f else state.doneCount.toFloat() / total,
                trackColor = colors.surface,
                fillColor = colors.pillarInk(state.pillarId),
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.step_of, localizedNumber(state.doneCount), localizedNumber(total)),
                style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
                color = colors.pillarStrong(state.pillarId),
            )
        }
        if (state.outcome.isNotBlank()) {
            Text(
                text = stringResource(R.string.path_outcome, state.outcome),
                style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 1.5.em),
                color = colors.pillarBody(state.pillarId),
            )
        }
    }
}

@Composable
private fun LessonRow(lesson: PathLessonUi, onOpen: () -> Unit, onLocked: () -> Unit) {
    val title = lesson.title ?: stringResource(R.string.lesson_number, localizedNumber(lesson.number))
    when (lesson.state) {
        LessonState.CURRENT -> CurrentLessonCard(lesson, title, onOpen)
        LessonState.DONE -> CompactRow(
            title = title,
            minutes = lesson.minutes,
            locked = false,
            stateText = stringResource(R.string.cd_lesson_done),
            onClick = onOpen,
            badge = { DoneBadge() },
        )
        LessonState.AVAILABLE -> CompactRow(
            title = title,
            minutes = lesson.minutes,
            locked = false,
            stateText = null,
            onClick = onOpen,
            badge = { NumberBadge(lesson.number) },
        )
        LessonState.LOCKED -> CompactRow(
            title = title,
            minutes = lesson.minutes,
            locked = true,
            stateText = stringResource(R.string.cd_lesson_locked),
            onClick = onLocked,
            badge = { LockBadge() },
        )
    }
}

@Composable
private fun CompactRow(
    title: String,
    minutes: Int,
    locked: Boolean,
    stateText: String?,
    onClick: () -> Unit,
    badge: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (locked) colors.surfaceMuted else colors.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { if (stateText != null) stateDescription = stateText }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        badge()
        Text(
            text = title,
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
            color = if (locked) colors.muted else colors.ink,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.minutes_short, localizedNumber(minutes)),
            style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
            color = colors.muted,
        )
    }
}

@Composable
private fun CurrentLessonCard(lesson: PathLessonUi, title: String, onOpen: () -> Unit) {
    val colors = AppTheme.colors
    val shape = AppTheme.shapes.card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(2.dp, colors.primary, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val stateText = stringResource(R.string.cd_lesson_current)
        Row(
            modifier = Modifier.semantics(mergeDescendants = true) { stateDescription = stateText },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NumberBadge(lesson.number)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    style = AppTheme.type.title.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                    color = colors.ink,
                )
                val minutes = localizedNumber(lesson.minutes)
                Text(
                    text = if (lesson.summary.isBlank()) {
                        stringResource(R.string.minutes_long, minutes)
                    } else {
                        stringResource(R.string.path_current_meta, minutes, lesson.summary)
                    },
                    style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
                    color = colors.muted,
                )
            }
        }
        PillButton(
            text = stringResource(if (lesson.started) R.string.action_continue else R.string.action_start_lesson),
            onClick = onOpen,
        )
    }
}

@Composable
private fun DoneBadge() {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(AppTheme.shapes.circle)
            .background(AppTheme.colors.primary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_check),
            contentDescription = null,
            tint = AppTheme.colors.onPrimary,
            modifier = Modifier.size(15.dp),
        )
    }
}

@Composable
private fun NumberBadge(number: Int) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(AppTheme.shapes.circle)
            .border(3.dp, AppTheme.colors.primary, AppTheme.shapes.circle),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = localizedNumber(number),
            style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
            color = AppTheme.colors.primary,
        )
    }
}

@Composable
private fun LockBadge() {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(AppTheme.shapes.circle)
            .background(AppTheme.colors.surface),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_lock),
            contentDescription = null,
            tint = AppTheme.colors.lockedIcon,
            modifier = Modifier.size(15.dp),
        )
    }
}
