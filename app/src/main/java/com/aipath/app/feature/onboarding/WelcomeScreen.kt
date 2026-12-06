package com.aipath.app.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipath.app.R
import com.aipath.app.data.content.AppLocale
import com.aipath.app.ui.components.SegmentedToggle
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.util.AppLanguage
import com.aipath.app.util.currentAppLocale

/** Route `welcome` (BUILD_SPEC.md 4.1, docs/design/Main.dc.html). */
@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .safeDrawingPadding()
            .padding(AppTheme.spacing.screenPaddingTight),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TopBar()

        // Hero card fills the space left by the bottom card; the art sits on its bottom edge.
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 120.dp)
                .fillMaxWidth()
                .clip(AppTheme.shapes.heroLarge)
                .background(colors.surface),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Image(
                painter = painterResource(R.drawable.hero_welcome),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomCenter,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        BottomCard(onStart = onStart)
    }
}

@Composable
private fun TopBar() {
    val colors = AppTheme.colors
    val locale = currentAppLocale()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_logo_path),
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = stringResource(R.string.app_name),
                style = AppTheme.type.title.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
                color = colors.ink,
            )
        }
        SegmentedToggle(
            options = listOf(stringResource(R.string.lang_bn), stringResource(R.string.lang_en)),
            selectedIndex = if (locale == AppLocale.BN) 0 else 1,
            onSelect = { index -> AppLanguage.set(if (index == 0) AppLocale.BN else AppLocale.EN) },
            groupDescription = stringResource(R.string.cd_language),
        )
    }
}

@Composable
private fun BottomCard(onStart: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.heroLarge)
            .background(colors.surface)
            .padding(start = 22.dp, end = 22.dp, top = 26.dp, bottom = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.welcome_title),
            style = AppTheme.type.display,
            color = colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.welcome_body),
            style = AppTheme.type.body,
            color = colors.muted,
            textAlign = TextAlign.Center,
        )
        PageDots(modifier = Modifier.padding(vertical = 4.dp))
        StartButton(onClick = onStart)
        Text(
            text = stringResource(R.string.welcome_caption),
            style = AppTheme.type.caption.copy(fontSize = 13.sp),
            color = colors.muted,
        )
    }
}

@Composable
private fun PageDots(modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .size(width = 22.dp, height = 6.dp)
                .clip(AppTheme.shapes.pill)
                .background(colors.primary),
        )
        repeat(2) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(AppTheme.shapes.circle)
                    .background(colors.dotInactive),
            )
        }
    }
}

/** 64dp pill: teal arrow circle, label, three fading chevrons. Tap starts (swipe not needed). */
@Composable
private fun StartButton(onClick: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(AppTheme.shapes.pill)
            .background(colors.bg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(AppTheme.shapes.circle)
                .background(colors.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_forward),
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = stringResource(R.string.action_start),
            style = AppTheme.type.title,
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
        Image(
            painter = painterResource(R.drawable.ic_chevrons),
            contentDescription = null,
            modifier = Modifier.padding(end = 14.dp),
        )
    }
}
