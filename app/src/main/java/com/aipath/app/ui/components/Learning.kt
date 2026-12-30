package com.aipath.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.aipath.app.R
import com.aipath.app.ui.theme.AppTheme

private const val SELECT_ANIM_MS = 150
private val PLACEHOLDER = Regex("""\[[^\]]*]""")

/** Prompt text with every `[placeholder]` in bold [color], so users see what to replace. */
fun highlightPlaceholders(prompt: String, color: Color): AnnotatedString = buildAnnotatedString {
    var last = 0
    PLACEHOLDER.findAll(prompt).forEach { match ->
        append(prompt.substring(last, match.range.first))
        withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) {
            append(match.value)
        }
        last = match.range.last + 1
    }
    append(prompt.substring(last))
}

/** Small rounded info chip, e.g. "লেসন ৪", "৭ মিনিট". */
@Composable
fun InfoChip(
    text: String,
    modifier: Modifier = Modifier,
    container: Color = AppTheme.colors.surface,
    content: Color = AppTheme.colors.inkSoft,
    bold: Boolean = false,
) {
    Text(
        text = text,
        style = AppTheme.type.caption.copy(fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold),
        color = content,
        modifier = modifier
            .clip(AppTheme.shapes.pill)
            .background(container)
            .padding(horizontal = 11.dp, vertical = 5.dp),
    )
}

/** Lesson parts as equal segments: done/current = teal, later = grey (docs/design/Lesson.dc.html). */
@Composable
fun SegmentedProgress(
    total: Int,
    current: Int,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(total) { index ->
            val color by animateColorAsState(
                targetValue = if (index <= current) colors.primary else colors.divider,
                animationSpec = tween(SELECT_ANIM_MS),
                label = "segment$index",
            )
            Box(
                Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color),
            )
        }
    }
}

/**
 * Dark prompt card with copy and open buttons. `[placeholders]` are highlighted so the
 * user knows what to replace (BUILD_SPEC.md 4.6).
 */
@Composable
fun PromptCard(
    prompt: String,
    onCopy: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val highlighted = remember(prompt, colors) { highlightPlaceholders(prompt, colors.promptLabel) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.hero)
            .background(colors.promptCard)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_sparkle_small),
                contentDescription = null,
                tint = colors.promptLabel,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = stringResource(R.string.prompt_label),
                style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
                color = colors.promptLabel,
            )
        }
        Text(
            text = highlighted,
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal, lineHeight = 1.65.em),
            color = colors.onPromptCard,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PromptButton(
                text = stringResource(R.string.action_copy),
                icon = R.drawable.ic_copy,
                onClick = onCopy,
                container = Color.Transparent,
                content = colors.onPromptCard,
                outline = colors.promptOutline,
                modifier = Modifier.weight(1f),
            )
            PromptButton(
                text = stringResource(R.string.action_open_chatgpt),
                icon = R.drawable.ic_open_external,
                onClick = onOpen,
                container = colors.surface,
                content = colors.ink,
                outline = null,
                iconAfter = true,
                modifier = Modifier.weight(1.6f),
            )
        }
    }
}

@Composable
private fun PromptButton(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    container: Color,
    content: Color,
    outline: Color?,
    modifier: Modifier = Modifier,
    iconAfter: Boolean = false,
) {
    val shape = AppTheme.shapes.pill
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 46.dp)
            .clip(shape)
            .background(container)
            .then(if (outline != null) Modifier.border(1.dp, outline, shape) else Modifier)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val iconView = @Composable {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(16.dp),
            )
        }
        if (!iconAfter) iconView()
        Text(
            text = text,
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
            color = content,
        )
        if (iconAfter) iconView()
    }
}

