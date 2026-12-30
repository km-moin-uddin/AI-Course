package com.aipath.app.feature.lesson

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.R
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.content.FreePath
import com.aipath.app.data.content.FreeTool
import com.aipath.app.data.content.Lesson
import com.aipath.app.data.content.PaidPath
import com.aipath.app.ui.components.AppSnackbarHost
import com.aipath.app.ui.components.CheckCircle
import com.aipath.app.ui.components.CircleIconButton
import com.aipath.app.ui.components.InfoChip
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PillButtonStyle
import com.aipath.app.ui.components.PromptCard
import com.aipath.app.ui.components.SectionCard
import com.aipath.app.ui.components.SegmentedProgress
import com.aipath.app.ui.components.SegmentedToggle
import com.aipath.app.ui.components.TipCard
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.ui.theme.LocalAppTypography
import com.aipath.app.ui.theme.appTypography
import com.aipath.app.util.AiAppLauncher
import com.aipath.app.util.BanglaNumbers
import com.aipath.app.util.TrackActiveTime
import com.aipath.app.util.currentAppLocale
import com.aipath.app.util.localizedNumber
import kotlinx.coroutines.launch

/** Route `lesson/{lessonId}` (BUILD_SPEC.md 4.6, docs/design/Lesson.dc.html). */
@Composable
fun LessonScreen(
    onClose: () -> Unit,
    onStartQuiz: (locale: String) -> Unit,
    onOpenMentor: () -> Unit,
    viewModel: LessonViewModel = hiltViewModel(),
) {
    val appLocale = currentAppLocale()
    LaunchedEffect(appLocale) { viewModel.setAppLocale(appLocale) }
    TrackActiveTime(viewModel::addActiveTime)

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmLeave by remember { mutableStateOf(false) }

    val requestClose: () -> Unit = {
        val ready = state as? LessonUiState.Ready
        if (ready != null && ready.currentPart > 0) {
            confirmLeave = true
        } else {
            onClose()
        }
    }
    BackHandler(onBack = requestClose)

    Box(
        Modifier
            .fillMaxSize()
            .background(AppTheme.colors.bg),
    ) {
        when (val s = state) {
            LessonUiState.Loading -> Unit
            LessonUiState.Error -> LessonError(onBack = onClose)
            is LessonUiState.Ready -> LessonContent(
                state = s,
                onClose = requestClose,
                onToggleLanguage = viewModel::toggleLanguage,
                onGoTo = viewModel::goTo,
                onPrevious = { if (s.currentPart == 0) requestClose() else viewModel.previous() },
                onNext = { viewModel.next(onStartQuiz) },
                onMode = viewModel::setMode,
                onPractice = viewModel::setPractice,
                onPromptUsed = viewModel::onPromptUsed,
                onOpenMentor = onOpenMentor,
            )
        }
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text(stringResource(R.string.leave_title), style = AppTheme.type.h2) },
            text = {
                Text(stringResource(R.string.leave_body), style = AppTheme.type.body, color = AppTheme.colors.inkSoft)
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmLeave = false
                    onClose()
                }) {
                    Text(stringResource(R.string.action_leave), style = AppTheme.type.label)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmLeave = false }) {
                    Text(stringResource(R.string.action_stay), style = AppTheme.type.label)
                }
            },
            containerColor = AppTheme.colors.surface,
            shape = AppTheme.shapes.card,
        )
    }
}

@Composable
private fun LessonContent(
    state: LessonUiState.Ready,
    onClose: () -> Unit,
    onToggleLanguage: () -> Unit,
    onGoTo: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onMode: (PathMode) -> Unit,
    onPractice: (Int, Boolean) -> Unit,
    onPromptUsed: () -> Unit,
    onOpenMentor: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = state.currentPart) { state.parts.size }
    LaunchedEffect(state.currentPart) {
        if (pagerState.currentPage != state.currentPart) pagerState.animateScrollToPage(state.currentPart)
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { onGoTo(it) }
    }

    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.prompt_copied)
    fun showCopied() {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(copiedMessage)
        }
    }

    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
        Column(Modifier.fillMaxSize()) {
            LessonTopBar(state, onClose, onToggleLanguage)
            // Lesson text uses the font for its own language, even if the app UI is in the other one.
            val lessonType = remember(state.locale) { appTypography(isBangla = state.locale == AppLocale.BN) }
            CompositionLocalProvider(LocalAppTypography provides lessonType) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top,
                ) { page ->
                    PartPage(
                        state = state,
                        part = state.parts[page],
                        index = page,
                        onMode = onMode,
                        onPractice = onPractice,
                        onCopy = { prompt ->
                            AiAppLauncher.copy(context, prompt)
                            onPromptUsed()
                            showCopied()
                        },
                        onOpenAi = { prompt ->
                            AiAppLauncher.copyAndOpen(context, prompt, state.chatGptUrl)
                            onPromptUsed()
                            showCopied()
                        },
                        onOpenMentor = onOpenMentor,
                    )
                }
            }
            LessonBottomBar(isLast = state.isLastPart, onPrevious = onPrevious, onNext = onNext)
        }
        AppSnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp),
        )
    }
}

