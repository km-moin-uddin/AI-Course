package com.aipath.app.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.R
import com.aipath.app.domain.Greeting
import com.aipath.app.feature.onboarding.pillarIcon
import com.aipath.app.ui.components.CircleIconButton
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PillButtonStyle
import com.aipath.app.ui.components.ProgressBar
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.ui.theme.pillarInk
import com.aipath.app.ui.theme.pillarTint
import com.aipath.app.util.currentAppLocale
import com.aipath.app.util.localizedNumber

/** Route `home` (BUILD_SPEC.md 4.4, docs/design/Home.dc.html). */
@Composable
fun HomeScreen(
    onOpenLesson: (lessonId: String) -> Unit,
    onOpenTrack: (trackId: String) -> Unit,
    onSeeAll: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val locale = currentAppLocale()
    LaunchedEffect(locale) { viewModel.setLocale(locale) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.bg)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = AppTheme.spacing.navClearance),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HomeHeader(name = state.name, greeting = state.greeting, onBell = onOpenSettings)
        if (!state.loading) {
            StreakCard(state)
            val next = state.continueLesson
            if (next != null) {
                ContinueCard(next, onStart = { onOpenLesson(next.lessonId) })
            } else {
                AllDoneCard(onSeeAll)
            }
            PillarsSection(state.pillars, onOpenTrack = onOpenTrack, onSeeAll = onSeeAll)
        }
    }
}

@Composable
private fun HomeHeader(name: String, greeting: Greeting, onBell: () -> Unit) {
    val colors = AppTheme.colors
    val shownName = name.ifBlank { stringResource(R.string.home_default_name) }
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(AppTheme.shapes.circle)
                .background(colors.earnTint),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = shownName.take(1).uppercase(),
                style = AppTheme.type.h2.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                color = colors.primaryDark,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(greeting.textRes()),
                style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
                color = colors.muted,
            )
            Text(
                text = shownName,
                style = AppTheme.type.h2.copy(fontSize = 20.sp),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
        }
        CircleIconButton(
            icon = R.drawable.ic_bell,
            contentDescription = stringResource(R.string.cd_reminders),
            onClick = onBell,
        )
    }
}

@Composable
private fun StreakCard(state: HomeUiState) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.hero)
            .background(colors.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_flame),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.home_streak, localizedNumber(state.streak)),
                    style = AppTheme.type.title.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.ink,
                )
            }
            Text(
                text = stringResource(
                    R.string.home_today_goal,
                    localizedNumber(state.doneToday),
                    localizedNumber(state.goalToday),
                ),
                style = AppTheme.type.caption.copy(fontWeight = FontWeight.SemiBold),
                color = colors.inkSoft,
                modifier = Modifier
                    .clip(AppTheme.shapes.pill)
                    .background(colors.bg)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            state.week.forEachIndexed { index, day ->
                WeekDay(index = index, mark = day.mark, modifier = Modifier.weight(1f))
            }
        }
    }
}

private val DayLabels = listOf(
    R.string.day_sat, R.string.day_sun, R.string.day_mon, R.string.day_tue,
    R.string.day_wed, R.string.day_thu, R.string.day_fri,
)

@Composable
private fun WeekDay(index: Int, mark: DayMark, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val isToday = mark == DayMark.TODAY || mark == DayMark.TODAY_DONE
    val learned = mark == DayMark.DONE || mark == DayMark.TODAY_DONE
    val label = stringResource(if (isToday) R.string.day_today else DayLabels[index])
    val status = stringResource(if (learned) R.string.cd_day_learned else R.string.cd_day_not_learned)
    val description = stringResource(R.string.cd_day, label, status)
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            style = AppTheme.type.micro.copy(fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal),
            color = if (isToday) colors.primary else colors.muted,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(shape)
                .background(
                    when {
                        learned -> colors.earnTint
                        mark == DayMark.TODAY -> colors.surface
                        else -> colors.bg
                    },
                )
                .then(if (isToday) Modifier.border(2.dp, colors.primary, shape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            when {
                learned -> Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp),
                )
                mark == DayMark.TODAY -> Box(
                    Modifier
                        .size(8.dp)
                        .clip(AppTheme.shapes.circle)
                        .background(colors.flame),
                )
                else -> Unit
            }
        }
    }
}

