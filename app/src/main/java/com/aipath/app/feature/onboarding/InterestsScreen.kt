package com.aipath.app.feature.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.R
import com.aipath.app.data.content.InterestIds
import com.aipath.app.ui.components.ChoiceChip
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.SelectableCard
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.util.localizedNumber

/** Route `onboarding/interests` (BUILD_SPEC.md 4.3, docs/design/Interests.dc.html). */
@Composable
fun InterestsScreen(
    onBack: () -> Unit,
    onFinish: () -> Unit,
    viewModel: InterestsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showPermissionReason by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> viewModel.finish(reminderEnabled = granted, onSaved = onFinish) }

    fun onCtaClick() {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            showPermissionReason = true
        } else {
            viewModel.finish(reminderEnabled = true, onSaved = onFinish)
        }
    }

    OnboardingScaffold(
        progress = 1f,
        stepLabel = stringResource(R.string.step_of, localizedNumber(2), localizedNumber(2)),
        onBack = onBack,
        cta = {
            PillButton(
                text = stringResource(R.string.action_build_path),
                onClick = { onCtaClick() },
                large = true,
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(R.string.interests_title),
                style = AppTheme.type.h1,
                color = AppTheme.colors.ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.interests_caption),
                style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal),
                color = AppTheme.colors.muted,
            )
        }
        InterestChips(selected = state.selected, onToggle = viewModel::toggle)
        DailyTime(selectedMinutes = state.dailyMinutes, onSelect = viewModel::setDailyMinutes)
        ReminderNote()
    }

    if (showPermissionReason) {
        AlertDialog(
            onDismissRequest = { showPermissionReason = false },
            text = {
                Text(
                    text = stringResource(R.string.notif_permission_reason),
                    style = AppTheme.type.body,
                    color = AppTheme.colors.ink,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionReason = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }) {
                    Text(stringResource(R.string.notif_permission_allow), style = AppTheme.type.label)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPermissionReason = false
                    viewModel.finish(reminderEnabled = false, onSaved = onFinish)
                }) {
                    Text(stringResource(R.string.notif_permission_later), style = AppTheme.type.label)
                }
            },
            containerColor = AppTheme.colors.surface,
            shape = AppTheme.shapes.card,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InterestChips(selected: Set<String>, onToggle: (String, Boolean) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        InterestIds.all.forEach { id ->
            ChoiceChip(
                text = stringResource(interestLabel(id)),
                selected = id in selected,
                onToggle = { on -> onToggle(id, on) },
            )
        }
    }
}

@Composable
private fun DailyTime(selectedMinutes: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.interests_time_title),
            style = AppTheme.type.h2,
            color = AppTheme.colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            listOf(
                5 to R.string.minutes_light,
                10 to R.string.minutes_regular,
                15 to R.string.minutes_serious,
            ).forEach { (minutes, label) ->
                SelectableCard(
                    selected = minutes == selectedMinutes,
                    onClick = { onSelect(minutes) },
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = 0.dp,
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = localizedNumber(minutes),
                            style = AppTheme.type.h2.copy(fontSize = 20.sp),
                            color = AppTheme.colors.ink,
                        )
                        Text(
                            text = stringResource(label),
                            style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
                            color = AppTheme.colors.muted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderNote() {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(AppTheme.shapes.circle)
                .background(colors.streakTint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_bell),
                contentDescription = null,
                tint = colors.streakInk,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = stringResource(R.string.reminder_note),
            style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 1.5.em),
            color = colors.inkSoft,
            modifier = Modifier.weight(1f),
        )
    }
}

@StringRes
private fun interestLabel(id: String): Int = when (id) {
    "video" -> R.string.interest_video
    "design" -> R.string.interest_design
    "writing" -> R.string.interest_writing
    "freelance" -> R.string.interest_freelance
    "marketing" -> R.string.interest_marketing
    "web" -> R.string.interest_web
    "business" -> R.string.interest_business
    "study" -> R.string.interest_study
    "english" -> R.string.interest_english
    "teaching" -> R.string.interest_teaching
    "office" -> R.string.interest_office
    "safety" -> R.string.interest_safety
    else -> error("No label for interest '$id'")
}
