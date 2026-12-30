package com.aipath.app.feature.soon

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.aipath.app.R
import com.aipath.app.data.prefs.UserPrefsRepository
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.theme.AppTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Phase 2 / Phase 3 features shown as "শীঘ্রই আসছে" in the demo (BUILD_SPEC.md 4.10, 4.12). */
enum class ComingSoon { Mentor, Premium }

data class InterestFlags(val mentor: Boolean = false, val premium: Boolean = false)

@HiltViewModel
class ComingSoonViewModel @Inject constructor(
    private val prefs: UserPrefsRepository,
) : ViewModel() {

    val flags: StateFlow<InterestFlags> = prefs.prefs
        .map { InterestFlags(it.mentorInterested, it.premiumInterested) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InterestFlags())

    fun setInterested(feature: ComingSoon, on: Boolean) {
        viewModelScope.launch {
            prefs.update {
                when (feature) {
                    ComingSoon.Mentor -> it.copy(mentorInterested = on)
                    ComingSoon.Premium -> it.copy(premiumInterested = on)
                }
            }
        }
    }
}

/** Bottom sheet: what is coming, what to do now, an "আমাকে জানাবেন" switch and "ঠিক আছে". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComingSoonSheet(
    feature: ComingSoon,
    onDismiss: () -> Unit,
    viewModel: ComingSoonViewModel = hiltViewModel(),
) {
    val flags by viewModel.flags.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val colors = AppTheme.colors
    val interested = when (feature) {
        ComingSoon.Mentor -> flags.mentor
        ComingSoon.Premium -> flags.premium
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(AppTheme.shapes.circle)
                    .background(if (feature == ComingSoon.Mentor) colors.earnTint else colors.streakTint),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(
                        if (feature == ComingSoon.Mentor) R.drawable.mascot_pathik else R.drawable.ic_sparkle_premium,
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(width = 56.dp, height = 64.dp),
                )
            }
            Text(
                text = stringResource(R.string.soon_badge),
                style = AppTheme.type.micro.copy(fontWeight = FontWeight.Bold),
                color = colors.streakStrong,
                modifier = Modifier
                    .clip(AppTheme.shapes.pill)
                    .background(colors.streakTint)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Text(
                text = stringResource(
                    if (feature == ComingSoon.Mentor) R.string.soon_mentor_title else R.string.soon_premium_title,
                ),
                style = AppTheme.type.h2,
                color = colors.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(
                    if (feature == ComingSoon.Mentor) R.string.soon_mentor_body else R.string.soon_premium_body,
                ),
                style = AppTheme.type.body,
                color = colors.inkSoft,
                textAlign = TextAlign.Center,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.bg)
                    .toggleable(
                        value = interested,
                        role = Role.Switch,
                        onValueChange = { viewModel.setInterested(feature, it) },
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.soon_notify_me),
                        style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
                        color = colors.ink,
                    )
                    Text(
                        text = stringResource(R.string.soon_notify_me_caption),
                        style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
                        color = colors.muted,
                    )
                }
                Switch(
                    checked = interested,
                    onCheckedChange = null,
                    colors = appSwitchColors(),
                )
            }
            PillButton(
                text = stringResource(R.string.action_ok),
                onClick = { scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() } },
                large = true,
            )
        }
    }
}

/** Switch colours from app tokens (used here and in Settings). */
@Composable
fun appSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = AppTheme.colors.onPrimary,
    checkedTrackColor = AppTheme.colors.primary,
    uncheckedThumbColor = AppTheme.colors.surface,
    uncheckedTrackColor = AppTheme.colors.outlineStrong,
    uncheckedBorderColor = AppTheme.colors.outlineStrong,
)