/** Amber "Pro tip" card with a bulb icon (docs/design/Lesson.dc.html). */
@Composable
fun TipCard(
    title: String,
    tips: List<String>,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.card)
            .background(colors.streakTint)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(AppTheme.shapes.circle)
                .background(colors.surface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_bulb),
                contentDescription = null,
                tint = colors.streakInk,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = title,
                style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                color = colors.warmTitle,
            )
            tips.forEach { tip ->
                Text(
                    text = tip,
                    style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal, lineHeight = 1.55.em),
                    color = colors.warmBody,
                )
            }
        }
    }
}

/** Answer feedback after a quiz tap: mint for right, peach for wrong (icon + text, not colour alone). */
@Composable
fun FeedbackCard(
    correct: Boolean,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.card)
            .background(if (correct) colors.earnTint else colors.errorTint)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(AppTheme.shapes.circle)
                .background(if (correct) colors.primary else colors.error),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (correct) R.drawable.ic_check else R.drawable.ic_close),
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.size(if (correct) 16.dp else 14.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = AppTheme.type.title.copy(fontWeight = FontWeight.ExtraBold),
                color = if (correct) colors.primaryDark else colors.warmTitle,
            )
            if (body.isNotBlank()) {
                Text(
                    text = body,
                    style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal, lineHeight = 1.55.em),
                    color = if (correct) colors.earnBody else colors.warmTitle,
                )
            }
        }
    }
}

enum class QuizOptionState { Idle, Correct, Wrong, RevealedCorrect, Dimmed }

/** One answer option: white card, letter badge; after answering shows check/cross badges. */
@Composable
fun QuizOption(
    letter: String,
    text: String,
    state: QuizOptionState,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val shape = AppTheme.shapes.card
    val border by animateColorAsState(
        targetValue = when (state) {
            QuizOptionState.Correct, QuizOptionState.RevealedCorrect -> colors.primary
            QuizOptionState.Wrong -> colors.error
            else -> colors.surface
        },
        animationSpec = tween(SELECT_ANIM_MS),
        label = "quizOptionBorder",
    )
    val (badgeBg, badgeInk) = when (state) {
        QuizOptionState.Correct -> colors.primary to colors.onPrimary
        QuizOptionState.Wrong -> colors.error to colors.onPrimary
        QuizOptionState.RevealedCorrect -> colors.earnTint to colors.primaryDark
        else -> colors.bg to colors.inkSoft
    }
    val stateText = when (state) {
        QuizOptionState.Correct, QuizOptionState.RevealedCorrect -> stringResource(R.string.cd_answer_correct)
        QuizOptionState.Wrong -> stringResource(R.string.cd_answer_wrong)
        else -> null
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(2.dp, border, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { if (stateText != null) stateDescription = stateText }
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(AppTheme.shapes.circle)
                .background(badgeBg),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                QuizOptionState.Correct, QuizOptionState.RevealedCorrect, QuizOptionState.Wrong -> Icon(
                    painter = painterResource(
                        if (state == QuizOptionState.Wrong) R.drawable.ic_close else R.drawable.ic_check,
                    ),
                    contentDescription = null,
                    tint = badgeInk,
                    modifier = Modifier.size(16.dp),
                )
                else -> Text(
                    text = letter,
                    style = AppTheme.type.title.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                    color = badgeInk,
                )
            }
        }
        Text(
            text = text,
            style = AppTheme.type.title.copy(fontWeight = FontWeight.SemiBold, lineHeight = 1.5.em),
            color = if (state == QuizOptionState.Dimmed) colors.muted else colors.ink,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Small stat tile on the Done screen: big value, small label, tinted background. */
@Composable
fun StatTile(
    value: String,
    label: String,
    container: Color,
    valueColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(container)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 6.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = AppTheme.type.h2.copy(fontSize = 20.sp),
            color = valueColor,
        )
        Text(
            text = label,
            style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
            color = labelColor,
        )
    }
}

/** White rounded section card used inside lesson parts. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    container: Color = AppTheme.colors.surface,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.card)
            .background(container)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
    }
}
