package me.joxquin.notivas.ui.copilot

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import me.joxquin.notivas.data.local.CopilotProvider
import me.joxquin.notivas.data.model.CanvasDiscussionTopic
import me.joxquin.notivas.ui.components.aura.MonetAuraBackground
import me.joxquin.notivas.ui.components.miuix.glassSearchBarTransition
import me.joxquin.notivas.ui.components.miuix.rememberGlassSearchBarAlpha
import me.joxquin.notivas.ui.components.miuix.rememberGlassSearchTitleAlpha
import me.joxquin.notivas.ui.copilot.components.CopilotCustomInstructionsDialog
import me.joxquin.notivas.ui.copilot.components.CopilotHeaderBar
import me.joxquin.notivas.ui.copilot.components.CopilotHistoryOverlay
import me.joxquin.notivas.ui.copilot.components.CopilotInputBar
import me.joxquin.notivas.ui.copilot.components.CopilotMentionPopup
import me.joxquin.notivas.ui.copilot.components.CopilotMessageList
import me.joxquin.notivas.ui.copilot.components.CopilotModelPickerDialog
import me.joxquin.notivas.ui.copilot.components.CopilotProviderPickerDialog
import me.joxquin.notivas.ui.copilot.components.CopilotQuickChipsRow
import me.joxquin.notivas.ui.copilot.components.CopilotWarningBanner
import me.joxquin.notivas.ui.copilot.components.resolveModelLabel
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Create
import top.yukonga.miuix.kmp.icon.symbol.Tune
import me.joxquin.notivas.ui.components.miuix.MiuixBlurredBar
import me.joxquin.notivas.ui.components.miuix.MiuixPageTopAppBar
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.glass.GlassSecondaryPopup
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.GlassTransformPopup
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.layout.CascadingPopupDefaults
import me.joxquin.notivas.ui.copilot.components.OPENROUTER_MODELS
import me.joxquin.notivas.ui.copilot.components.GOOGLE_AI_STUDIO_MODELS
import me.joxquin.notivas.ui.components.miuix.rememberMiuixBlurBackdrop
import me.joxquin.notivas.ui.components.miuix.miuixBackdropModifier
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*

private enum class CopilotQuickMenuSubmenu {
    PROVIDER,
    MODEL
}

