package com.aipath.app.feature.progress

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.R
import com.aipath.app.domain.BadgeRules
import com.aipath.app.domain.ChartBar
import com.aipath.app.ui.components.ProgressBar
import com.aipath.app.ui.components.SegmentedToggle
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.ui.theme.pillarInk
import com.aipath.app.ui.theme.pillarTint
import com.aipath.app.util.currentAppLocale
import com.aipath.app.util.localizedNumber

private val BarMaxHeight = 108.dp
private val BarEmptyHeight = 6.dp

/** Route `progress` (BUILD_SPEC.md 4.11, docs/design/Progress.dc.html). */
@Composable
fun ProgressScreen(viewModel: ProgressViewModel = hiltViewModel()) {
    val locale = currentAppLocale()
    LaunchedEffect(locale) { viewModel.setLocale(locale) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = AppTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = AppTheme.spacing.navClearance),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.title_progress),
                style = AppTheme.type.h1.copy(fontSize = 24.sp),
                color = colors.ink,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            SegmentedToggle(
                options = listOf(stringResource(R.string.progress_week), stringResource(R.string.progress_month)),
                selectedIndex = if (state.period == Period.WEEK) 0 else 1,
                onSelect = { viewModel.setPeriod(if (it == 0) Period.WEEK else Period.MONTH) },
            )
        }
        if (!state.loading) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumberTile(
                    value = localizedNumber(state.totalXp),
                    label = stringResource(R.string.progress_total_xp),
                    modifier = Modifier.weight(1f),
                )
                NumberTile(
                    value = stringResource(R.string.minutes_short, localizedNumber(state.minutes)),
                    label = stringResource(
                        if (state.period == Period.WEEK) R.string.progress_this_week else R.string.progress_this_month,
                    ),
                    modifier = Modifier.weight(1f),
                )
                NumberTile(
                    value = stringResource(R.string.progress_lessons_value, localizedNumber(state.lessonsDone)),
                    label = stringResource(R.string.progress_lessons_done),
                    modifier = Modifier.weight(1f),
                )
            }

            ChartCard(state)
            PillarCard(state.pillars)
            BadgesSection(state.badges)
        }
    }
}

@Composable
private fun NumberTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(AppTheme.colors.surface)
            .semantics(mergeDescendants = true) {}
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = AppTheme.type.h2.copy(fontSize = 20.sp),
            color = AppTheme.colors.ink,
            maxLines = 1,
        )
        Text(
            text = label,
            style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
            color = AppTheme.colors.muted,
        )
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.hero)
            .background(AppTheme.colors.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        content()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = AppTheme.type.title.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
        color = AppTheme.colors.ink,
        modifier = Modifier.semantics { heading() },
    )
}

private val DayLabels = listOf(
    R.string.day_sat, R.string.day_sun, R.string.day_mon, R.string.day_tue,
    R.string.day_wed, R.string.day_thu, R.string.day_fri,
)

