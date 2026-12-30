package com.aipath.app.feature.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.R
import com.aipath.app.data.content.AppLocale
import com.aipath.app.data.prefs.UserPrefs
import com.aipath.app.data.reminders.ReminderWorker
import com.aipath.app.domain.Greeting
import com.aipath.app.feature.soon.appSwitchColors
import com.aipath.app.ui.components.AppSnackbarHost
import com.aipath.app.ui.components.CircleIconButton
import com.aipath.app.ui.components.SegmentedToggle
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.util.AiAppLauncher
import com.aipath.app.util.AppLanguage
import com.aipath.app.util.BanglaNumbers
import com.aipath.app.util.ShareText
import com.aipath.app.util.currentAppLocale
import com.aipath.app.util.localizedNumber
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Route `settings` (BUILD_SPEC.md 4.13): a simple list, no design board. */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenPremium: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.prefs
    val colors = AppTheme.colors
    val context = LocalContext.current
    val locale = currentAppLocale()

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun show(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }

    // Re-checked every time the screen comes back (e.g. from the system settings).
    var canNotify by remember { mutableStateOf(ReminderWorker.canNotify(context)) }
    LifecycleResumeEffect(Unit) {
        canNotify = ReminderWorker.canNotify(context)
        onPauseOrDispose { }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        canNotify = ReminderWorker.canNotify(context)
        if (!granted) openNotificationSettings(context)
    }
    fun askForNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openNotificationSettings(context)
        }
    }

    val feedbackMissing = stringResource(R.string.settings_feedback_missing)
    val openFailed = stringResource(R.string.open_failed)
    val shareText = stringResource(R.string.settings_share_text)
    var aboutOpen by rememberSaveable { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleIconButton(
                    icon = R.drawable.ic_arrow_back,
                    contentDescription = stringResource(R.string.cd_back),
                    onClick = onBack,
                )
                Text(
                    text = stringResource(R.string.title_settings),
                    style = AppTheme.type.h1.copy(fontSize = 24.sp),
                    color = colors.ink,
                    modifier = Modifier.semantics { heading() },
                )
            }

            SectionLabel(stringResource(R.string.settings_profile))
            SettingsCard {
                if (state.loaded) NameField(initial = prefs.name, onChange = viewModel::setName)
                Divider()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RowTitle(stringResource(R.string.settings_language))
                    SegmentedToggle(
                        options = listOf(stringResource(R.string.lang_bn), stringResource(R.string.lang_en)),
                        selectedIndex = if (locale == AppLocale.BN) 0 else 1,
                        onSelect = { AppLanguage.set(if (it == 0) AppLocale.BN else AppLocale.EN) },
                        groupDescription = stringResource(R.string.cd_language),
                    )
                }
            }

            SectionLabel(stringResource(R.string.settings_learning))
            SettingsCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RowTitle(stringResource(R.string.settings_daily_goal))
                    SegmentedToggle(
                        options = UserPrefs.DAILY_MINUTE_OPTIONS.map {
                            stringResource(R.string.settings_goal_option, localizedNumber(it))
                        },
                        selectedIndex = UserPrefs.DAILY_MINUTE_OPTIONS.indexOf(prefs.dailyMinutes).coerceAtLeast(0),
                        onSelect = { viewModel.setDailyMinutes(UserPrefs.DAILY_MINUTE_OPTIONS[it]) },
                        modifier = Modifier.selectableGroup(),
                    )
                }
                Divider()
                SwitchRow(
                    title = stringResource(R.string.settings_reminder),
                    checked = prefs.reminderEnabled,
                    onChange = { on ->
                        viewModel.setReminderEnabled(on)
                        if (on && !canNotify) askForNotifications()
                    },
                )
                AnimatedVisibility(visible = prefs.reminderEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ClickRow(
                            title = stringResource(R.string.settings_reminder_time),
                            value = reminderTimeText(prefs.reminderTimeMinutes, locale == AppLocale.BN),
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute -> viewModel.setReminderTime(hour * 60 + minute) },
                                    prefs.reminderTimeMinutes / 60,
                                    prefs.reminderTimeMinutes % 60,
                                    DateFormat.is24HourFormat(context),
                                ).show()
                            },
                        )
                        if (!canNotify) {
                            NotificationsOffCard(onTurnOn = { askForNotifications() })
                        }
                    }
                }
            }

            SectionLabel(stringResource(R.string.settings_more))
            SettingsCard {
                ClickRow(title = stringResource(R.string.settings_premium), onClick = onOpenPremium)
                Divider()
                ClickRow(
                    title = stringResource(R.string.settings_feedback),
                    onClick = {
                        val url = state.feedbackUrl.trim()
                        when {
                            !url.startsWith("http") -> show(feedbackMissing)
                            !AiAppLauncher.openUrl(context, url) -> show(openFailed)
                            else -> Unit
                        }
                    },
                )
                Divider()
                ClickRow(
                    title = stringResource(R.string.settings_share),
                    onClick = { ShareText.share(context, shareText) },
                )
                Divider()
                ClickRow(
                    title = stringResource(R.string.settings_about),
                    onClick = { aboutOpen = !aboutOpen },
                )
                AnimatedVisibility(visible = aboutOpen) {
                    Text(
                        text = stringResource(R.string.settings_about_body),
                        style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal),
                        color = colors.inkSoft,
                    )
                }
            }

            Text(
                text = stringResource(R.string.settings_version, appVersion(context)),
                style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
                color = colors.muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
        }
        AppSnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(bottom = 16.dp),
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = AppTheme.type.caption.copy(fontWeight = FontWeight.Bold),
        color = AppTheme.colors.muted,
        modifier = Modifier
            .padding(start = 4.dp, top = 8.dp)
            .semantics { heading() },
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.card)
            .background(AppTheme.colors.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

@Composable
private fun Divider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .heightIn(min = 1.dp, max = 1.dp)
            .background(AppTheme.colors.divider),
    )
}

