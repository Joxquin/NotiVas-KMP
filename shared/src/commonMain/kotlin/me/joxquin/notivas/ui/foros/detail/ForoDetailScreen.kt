package me.joxquin.notivas.ui.foros.detail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.joxquin.notivas.util.DateTimeUtil
import me.joxquin.notivas.data.local.AppThemeStyle
import me.joxquin.notivas.ui.components.BackHandler
import me.joxquin.notivas.ui.foros.ForosViewModel
import me.joxquin.notivas.ui.foros.detail.components.ForoCopilotAssistantSheet
import me.joxquin.notivas.ui.foros.detail.components.ForoDetailConsignaCard
import me.joxquin.notivas.ui.foros.detail.components.ForoDetailEditorSection
import me.joxquin.notivas.ui.foros.detail.components.ForoDetailHeroCard
import me.joxquin.notivas.ui.foros.detail.components.ForoDetailRepliesSection
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.GlassTransformPopup
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import me.joxquin.notivas.ui.components.miuix.BackNavigationIcon
import me.joxquin.notivas.ui.components.miuix.MiuixBlurredBar
import me.joxquin.notivas.ui.components.miuix.MiuixPageTopAppBar
import me.joxquin.notivas.ui.components.miuix.miuixBackdropModifier
import me.joxquin.notivas.ui.components.miuix.miuixPageContentPadding
import me.joxquin.notivas.ui.components.miuix.miuixPageScrollModifiers
import me.joxquin.notivas.ui.components.miuix.rememberMiuixBlurBackdrop
import me.joxquin.notivas.ui.components.miuix.shortenCourseSubtitle
import androidx.compose.foundation.layout.fillMaxHeight
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForoDetailScreen(
    viewModel: ForosViewModel,
    onBack: () -> Unit,
    themeStyle: AppThemeStyle = AppThemeStyle.MATERIAL,
    lazyListState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = false, onBack = onBack)

    val uiState by viewModel.uiState.collectAsState()
    val currentTopic = uiState.selectedDiscussion
    var retainedTopic by remember { mutableStateOf(currentTopic) }
    if (currentTopic != null) {
        retainedTopic = currentTopic
    }
    val topic = currentTopic ?: retainedTopic
    if (topic == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.CircularProgressIndicator(
                color = if (themeStyle == AppThemeStyle.MIUIX) {
                    top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }
        return
    }

    var showCopilotAssistant by remember { mutableStateOf(false) }

    val isExpired = remember(topic) {
        val nowMs = DateTimeUtil.nowEpochMillis()
        val dueStr = topic.assignment?.dueAt ?: topic.lockAt ?: topic.assignment?.lockAt
        if (topic.locked == true) {
            true
        } else if (dueStr != null) {
            val epochMs = DateTimeUtil.parseIsoToComponents(dueStr)?.epochMillis
            if (epochMs != null) nowMs > epochMs else false
        } else {
            false
        }
    }

    val isScrolled by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 40
        }
    }

    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0

    // Auto-scroll suave hacia el editor de respuesta al abrir el teclado virtual
    LaunchedEffect(isImeVisible) {
        if (isImeVisible) {
            lazyListState.animateScrollToItem(index = 3, scrollOffset = -20)
        }
    }

    val backdrop = if (themeStyle == AppThemeStyle.MIUIX) rememberMiuixBlurBackdrop() else null
    val uriHandler = LocalUriHandler.current
    val clipboardManager = LocalClipboardManager.current
    val forumUrl = topic.htmlUrl?.takeIf { it.isNotBlank() }
    val onOpenCanvas: () -> Unit = {
        forumUrl?.let { url ->
            me.joxquin.notivas.util.CanvasDeepLinkHandler.openCanvasUrl(url)
        }
    }

    if (themeStyle == AppThemeStyle.MIUIX) {
        val scrollBehavior = MiuixScrollBehavior()
        val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
        val menuAnchor = rememberGlassPopupAnchor()
        var showMenu by remember { mutableStateOf(false) }

        Box(modifier = modifier.fillMaxSize()) {
            top.yukonga.miuix.kmp.basic.Scaffold(
                popupHost = {},
                topBar = {
                    MiuixBlurredBar(
                        backdrop = backdrop,
                        scrollBehavior = scrollBehavior
                    ) {
                        MiuixPageTopAppBar(
                            title = stringResource(Res.string.foro_detail_title),
                            subtitle = shortenCourseSubtitle(topic.courseName ?: "Canvas LMS"),
                            scrollBehavior = scrollBehavior,
                            navigationIcon = {
                                BackNavigationIcon(onClick = onBack)
                            },
                            actions = {
                                if (forumUrl != null) {
                                    GlassIconButton(
                                        onClick = { showMenu = true },
                                        backdrop = backdrop,
                                        modifier = Modifier.glassPopupAnchor(
                                            anchor = menuAnchor,
                                            cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                                        ),
                                    ) {
                                        top.yukonga.miuix.kmp.basic.Icon(
                                            imageVector = MiuixIcons.Symbol.More.toImageVector(),
                                            contentDescription = stringResource(Res.string.assignment_detail_tab_options),
                                            modifier = Modifier.size(28.dp).glassPopupAnchorContent(menuAnchor),
                                            tint = MiuixTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
            ) { innerPadding ->
            val contentPadding = miuixPageContentPadding(
                innerPadding = innerPadding,
                extraBottom = if (imeBottom > 0.dp) 24.dp else 16.dp
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .miuixBackdropModifier(backdrop)
            ) {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .miuixPageScrollModifiers(scrollBehavior),
                    contentPadding = contentPadding,
                    overscrollEffect = null,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                // 1. Encabezado Hero del Foro
                item(key = "foro_hero") {
                    ForoDetailHeroCard(
                        topic = topic,
                        themeStyle = themeStyle
                    )
                }

                // 2. Consigna Oficial y Rúbrica Colapsable
                item(key = "foro_consigna") {
                    ForoDetailConsignaCard(
                        topic = topic,
                        themeStyle = themeStyle
                    )
                }

                // 3. Aportes de Compañeros
                item(key = "foro_replies") {
                    ForoDetailRepliesSection(
                        replies = uiState.selectedDiscussionReplies,
                        isLoading = uiState.isLoadingReplies,
                        totalRepliesCount = topic.discussionSubentryCount ?: 0,
                        themeStyle = themeStyle,
                        currentUserId = uiState.userProfile?.id,
                        currentUserName = uiState.userProfile?.name
                    )
                }

                // 4. Editor de Respuesta y Asistencia Copilot
                item(key = "foro_editor") {
                    ForoDetailEditorSection(
                        topic = topic,
                        draftText = uiState.currentDraft,
                        onDraftChange = { viewModel.updateDraft(it) },
                        onSaveDraft = { viewModel.saveDraft() },
                        isDraftSaved = uiState.isDraftSavedMessage,
                        isExpired = isExpired,
                        isPublishing = uiState.isPublishing,
                        onPublishToCanvas = { viewModel.publishForumReply(topic) },
                        onOpenCopilotAssistant = {
                            showCopilotAssistant = true
                            if (uiState.copilotStrategy == null && !uiState.isGeneratingCopilot && uiState.copilotErrorMessage == null) {
                                viewModel.generateCopilotStrategy(topic)
                            }
                        },
                        themeStyle = themeStyle
                    )
                }

                if (uiState.publishSuccessMessage) {
                    item(key = "foro_pub_success") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(Res.string.foro_publish_success),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                if (uiState.publishErrorMessage != null) {
                    item(key = "foro_pub_error") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.publishErrorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(16.dp))
                }
            }

            VerticalScrollBar(
                    adapter = rememberScrollBarAdapter(lazyListState),
                    modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                    trackPadding = contentPadding
                )
            }
        }

            if (forumUrl != null) {
                GlassTransformPopup(
                    show = showMenu,
                    onDismissRequest = { showMenu = false },
                    anchor = menuAnchor,
                    backdrop = backdrop,
                    anchorContent = {
                        top.yukonga.miuix.kmp.basic.Icon(
                            imageVector = MiuixIcons.Symbol.More.toImageVector(),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    },
                    gap = 0.dp,
                ) {
                    GlassPopupItem(
                        text = stringResource(Res.string.task_menu_copy_canvas_link),
                        icon = Icons.Default.ContentCopy,
                        onClick = {
                            showMenu = false
                            clipboardManager.setText(AnnotatedString(forumUrl))
                        }
                    )
                    GlassPopupItem(
                        text = stringResource(Res.string.task_menu_open_canvas),
                        icon = Icons.Default.Language,
                        onClick = {
                            showMenu = false
                            onOpenCanvas()
                        }
                    )
                }
            }
        }
    } else {
        // Material Design 3
        val topAppBarContainerColor by animateColorAsState(
            targetValue = if (isScrolled) {
                MaterialTheme.colorScheme.surfaceContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
            animationSpec = tween(durationMillis = 250),
            label = "foroDetailMaterialTopBarColor"
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Forum,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(Res.string.foro_detail_title),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = shortenCourseSubtitle(topic.courseName ?: "Canvas"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.back),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    actions = {
                        if (forumUrl != null) {
                            var menuExpanded by remember { mutableStateOf(false) }

                            Box {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = stringResource(Res.string.assignment_detail_tab_options),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(Res.string.task_menu_copy_canvas_link)) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            clipboardManager.setText(AnnotatedString(forumUrl))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(Res.string.task_menu_open_canvas)) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.OpenInBrowser,
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onOpenCanvas()
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = topAppBarContainerColor,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            },
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = modifier
                .fillMaxSize()
                .imePadding()
        ) { paddingValues ->
            val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = paddingValues.calculateTopPadding() + 8.dp,
                    bottom = if (imeBottom > 0.dp) 24.dp else 120.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Encabezado Hero del Foro
                item(key = "foro_hero") {
                    ForoDetailHeroCard(
                        topic = topic,
                        themeStyle = themeStyle
                    )
                }

                // 2. Consigna Oficial y Rúbrica Colapsable
                item(key = "foro_consigna") {
                    ForoDetailConsignaCard(
                        topic = topic,
                        themeStyle = themeStyle
                    )
                }

                // 3. Aportes de Compañeros
                item(key = "foro_replies") {
                    ForoDetailRepliesSection(
                        replies = uiState.selectedDiscussionReplies,
                        isLoading = uiState.isLoadingReplies,
                        totalRepliesCount = topic.discussionSubentryCount ?: 0,
                        themeStyle = themeStyle,
                        currentUserId = uiState.userProfile?.id,
                        currentUserName = uiState.userProfile?.name
                    )
                }

                // 4. Editor de Respuesta y Asistencia Copilot
                item(key = "foro_editor") {
                    ForoDetailEditorSection(
                        topic = topic,
                        draftText = uiState.currentDraft,
                        onDraftChange = { viewModel.updateDraft(it) },
                        onSaveDraft = { viewModel.saveDraft() },
                        isDraftSaved = uiState.isDraftSavedMessage,
                        isExpired = isExpired,
                        isPublishing = uiState.isPublishing,
                        onPublishToCanvas = { viewModel.publishForumReply(topic) },
                        onOpenCopilotAssistant = {
                            showCopilotAssistant = true
                            if (uiState.copilotStrategy == null && !uiState.isGeneratingCopilot && uiState.copilotErrorMessage == null) {
                                viewModel.generateCopilotStrategy(topic)
                            }
                        },
                        themeStyle = themeStyle
                    )
                }

                if (uiState.publishSuccessMessage) {
                    item(key = "foro_pub_success_m3") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(Res.string.foro_publish_success),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                if (uiState.publishErrorMessage != null) {
                    item(key = "foro_pub_error_m3") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.publishErrorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    // Modal Bottom Sheet de Copilot IA
    ForoCopilotAssistantSheet(
        show = showCopilotAssistant,
        topic = topic,
        strategy = uiState.copilotStrategy,
        isGenerating = uiState.isGeneratingCopilot,
        errorMessage = uiState.copilotErrorMessage,
        activeModelName = uiState.activeCopilotModel,
        onDismiss = { showCopilotAssistant = false },
        onGenerate = { toneModifier ->
            viewModel.generateCopilotStrategy(topic, toneModifier)
        },
        onInsertDraft = { suggestion ->
            viewModel.applyCopilotSuggestion(suggestion)
            showCopilotAssistant = false
        },
        themeStyle = themeStyle,
        backdrop = backdrop
    )
}