@Composable
private fun LessonTopBar(state: LessonUiState.Ready, onClose: () -> Unit, onToggleLanguage: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleIconButton(
            icon = R.drawable.ic_close,
            contentDescription = stringResource(R.string.cd_close_lesson),
            onClick = onClose,
        )
        val progressText = stringResource(
            R.string.part_progress,
            localizedNumber(state.currentPart + 1),
            localizedNumber(state.parts.size),
        )
        SegmentedProgress(
            total = state.parts.size,
            current = state.currentPart,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = progressText },
        )
        val languageDescription = stringResource(R.string.cd_lesson_language)
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(AppTheme.shapes.pill)
                .clickable(role = Role.Button, onClick = onToggleLanguage)
                .semantics { contentDescription = languageDescription },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(if (state.locale == AppLocale.BN) R.string.lang_en else R.string.lang_bn),
                style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
                color = colors.ink,
                modifier = Modifier
                    .clip(AppTheme.shapes.pill)
                    .background(colors.surface)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            )
        }
    }
}

@Composable
private fun PartPage(
    state: LessonUiState.Ready,
    part: LessonPart,
    index: Int,
    onMode: (PathMode) -> Unit,
    onPractice: (Int, Boolean) -> Unit,
    onCopy: (String) -> Unit,
    onOpenAi: (String) -> Unit,
    onOpenMentor: () -> Unit,
) {
    val lesson = state.lesson
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        LessonHeading(state)
        Text(
            text = stringResource(
                R.string.part_heading,
                number(state, index + 1),
                number(state, state.parts.size),
                stringResource(part.titleRes()),
            ),
            style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
            color = colors.primary,
        )
        when (part) {
            LessonPart.GOAL -> GoalPart(lesson)
            LessonPart.STEPS -> StepsPart(state, onCopy = onCopy, onOpenAi = onOpenAi)
            LessonPart.PATHS -> PathsPart(lesson.freePath, lesson.paidPath, state.mode, onMode)
            LessonPart.TIPS -> TipsPart(lesson)
            LessonPart.PRACTICE -> PracticePart(state, onPractice)
        }
        MentorLink(onOpenMentor, Modifier.align(Alignment.CenterHorizontally))
    }
}