/**
 * Orquestador UDF declarativo para el Asistente Académico Copilot / Copilot IA.
 * Soporta de forma nativa tanto Material Design 3 Expressive como HyperOS Miuix.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CopilotScreen(
    viewModel: CopilotViewModel,
    lazyListState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
    onNavigateToSettings: () -> Unit = {},
    onOpenAssignmentDraft: ((Long, String) -> Unit)? = null,
    onOpenForoDetail: ((Long) -> Unit)? = null,
    knownDiscussions: List<CanvasDiscussionTopic> = emptyList(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val allAssignments by viewModel.allAssignments.collectAsState()
    val listState = lazyListState
    var isHistorySheetVisible by remember { mutableStateOf(false) }

    var showQuickSettingsMenu by remember { mutableStateOf(false) }
    var showMaterialSettingsMenu by remember { mutableStateOf(false) }
    var showProviderDialog by remember { mutableStateOf(false) }
    var showModelDialog by remember { mutableStateOf(false) }
    var showCustomInstructionsDialog by remember { mutableStateOf(false) }

    // Backdrop compartido por los diálogos glass y la página Miuix.
    val backdrop = rememberMiuixBlurBackdrop(withSurfaceBackground = false)

    // Auto-scroll al final con cada mensaje nuevo o respuesta recibida
    LaunchedEffect(uiState.messages.size, uiState.isLoading) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    // Diálogos de Ajustes Rápidos (Proveedor, Modelo y Personalización)
    CopilotProviderPickerDialog(
        visible = showProviderDialog,
        currentProvider = uiState.provider,
        onProviderSelected = { viewModel.setProvider(it) },
        onDismiss = { showProviderDialog = false },

        backdrop = backdrop
    )

    CopilotModelPickerDialog(
        visible = showModelDialog,
        provider = uiState.provider,
        currentModel = uiState.currentModel,
        onModelSelected = { viewModel.setModel(it) },
        onDismiss = { showModelDialog = false },

        backdrop = backdrop
    )

    CopilotCustomInstructionsDialog(
        visible = showCustomInstructionsDialog,
        initialInstructions = uiState.customInstructions,
        onSaveInstructions = { viewModel.setCustomInstructions(it) },
        onDismiss = { showCustomInstructionsDialog = false },

        backdrop = backdrop
    )

    // ─── EXPERIENCIA HYPEROS MIUIX (NOTIVAS Copilot) ────────────────────────
    val isWideScreen = me.joxquin.notivas.ui.util.LocalIsWideScreen.current
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val isImeOpen = imeBottom > 0.dp
    val floatingNavBottom = if (navBarBottom != 0.dp) 8.dp + navBarBottom else 36.dp
    // FloatingNavigationBar: altura 64dp + bottomPaddingValue (floatingNavBottom).
    // Separación uniforme entre FloatingNavigationBar y CopilotInputBar = 12.dp.
    val targetBottomPadding = when {
        isImeOpen -> (imeBottom + 12.dp)
        isWideScreen -> 16.dp
        else -> (floatingNavBottom + 64.dp + 12.dp)
    }
    val animatedBottomPadding by animateDpAsState(
        targetValue = targetBottomPadding,
        animationSpec = tween(durationMillis = 200),
        label = "copilotBottomPadding"
    )
    // Alto real de los controles flotantes (aviso de API key, sugerencias y cápsula de entrada).
    // La lista solo reservaba la cápsula (60 dp) y el aviso tapaba la última sugerencia.
    val controlsDensity = LocalDensity.current
    var floatingControlsHeight by remember { mutableStateOf(0.dp) }
    val extraListBottom = (floatingControlsHeight - 60.dp).coerceAtLeast(0.dp)

    val auraAlpha by animateFloatAsState(
        targetValue = if (uiState.isLoading) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (uiState.isLoading) 600 else 800,
            easing = FastOutSlowInEasing
        ),
        label = "copilotMiuixAuraAlpha"
    )

    val menuAnchor = rememberGlassPopupAnchor()

    var activeSubmenu by remember { mutableStateOf<CopilotQuickMenuSubmenu?>(null) }
    var cachedSubmenu by remember { mutableStateOf<CopilotQuickMenuSubmenu?>(null) }
    if (activeSubmenu != null) {
        cachedSubmenu = activeSubmenu
    }
    val displayedSubmenu = activeSubmenu ?: cachedSubmenu

    var submenuPresent by remember { mutableStateOf(false) }
    var providerItemBounds by remember { mutableStateOf(Rect.Zero) }
    var modelItemBounds by remember { mutableStateOf(Rect.Zero) }
    var frozenBounds by remember { mutableStateOf(Rect.Zero) }
    var menuWidth by remember { mutableStateOf(260.dp) }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val arrowTurn = remember(layoutDirection) { CascadingPopupDefaults.arrowRotation(layoutDirection) }
    val submenuArrow by animateFloatAsState(
        targetValue = if (activeSubmenu != null) arrowTurn else 0f,
        animationSpec = CascadingPopupDefaults.arrowSpring(activeSubmenu != null),
        label = "copilotSubmenuArrow"
    )

    val isOverlayExpanded = isHistorySheetVisible || uiState.isHistorySheetVisible
    val searchBarAlpha = rememberGlassSearchBarAlpha(isOverlayExpanded)

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        top.yukonga.miuix.kmp.basic.Scaffold(
            popupHost = {},
            containerColor = Color.Transparent,
            topBar = {
                MiuixBlurredBar(
                    backdrop = backdrop,
                ) {
                    MiuixPageTopAppBar(
                        title = stringResource(Res.string.copilot_title),
                        color = Color.Transparent,
                        isContentScrolled = true,
                        progressiveBlur = true,
                        collapsed = true,
                        contentModifier = Modifier.glassSearchBarTransition(isOverlayExpanded, barAlpha = { searchBarAlpha.value }),
                        titleAlpha = rememberGlassSearchTitleAlpha(
                            isOverlayExpanded,
                            collapsed = true
                        ),
                        backgroundAlpha = { searchBarAlpha.value },
                        navigationIcon = {
                            val iconAlpha = if (isOverlayExpanded) 0f else searchBarAlpha.value
                            GlassIconButton(
                                backdrop = backdrop,
                                onClick = { viewModel.startNewSession() },
                                modifier = Modifier.graphicsLayer { alpha = iconAlpha }
                            ) {
                                top.yukonga.miuix.kmp.basic.Icon(
                                    imageVector = MiuixIcons.Symbol.Create.toImageVector(),
                                    contentDescription = stringResource(Res.string.copilot_new_chat),
                                    tint = MiuixTheme.colorScheme.onBackground
                                )
                            }
                        },
                        actions = {
                            val iconAlpha = if (isOverlayExpanded) 0f else searchBarAlpha.value
                            GlassIconButton(
                                backdrop = backdrop,
                                onClick = { showQuickSettingsMenu = true },
                                modifier = Modifier
                                    .graphicsLayer { alpha = iconAlpha }
                                    .glassPopupAnchor(
                                        anchor = menuAnchor,
                                        cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                                    )
                            ) {
                                top.yukonga.miuix.kmp.basic.Icon(
                                    imageVector = MiuixIcons.Symbol.Tune.toImageVector(),
                                    contentDescription = stringResource(Res.string.copilot_quick_settings_title),
                                    modifier = Modifier.size(28.dp).glassPopupAnchorContent(menuAnchor),
                                    tint = MiuixTheme.colorScheme.onBackground
                                )
                            }
                        }
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            // Capa 1: Flujo de mensajes Edge-to-Edge que se desliza por detrás del TopBar y del InputBar
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .miuixBackdropModifier(backdrop)
            ) {
                MonetAuraBackground(
                    alpha = auraAlpha,
                    surfaceColor = MiuixTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxSize()
                )

                CopilotMessageList(
                    messages = uiState.messages,
                    isLoading = uiState.isLoading,
                    listState = listState,
                    coursesCount = uiState.courses.size,
                    currentModel = uiState.currentModel,
                    onSuggestionClick = { prompt ->
                        viewModel.updateInputText(prompt)
                        viewModel.sendMessage()
                    },
                    thinkingStatus = uiState.thinkingStatus,
                    onRegenerate = { viewModel.regenerateLastResponse() },
                    isMessageAnimated = { viewModel.isMessageAnimated(it) },
                    onMessageAnimated = { viewModel.markMessageAnimated(it) },
                    onOpenAssignmentDraft = onOpenAssignmentDraft,
                    onOpenForoDetail = onOpenForoDetail,
                    knownAssignments = allAssignments,
                    knownDiscussions = knownDiscussions,
                    courses = uiState.courses,

                    bottomPadding = animatedBottomPadding + extraListBottom,
                    modifier = Modifier.fillMaxSize()
                )

                val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                top.yukonga.miuix.kmp.basic.VerticalScrollBar(
                    adapter = top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter(listState),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(
                            top = statusBarTop + 68.dp,
                            bottom = animatedBottomPadding + 60.dp
                        )
                )
            }

            // Capa 2: Controles flotantes inferiores (Warning Banner si aplica, Popup de @ y Cápsula de entrada)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = animatedBottomPadding)
                    .onSizeChanged { size ->
                        floatingControlsHeight = with(controlsDensity) { size.height.toDp() }
                    }
            ) {
                // Alerta de API Key o activación
                CopilotWarningBanner(
                    isCopilotDisabled = !uiState.isCopilotEnabled,
                    hasApiKey = uiState.hasApiKey,
                    onNavigateToSettings = onNavigateToSettings,

                )

                // Popup interactivo para @ menciones de cursos y recursos
                CopilotMentionPopup(
                    isVisible = uiState.isMentionPopupVisible,
                    mentionStep = uiState.mentionStep,
                    selectedCourse = uiState.selectedCourseForMention,
                    courses = uiState.courses,
                    resources = uiState.mentionResourceList,
                    onSelectCourse = { viewModel.selectMentionCourse(it) },
                    onSelectResource = { viewModel.selectMentionResource(it) },
                    onBackToCourses = { viewModel.backToCourseSelection() },
                    onDismiss = { viewModel.dismissMentionPopup() },

                )

                // Fila de sugerencias rápidas deslizable
                if (uiState.hasApiKey && uiState.isCopilotEnabled && !uiState.isLoading && uiState.messages.isNotEmpty()) {
                    CopilotQuickChipsRow(
                        onChipClick = { prompt ->
                            viewModel.updateInputText(prompt)
                            viewModel.sendMessage()
                        },

                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // Cápsula de entrada flotante Miuix
                CopilotInputBar(
                    inputText = uiState.inputText,
                    isLoading = uiState.isLoading,
                    enabled = uiState.hasApiKey && uiState.isCopilotEnabled,
                    onInputChange = { viewModel.updateInputText(it) },
                    onSend = { viewModel.sendMessage() },
                    onTriggerMention = { viewModel.triggerMention() },

                )
            }
        }

        val currentModelLabel = resolveModelLabel(uiState.provider, uiState.currentModel)
        val currentProviderLabel = if (uiState.provider == CopilotProvider.OPENROUTER) "OpenRouter" else "Google AI Studio"

        GlassTransformPopup(
            show = showQuickSettingsMenu,
            onDismissRequest = {
                showQuickSettingsMenu = false
                activeSubmenu = null
                submenuPresent = false
                cachedSubmenu = null
            },
            anchor = menuAnchor,
            backdrop = backdrop,
            stacked = activeSubmenu != null,
            sizing = GlassPopupSizing(minWidth = 260.dp),
            onMeasured = { menuWidth = with(density) { it.width.toDp() } },
            anchorContent = {
                top.yukonga.miuix.kmp.basic.Icon(
                    imageVector = MiuixIcons.Symbol.Tune.toImageVector(),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MiuixTheme.colorScheme.onBackground,
                )
            },
            gap = 0.dp,
        ) {
            GlassPopupItem(
                text = stringResource(Res.string.copilot_provider_label),
                summary = currentProviderLabel,
                icon = Icons.Default.AutoAwesome,
                showArrow = true,
                arrowRotation = {
                    if (displayedSubmenu == CopilotQuickMenuSubmenu.PROVIDER) {
                        submenuArrow * (1f - menuAnchor.secondaryBackProgress)
                    } else {
                        0f
                    }
                },
                modifier = Modifier.onGloballyPositioned {
                    if (!submenuPresent) providerItemBounds = it.boundsInRoot()
                },
                onClick = {
                    frozenBounds = providerItemBounds
                    submenuPresent = true
                    activeSubmenu = CopilotQuickMenuSubmenu.PROVIDER
                }
            )
            GlassPopupItem(
                text = stringResource(Res.string.copilot_model_label),
                summary = currentModelLabel,
                icon = Icons.Default.Psychology,
                showArrow = true,
                arrowRotation = {
                    if (displayedSubmenu == CopilotQuickMenuSubmenu.MODEL) {
                        submenuArrow * (1f - menuAnchor.secondaryBackProgress)
                    } else {
                        0f
                    }
                },
                modifier = Modifier.onGloballyPositioned {
                    if (!submenuPresent) modelItemBounds = it.boundsInRoot()
                },
                onClick = {
                    frozenBounds = modelItemBounds
                    submenuPresent = true
                    activeSubmenu = CopilotQuickMenuSubmenu.MODEL
                }
            )
            GlassPopupItem(
                text = stringResource(Res.string.copilot_custom_instructions_title),
                icon = Icons.Default.Tune,
                onClick = {
                    showQuickSettingsMenu = false
                    showCustomInstructionsDialog = true
                }
            )
            GlassPopupItem(
                text = stringResource(Res.string.nav_ajustes),
                icon = Icons.Default.Settings,
                onClick = {
                    showQuickSettingsMenu = false
                    onNavigateToSettings()
                }
            )
        }

        GlassSecondaryPopup(
            show = showQuickSettingsMenu && activeSubmenu != null,
            onDismissRequest = { activeSubmenu = null },
            anchorBounds = frozenBounds,
            backdrop = backdrop,
            materialAnchor = menuAnchor,
            sizing = GlassPopupSizing(
                minWidth = menuWidth,
                maxWidth = menuWidth,
            ),
            onDismissFinished = {
                submenuPresent = false
                cachedSubmenu = null
            },
        ) {
            when (displayedSubmenu) {
                CopilotQuickMenuSubmenu.PROVIDER -> {
                    GlassPopupItem(
                        text = stringResource(Res.string.copilot_provider_label),
                        summary = currentProviderLabel,
                        icon = Icons.Default.AutoAwesome,
                        showArrow = true,
                        arrowRotation = { submenuArrow * (1f - menuAnchor.secondaryBackProgress) },
                        onClick = { activeSubmenu = null }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(
                            horizontal = GlassPopupDefaults.DividerPaddingHorizontal,
                            vertical = GlassPopupDefaults.DividerPaddingVertical
                        ),
                        thickness = GlassPopupDefaults.DividerThickness
                    )
                    GlassPopupItem(
                        text = "OpenRouter",
                        selected = uiState.provider == CopilotProvider.OPENROUTER,
                        onClick = {
                            viewModel.setProvider(CopilotProvider.OPENROUTER)
                            activeSubmenu = null
                        }
                    )
                    GlassPopupItem(
                        text = "Google AI Studio",
                        selected = uiState.provider == CopilotProvider.GOOGLE_AI_STUDIO,
                        onClick = {
                            viewModel.setProvider(CopilotProvider.GOOGLE_AI_STUDIO)
                            activeSubmenu = null
                        }
                    )
                }
                CopilotQuickMenuSubmenu.MODEL -> {
                    GlassPopupItem(
                        text = stringResource(Res.string.copilot_model_label),
                        summary = currentModelLabel,
                        icon = Icons.Default.Psychology,
                        showArrow = true,
                        arrowRotation = { submenuArrow * (1f - menuAnchor.secondaryBackProgress) },
                        onClick = { activeSubmenu = null }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(
                            horizontal = GlassPopupDefaults.DividerPaddingHorizontal,
                            vertical = GlassPopupDefaults.DividerPaddingVertical
                        ),
                        thickness = GlassPopupDefaults.DividerThickness
                    )
                    val models = if (uiState.provider == CopilotProvider.OPENROUTER) {
                        OPENROUTER_MODELS
                    } else {
                        GOOGLE_AI_STUDIO_MODELS
                    }
                    models.forEach { (modelId, label) ->
                        GlassPopupItem(
                            text = label,
                            selected = uiState.currentModel == modelId,
                            onClick = {
                                viewModel.setModel(modelId)
                                activeSubmenu = null
                            }
                        )
                    }
                }
                null -> {}
            }
        }

        // Overlay de Historial y Búsqueda HyperOS (CopilotHistoryOverlay)
        CopilotHistoryOverlay(
            expanded = isOverlayExpanded,
            onDismissRequest = {
                isHistorySheetVisible = false
                viewModel.dismissHistorySheet()
            },
            sessions = uiState.sessions,
            currentSessionId = uiState.currentSessionId,
            onSelectSession = { viewModel.loadSession(it) },
            onNewSession = { viewModel.startNewSession() },
            onRenameSession = { id, title -> viewModel.renameSession(id, title) },
            onDeleteSession = { viewModel.deleteSession(it) },

            backdrop = backdrop
        )
    }
}
