package com.aipath.app.feature.prompts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.R
import com.aipath.app.data.content.PromptItem
import com.aipath.app.ui.components.AppSnackbarHost
import com.aipath.app.ui.components.ChoiceChip
import com.aipath.app.ui.components.CircleIconButton
import com.aipath.app.ui.components.PillButton
import com.aipath.app.ui.components.PillButtonStyle
import com.aipath.app.ui.components.highlightPlaceholders
import com.aipath.app.ui.theme.AppTheme
import com.aipath.app.ui.theme.pillarStrong
import com.aipath.app.ui.theme.pillarTint
import com.aipath.app.util.AiAppLauncher
import com.aipath.app.util.currentAppLocale
import kotlinx.coroutines.launch

private val Categories = listOf(
    null to R.string.prompts_all,
    "earn" to R.string.category_earn,
    "study" to R.string.category_study,
    "pro" to R.string.category_pro,
    "daily" to R.string.category_daily,
)

/** Route `prompts` (BUILD_SPEC.md 4.9, docs/design/Prompts.dc.html). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromptsScreen(viewModel: PromptsViewModel = hiltViewModel()) {
    val locale = currentAppLocale()
    LaunchedEffect(locale) { viewModel.setLocale(locale) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = AppTheme.colors

    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.prompt_copied)
    val openFailedMessage = stringResource(R.string.open_failed)
    fun show(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }

    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun copy(prompt: PromptItem) {
        AiAppLauncher.copy(context, prompt.body)
        viewModel.onPromptUsed()
        show(copiedMessage)
    }

    fun openIn(prompt: PromptItem, url: String) {
        viewModel.onPromptUsed()
        if (!AiAppLauncher.copyAndOpen(context, prompt.body, url)) show(openFailedMessage)
    }

    fun closeSheetThen(action: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            openId = null
            action()
        }
    }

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
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = AppTheme.spacing.navClearance),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.title_prompts),
                    style = AppTheme.type.h1.copy(fontSize = 24.sp),
                    color = colors.ink,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
                val savedOnly = state.filter.savedOnly
                val savedState = stringResource(if (savedOnly) R.string.action_saved else R.string.prompts_all)
                CircleIconButton(
                    icon = if (savedOnly) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark,
                    contentDescription = stringResource(R.string.cd_saved_prompts),
                    onClick = viewModel::toggleSavedOnly,
                    containerColor = if (savedOnly) colors.primary else colors.surface,
                    iconTint = if (savedOnly) colors.onPrimary else colors.ink,
                    modifier = Modifier.semantics { stateDescription = savedState },
                )
            }

            SearchField(value = state.filter.query, onValueChange = viewModel::setQuery)

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Categories.forEach { (id, label) ->
                    ChoiceChip(
                        text = stringResource(label),
                        selected = state.filter.category == id,
                        onToggle = { viewModel.setCategory(id) },
                    )
                }
            }

            if (state.filter.savedOnly) {
                Text(
                    text = stringResource(R.string.prompts_saved_title),
                    style = AppTheme.type.h2,
                    color = colors.ink,
                    modifier = Modifier.semantics { heading() },
                )
            }

            if (!state.loading && state.prompts.isEmpty()) {
                Text(
                    text = stringResource(
                        if (state.filter.savedOnly && state.filter.query.isBlank()) {
                            R.string.prompts_saved_empty
                        } else {
                            R.string.prompts_empty
                        },
                    ),
                    style = AppTheme.type.body,
                    color = colors.muted,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.prompts.forEach { prompt ->
                    PromptListCard(
                        prompt = prompt,
                        onOpen = { openId = prompt.id },
                        onCopy = { copy(prompt) },
                    )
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

    val open = openId?.let { id -> state.prompts.firstOrNull { it.id == id } }
    // The open prompt left the list (e.g. un-saved in the saved view): forget it.
    LaunchedEffect(open == null, openId, state.loading) {
        if (open == null && openId != null && !state.loading) openId = null
    }
    if (open != null) {
        ModalBottomSheet(
            onDismissRequest = { openId = null },
            sheetState = sheetState,
            containerColor = colors.surface,
        ) {
            PromptSheet(
                prompt = open,
                saved = open.id in state.saved,
                onCopy = { closeSheetThen { copy(open) } },
                onOpenChatGpt = { closeSheetThen { openIn(open, state.links.chatgpt) } },
                onOpenGemini = { closeSheetThen { openIn(open, state.links.gemini) } },
                onToggleSave = { viewModel.toggleBookmark(open.id) {} },
            )
        }
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit) {
    val colors = AppTheme.colors
    val focus = LocalFocusManager.current
    val description = stringResource(R.string.cd_search_prompts)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = AppTheme.type.label.copy(fontWeight = FontWeight.Normal, color = colors.ink),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(AppTheme.shapes.pill)
                    .background(colors.surface)
                    .padding(start = 16.dp, end = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = null,
                    tint = colors.muted,
                    modifier = Modifier.size(18.dp),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 14.dp),
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.prompts_search_hint),
                            style = AppTheme.type.label.copy(fontWeight = FontWeight.Normal),
                            color = colors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                }
                if (value.isNotEmpty()) {
                    CircleIconButton(
                        icon = R.drawable.ic_close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        onClick = { onValueChange("") },
                        containerColor = colors.bg,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
        },
    )
}

@Composable
private fun CategoryPill(category: String) {
    val colors = AppTheme.colors
    val label = Categories.firstOrNull { it.first == category }?.second ?: return
    Text(
        text = stringResource(label),
        style = AppTheme.type.micro.copy(fontWeight = FontWeight.Bold),
        color = colors.pillarStrong(category),
        modifier = Modifier
            .clip(AppTheme.shapes.pill)
            .background(colors.pillarTint(category))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun PromptListCard(prompt: PromptItem, onOpen: () -> Unit, onCopy: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.card)
            .background(colors.surface)
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { CategoryPill(prompt.category) }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(AppTheme.shapes.circle)
                    .background(colors.bg)
                    .clickable(role = Role.Button, onClick = onCopy),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_copy),
                    contentDescription = stringResource(R.string.cd_copy_prompt),
                    tint = colors.ink,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
        Text(
            text = prompt.title,
            style = AppTheme.type.title.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
            color = colors.ink,
        )
        Text(
            text = prompt.body,
            style = AppTheme.type.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 1.55.em),
            color = colors.muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PromptSheet(
    prompt: PromptItem,
    saved: Boolean,
    onCopy: () -> Unit,
    onOpenChatGpt: () -> Unit,
    onOpenGemini: () -> Unit,
    onToggleSave: () -> Unit,
) {
    val colors = AppTheme.colors
    val highlighted = remember(prompt.body, colors) { highlightPlaceholders(prompt.body, colors.primary) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CategoryPill(prompt.category)
        Text(
            text = prompt.title,
            style = AppTheme.type.h2,
            color = colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.bg)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = highlighted,
                style = AppTheme.type.body,
                color = colors.ink,
            )
            Text(
                text = stringResource(R.string.prompts_fields_hint),
                style = AppTheme.type.caption.copy(fontWeight = FontWeight.Normal),
                color = colors.muted,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SheetIconButton(
                text = stringResource(R.string.action_copy),
                icon = R.drawable.ic_copy,
                onClick = onCopy,
                modifier = Modifier.weight(1f),
            )
            SheetIconButton(
                text = stringResource(if (saved) R.string.action_saved else R.string.action_save),
                icon = if (saved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark,
                onClick = onToggleSave,
                highlighted = saved,
                modifier = Modifier.weight(1f),
            )
        }
        PillButton(
            text = stringResource(R.string.action_open_chatgpt),
            onClick = onOpenChatGpt,
            showArrow = true,
        )
        PillButton(
            text = stringResource(R.string.action_open_gemini),
            onClick = onOpenGemini,
            style = PillButtonStyle.Dark,
            showArrow = true,
        )
    }
}

@Composable
private fun SheetIconButton(
    text: String,
    icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val colors = AppTheme.colors
    val container = if (highlighted) colors.earnTint else colors.bg
    val content = if (highlighted) colors.primaryDark else colors.ink
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .clip(AppTheme.shapes.pill)
            .background(container)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            style = AppTheme.type.label.copy(fontWeight = FontWeight.Bold),
            color = content,
        )
    }
}