/** Numbers follow the lesson's language, not only the app language. */
private fun number(state: LessonUiState.Ready, value: Int): String =
    BanglaNumbers.formatFor(value, isBangla = state.locale == AppLocale.BN)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonHeading(state: LessonUiState.Ready) {
    val colors = AppTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (state.number > 0) {
                InfoChip(
                    text = stringResource(R.string.lesson_number, number(state, state.number)),
                    container = colors.earnTint,
                    content = colors.primaryDark,
                    bold = true,
                )
            }
            if (state.minutes > 0) {
                InfoChip(text = stringResource(R.string.minutes_long, number(state, state.minutes)))
            }
            levelRes(state.level)?.let { InfoChip(text = stringResource(it)) }
            if (state.isFallback) {
                InfoChip(
                    text = stringResource(R.string.lesson_chip_english),
                    container = colors.dailyTint,
                    content = colors.dailyInk,
                    bold = true,
                )
            }
        }
        Text(
            text = state.lesson.title,
            style = AppTheme.type.h1,
            color = colors.ink,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun GoalPart(lesson: Lesson) {
    val colors = AppTheme.colors
    if (lesson.isDraft) {
        SectionCard(container = colors.surfaceMuted) {
            Text(stringResource(R.string.draft_note), style = AppTheme.type.label, color = colors.inkSoft)
        }
    }
    SectionCard {
        SectionLabel(stringResource(R.string.lesson_goal_label))
        BodyText(lesson.goal)
    }
    if (lesson.why.isNotBlank()) {
        SectionCard {
            SectionLabel(stringResource(R.string.lesson_why_label))
            BodyText(lesson.why)
        }
    }
}

@Composable
private fun StepsPart(state: LessonUiState.Ready, onCopy: (String) -> Unit, onOpenAi: (String) -> Unit) {
    val lesson = state.lesson
    val prompt = lesson.prompt
    lesson.steps.forEachIndexed { index, step ->
        SectionCard {
            Text(
                text = stringResource(
                    R.string.lesson_step_of,
                    number(state, index + 1),
                    number(state, lesson.steps.size),
                ),
                style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
                color = AppTheme.colors.primary,
            )
            Text(
                text = step.title,
                style = AppTheme.type.h2,
                color = AppTheme.colors.ink,
            )
            BodyText(step.body)
        }
        if (prompt != null && index == (lesson.promptStep ?: 0)) {
            PromptCard(prompt = prompt, onCopy = { onCopy(prompt) }, onOpen = { onOpenAi(prompt) })
        }
    }
    if (prompt != null && lesson.steps.isEmpty()) {
        PromptCard(prompt = prompt, onCopy = { onCopy(prompt) }, onOpen = { onOpenAi(prompt) })
    }
}

@Composable
private fun PathsPart(free: FreePath?, paid: PaidPath?, mode: PathMode, onMode: (PathMode) -> Unit) {
    val colors = AppTheme.colors
    val showToggle = free != null && paid != null
    val effective = when {
        free == null -> PathMode.PAID
        paid == null -> PathMode.FREE
        else -> mode
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (showToggle) {
            SegmentedToggle(
                options = listOf(stringResource(R.string.free_path), stringResource(R.string.paid_path)),
                selectedIndex = if (effective == PathMode.FREE) 0 else 1,
                onSelect = { onMode(if (it == 0) PathMode.FREE else PathMode.PAID) },
                fillWidth = true,
                selectedContainer = colors.primary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (effective == PathMode.FREE && free != null) {
            SectionCard {
                Text(stringResource(R.string.free_title), style = AppTheme.type.title.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold), color = colors.ink)
                free.tools.forEach { ToolRow(it) }
                Text(
                    text = stringResource(R.string.free_limits, free.limits),
                    style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 1.5.em),
                    color = colors.muted,
                )
            }
        } else if (paid != null) {
            SectionCard {
                Text(stringResource(R.string.paid_title), style = AppTheme.type.title.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold), color = colors.ink)
                Text(
                    text = paid.adds,
                    style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal, lineHeight = 1.55.em),
                    color = colors.ink,
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.earnTint)
                        .padding(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.paid_when),
                        style = AppTheme.type.label.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.primaryDark,
                    )
                    Text(
                        text = paid.whenToBuy,
                        style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal, lineHeight = 1.5.em),
                        color = colors.primaryDark,
                    )
                }
                Text(
                    text = paid.priceNote,
                    style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 1.5.em),
                    color = colors.muted,
                )
            }
        }
    }
}