@Composable
private fun ContinueCard(next: ContinueUi, onStart: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.hero)
            .background(colors.earnTint)
            .padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.home_continue_label, next.pillarName),
                style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
                color = colors.primaryDark,
            )
            Text(
                text = next.title ?: stringResource(R.string.lesson_number, localizedNumber(next.position)),
                style = AppTheme.type.h2,
                color = colors.ink,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProgressBar(
                    progress = if (next.trackSize == 0) 0f else next.doneInTrack.toFloat() / next.trackSize,
                    height = 6.dp,
                    trackColor = colors.surface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.step_of, localizedNumber(next.position), localizedNumber(next.trackSize)),
                    style = AppTheme.type.caption.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryDark,
                )
            }
            DarkPillButton(
                text = stringResource(if (next.started) R.string.action_continue else R.string.action_start_lesson),
                onClick = onStart,
            )
        }
        Image(
            painter = painterResource(R.drawable.mascot_pathik),
            contentDescription = null,
            modifier = Modifier.size(width = 96.dp, height = 116.dp),
        )
    }
}

/** Compact black pill with an arrow ("শুরু করুন →" on the continue card). */
@Composable
private fun DarkPillButton(text: String, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .defaultMinSize(minHeight = 46.dp)
            .clip(AppTheme.shapes.pill)
            .background(colors.ink)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
            color = colors.onPrimary,
        )
        Icon(
            painter = painterResource(R.drawable.ic_arrow_forward),
            contentDescription = null,
            tint = colors.onPrimary,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun AllDoneCard(onSeeAll: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.hero)
            .background(colors.earnTint)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.home_all_done_title),
            style = AppTheme.type.h2,
            color = colors.ink,
        )
        Text(
            text = stringResource(R.string.home_all_done_body),
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal),
            color = colors.earnBody,
        )
        PillButton(
            text = stringResource(R.string.home_see_all),
            onClick = onSeeAll,
            style = PillButtonStyle.Dark,
        )
    }
}

@Composable
private fun PillarsSection(pillars: List<PillarCardUi>, onOpenTrack: (String) -> Unit, onSeeAll: () -> Unit) {
    val colors = AppTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.home_pillars),
                style = AppTheme.type.h2.copy(fontSize = 17.sp),
                color = colors.ink,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            Text(
                text = stringResource(R.string.home_see_all),
                style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                color = colors.primary,
                modifier = Modifier
                    .clip(AppTheme.shapes.pill)
                    .clickable(role = Role.Button, onClick = onSeeAll)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
            )
        }
        pillars.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { pillar ->
                    PillarCard(
                        pillar = pillar,
                        onClick = { pillar.firstTrackId?.let(onOpenTrack) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PillarCard(pillar: PillarCardUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(AppTheme.shapes.circle)
                .background(colors.pillarTint(pillar.id)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(pillarIcon(pillar.id)),
                contentDescription = null,
                tint = colors.pillarInk(pillar.id),
                modifier = Modifier.size(20.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = pillar.name,
                style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
                color = colors.ink,
            )
            Text(
                text = pluralStringResource(R.plurals.home_track_count, pillar.trackCount, localizedNumber(pillar.trackCount)),
                style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
                color = colors.muted,
            )
        }
    }
}

private fun Greeting.textRes(): Int = when (this) {
    Greeting.MORNING -> R.string.greeting_morning
    Greeting.NOON -> R.string.greeting_noon
    Greeting.AFTERNOON -> R.string.greeting_afternoon
    Greeting.EVENING -> R.string.greeting_evening
    Greeting.NIGHT -> R.string.greeting_night
}