@Composable
private fun RowTitle(text: String) {
    Text(
        text = text,
        style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
        color = AppTheme.colors.ink,
    )
}

@Composable
private fun NameField(initial: String, onChange: (String) -> Unit) {
    val colors = AppTheme.colors
    val focus = LocalFocusManager.current
    var text by rememberSaveable { mutableStateOf(initial) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        RowTitle(stringResource(R.string.settings_name))
        BasicTextField(
            value = text,
            onValueChange = {
                text = it.take(SettingsViewModel.MAX_NAME)
                onChange(text)
            },
            singleLine = true,
            textStyle = AppTheme.type.label.copy(fontWeight = FontWeight.Normal, color = colors.ink),
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.bg)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.settings_name_hint),
                            style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal),
                            color = colors.muted,
                        )
                    }
                    inner()
                }
            },
        )
        Text(
            text = stringResource(R.string.settings_name_caption),
            style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
            color = colors.muted,
        )
    }
}

@Composable
private fun SwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
            color = AppTheme.colors.ink,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = null, colors = appSwitchColors())
    }
}

@Composable
private fun ClickRow(title: String, onClick: () -> Unit, value: String? = null) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
        if (value != null) {
            Text(
                text = value,
                style = AppTheme.type.label,
                color = colors.primary,
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_arrow_forward),
            contentDescription = null,
            tint = colors.muted,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun NotificationsOffCard(onTurnOn: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.streakTint)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_notifications_off),
            style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
            color = colors.warmBody,
        )
        Text(
            text = stringResource(R.string.settings_turn_on_notifications),
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
            color = colors.warmTitle,
            modifier = Modifier
                .clip(AppTheme.shapes.pill)
                .background(colors.surface)
                .clickable(role = Role.Button, onClick = onTurnOn)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

/** "সন্ধ্যা ৮:০০" in Bangla, "8:00 PM" in English. */
@Composable
private fun reminderTimeText(minutesOfDay: Int, isBangla: Boolean): String {
    val hour = minutesOfDay / 60
    val minute = minutesOfDay % 60
    if (!isBangla) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        return SimpleDateFormat("h:mm a", Locale.ENGLISH).format(calendar.time)
    }
    val period = when (Greeting.forHour(hour)) {
        Greeting.MORNING -> R.string.time_morning
        Greeting.NOON -> R.string.time_noon
        Greeting.AFTERNOON -> R.string.time_afternoon
        Greeting.EVENING -> R.string.time_evening
        Greeting.NIGHT -> R.string.time_night
    }
    val hour12 = if (hour % 12 == 0) 12 else hour % 12
    return stringResource(
        R.string.reminder_time_bn,
        stringResource(period),
        BanglaNumbers.format(hour12),
        BanglaNumbers.toBanglaDigits(String.format(Locale.ROOT, "%02d", minute)),
    )
}

private fun openNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
    }
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

@Suppress("DEPRECATION")
private fun appVersion(context: Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