@Composable
private fun ToolRow(tool: FreeTool) {
    val colors = AppTheme.colors
    val (tint, ink) = when (tool.kind) {
        "text" -> colors.earnTint to colors.primaryDark
        "design" -> colors.studyTint to colors.studyInk
        "video" -> colors.proTint to colors.proInk
        else -> colors.dailyTint to colors.dailyInk
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(AppTheme.shapes.circle)
                .background(tint),
            contentAlignment = Alignment.Center,
        ) {
            if (tool.kind == "text") {
                Text(
                    text = stringResource(R.string.tool_text_glyph),
                    style = AppTheme.type.caption.copy(fontWeight = FontWeight.ExtraBold),
                    color = ink,
                )
            } else {
                Icon(
                    painter = painterResource(
                        when (tool.kind) {
                            "design" -> R.drawable.ic_image
                            "video" -> R.drawable.ic_video
                            else -> R.drawable.ic_sparkle_small
                        },
                    ),
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Text(
            text = tool.label,
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal),
            color = colors.muted,
        )
        Text(
            text = tool.names,
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
            color = colors.ink,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TipsPart(lesson: Lesson) {
    val colors = AppTheme.colors
    if (lesson.proTips.isNotEmpty()) {
        TipCard(title = stringResource(R.string.pro_tip_title), tips = lesson.proTips)
    }
    lesson.example?.let { example ->
        SectionCard {
            SectionLabel(stringResource(R.string.example_title))
            BodyText(example.body)
            if (example.isIllustrative) {
                Text(
                    text = stringResource(R.string.example_illustrative),
                    style = AppTheme.type.caption.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        fontStyle = FontStyle.Italic,
                    ),
                    color = colors.muted,
                )
            }
        }
    }
}

@Composable
private fun PracticePart(state: LessonUiState.Ready, onPractice: (Int, Boolean) -> Unit) {
    val lesson = state.lesson
    val colors = AppTheme.colors
    if (lesson.practice.isNotEmpty()) {
        SectionCard {
            SectionLabel(stringResource(R.string.practice_title))
            Text(
                text = stringResource(R.string.practice_caption),
                style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
                color = colors.muted,
            )
            lesson.practice.forEachIndexed { index, item ->
                val done = state.isPracticeDone(index)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .toggleable(value = done, role = Role.Checkbox, onValueChange = { onPractice(index, it) })
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CheckCircle(checked = done)
                    Text(
                        text = item,
                        style = AppTheme.type.label.copy(fontWeight = FontWeight.SemiBold, lineHeight = 1.5.em),
                        color = colors.ink,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
    if (lesson.earningLink.isNotBlank()) {
        SectionCard(container = colors.earnTint) {
            Text(
                text = stringResource(R.string.earning_title),
                style = AppTheme.type.title.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                color = colors.primaryDark,
            )
            Text(
                text = lesson.earningLink,
                style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal, lineHeight = 1.55.em),
                color = colors.earnBody,
            )
        }
    }
    if (lesson.honesty.isNotEmpty()) {
        SectionCard {
            SectionLabel(stringResource(R.string.honesty_title))
            lesson.honesty.forEach { note ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        Modifier
                            .padding(top = 9.dp)
                            .size(6.dp)
                            .clip(AppTheme.shapes.circle)
                            .background(colors.primary),
                    )
                    Text(
                        text = note,
                        style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal, lineHeight = 1.55.em),
                        color = colors.inkSoft,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = AppTheme.type.title.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
        color = AppTheme.colors.ink,
    )
}

@Composable
private fun BodyText(text: String) {
    Text(text = text, style = AppTheme.type.body, color = AppTheme.colors.inkSoft)
}

@Composable
private fun MentorLink(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(AppTheme.shapes.pill)
            .background(colors.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_sparkle_small),
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(R.string.mentor_link),
            style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = colors.ink,
        )
    }
}

@Composable
private fun LessonBottomBar(isLast: Boolean, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(AppTheme.shapes.circle)
                .background(AppTheme.colors.surface)
                .clickable(role = Role.Button, onClick = onPrevious),
            contentAlignment = Alignment.Center,
        ) {
            val description = stringResource(R.string.cd_previous_part)
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = description,
                tint = AppTheme.colors.ink,
                modifier = Modifier.size(20.dp),
            )
        }
        PillButton(
            text = stringResource(if (isLast) R.string.action_start_quiz else R.string.action_next_part),
            onClick = onNext,
            showArrow = true,
            large = true,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun LessonError(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CircleIconButton(
            icon = R.drawable.ic_arrow_back,
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBack,
        )
        SectionCard {
            Text(
                text = stringResource(R.string.lesson_error),
                style = AppTheme.type.h2,
                color = AppTheme.colors.ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.lesson_error_body),
                style = AppTheme.type.body,
                color = AppTheme.colors.muted,
            )
        }
        PillButton(text = stringResource(R.string.cd_back), onClick = onBack, style = PillButtonStyle.Secondary)
    }
}

private fun LessonPart.titleRes(): Int = when (this) {
    LessonPart.GOAL -> R.string.part_goal
    LessonPart.STEPS -> R.string.part_steps
    LessonPart.PATHS -> R.string.part_paths
    LessonPart.TIPS -> R.string.part_tips
    LessonPart.PRACTICE -> R.string.part_practice
}

private fun levelRes(level: String): Int? = when (level) {
    "beginner" -> R.string.level_beginner
    "intermediate" -> R.string.level_intermediate
    "advanced" -> R.string.level_advanced
    else -> null
}