@Composable
private fun ChartCard(state: ProgressUiState) {
    val colors = AppTheme.colors
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionTitle(
                    stringResource(if (state.period == Period.WEEK) R.string.progress_chart_day else R.string.progress_chart_week),
                )
            }
            Text(
                text = stringResource(R.string.progress_chart_unit),
                style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
                color = colors.muted,
            )
        }
        val max = state.bars.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            state.bars.forEachIndexed { index, bar ->
                val label = when {
                    state.period == Period.WEEK && bar.isCurrent -> stringResource(R.string.day_today)
                    state.period == Period.WEEK -> stringResource(DayLabels[index])
                    else -> stringResource(
                        R.string.progress_range,
                        localizedNumber(bar.start.dayOfMonth),
                        localizedNumber(bar.end.dayOfMonth),
                    )
                }
                ChartColumn(bar = bar, max = max, label = label, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ChartColumn(bar: ChartBar, max: Int, label: String, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val empty = bar.minutes == 0
    val target = if (empty) BarEmptyHeight else BarMaxHeight * (bar.minutes.toFloat() / max)
    val height by animateDpAsState(
        targetValue = target.coerceAtLeast(BarEmptyHeight),
        animationSpec = tween(500),
        label = "barHeight",
    )
    val barColor: Color = when {
        empty -> colors.surfaceMuted
        bar.isCurrent -> colors.primary
        else -> colors.earnTint
    }
    val textColor = if (bar.isCurrent) colors.primary else colors.muted
    val textWeight = if (bar.isCurrent) FontWeight.Bold else FontWeight.Normal
    val description = stringResource(R.string.cd_chart_bar, label, localizedNumber(bar.minutes))
    Column(
        modifier = modifier
            .height(BarMaxHeight + 44.dp)
            .semantics(mergeDescendants = true) { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
    ) {
        Text(
            text = if (empty) stringResource(R.string.progress_zero) else localizedNumber(bar.minutes),
            style = AppTheme.type.micro.copy(fontWeight = textWeight),
            color = textColor,
            maxLines = 1,
        )
        // Bar drawn on a Canvas (BUILD_SPEC.md 4.11: no chart library).
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(height),
        ) {
            val radius = minOf(12.dp.toPx(), size.height / 2f, size.width / 2f)
            drawRoundRect(color = barColor, cornerRadius = CornerRadius(radius, radius))
        }
        Text(
            text = label,
            style = AppTheme.type.micro.copy(fontWeight = textWeight),
            color = textColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun PillarCard(pillars: List<PillarProgressUi>) {
    val colors = AppTheme.colors
    SectionCard {
        SectionTitle(stringResource(R.string.progress_by_pillar))
        if (pillars.isEmpty()) {
            Text(
                text = stringResource(R.string.progress_no_pillar),
                style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal),
                color = colors.muted,
            )
        }
        pillars.forEach { pillar ->
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row {
                    Text(
                        text = pillar.name,
                        style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                        color = colors.ink,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(
                            R.string.progress_pillar_lessons,
                            localizedNumber(pillar.done),
                            localizedNumber(pillar.total),
                        ),
                        style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
                        color = colors.muted,
                    )
                }
                ProgressBar(
                    progress = if (pillar.total == 0) 0f else pillar.done.toFloat() / pillar.total,
                    trackColor = colors.pillarTint(pillar.id),
                    fillColor = colors.pillarInk(pillar.id),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BadgesSection(badges: List<String>) {
    val colors = AppTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.progress_badges),
            style = AppTheme.type.h2.copy(fontSize = 17.sp),
            color = colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        if (badges.isEmpty()) {
            Text(
                text = stringResource(R.string.progress_no_badges),
                style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal),
                color = colors.muted,
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                badges.forEach { BadgeChip(it) }
            }
        }
    }
}

@Composable
private fun BadgeChip(badgeId: String) {
    val colors = AppTheme.colors
    val isStreak = badgeId.startsWith("streak_")
    val name = when (badgeId) {
        BadgeRules.FIRST_LESSON -> stringResource(R.string.badge_first_lesson)
        BadgeRules.STREAK_3 -> stringResource(R.string.badge_streak, localizedNumber(3))
        BadgeRules.STREAK_5 -> stringResource(R.string.badge_streak, localizedNumber(5))
        BadgeRules.STREAK_7 -> stringResource(R.string.badge_streak, localizedNumber(7))
        BadgeRules.FIRST_PROMPT -> stringResource(R.string.badge_first_prompt)
        BadgeRules.FIRST_OFFER -> stringResource(R.string.badge_first_offer)
        BadgeRules.TRACK_DONE -> stringResource(R.string.badge_track_done)
        else -> badgeId
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(if (isStreak) colors.streakTint else colors.studyTint)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isStreak) {
            Image(
                painter = painterResource(R.drawable.ic_flame),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_medal),
                contentDescription = null,
                tint = colors.studyInk,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = name,
            style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
            color = if (isStreak) colors.warmBody else colors.studyBody,
        )
    }
}
