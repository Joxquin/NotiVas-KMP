package me.joxquin.notivas.ui.ajustes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.data.local.AppLanguage
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.cancel
import me.joxquin.notivas.shared.resources.logout_confirm
import me.joxquin.notivas.shared.resources.logout_dialog_text
import me.joxquin.notivas.shared.resources.logout_dialog_title
import me.joxquin.notivas.shared.resources.settings_categories_section
import me.joxquin.notivas.shared.resources.settings_category_about
import me.joxquin.notivas.shared.resources.settings_category_about_desc
import me.joxquin.notivas.shared.resources.settings_category_appearance
import me.joxquin.notivas.shared.resources.settings_category_appearance_desc
import me.joxquin.notivas.shared.resources.settings_category_copilot
import me.joxquin.notivas.shared.resources.settings_category_copilot_desc
import me.joxquin.notivas.shared.resources.settings_category_drive
import me.joxquin.notivas.shared.resources.settings_category_drive_desc
import me.joxquin.notivas.shared.resources.settings_category_notifications
import me.joxquin.notivas.shared.resources.settings_category_notifications_desc
import me.joxquin.notivas.shared.resources.settings_title
import me.joxquin.notivas.shared.resources.settings_token_subtitle
import me.joxquin.notivas.shared.resources.settings_token_summary_token
import me.joxquin.notivas.shared.resources.settings_token_summary_web
import me.joxquin.notivas.shared.resources.settings_token_title
import me.joxquin.notivas.shared.resources.sync
import me.joxquin.notivas.ui.ajustes.components.PairWebSessionDialog
import me.joxquin.notivas.ui.ajustes.components.SettingsProfileHeroHeader
import me.joxquin.notivas.ui.components.miuix.GlassConfirmDialog
import me.joxquin.notivas.ui.components.miuix.CardItem
import me.joxquin.notivas.ui.components.miuix.MiuixBlurredBar
import me.joxquin.notivas.ui.components.miuix.MiuixPageTopAppBar
import me.joxquin.notivas.ui.components.miuix.groupedCardItems
import top.yukonga.miuix.kmp.glass.GlassIconButton
import me.joxquin.notivas.ui.components.miuix.miuixBackdropModifier
import me.joxquin.notivas.ui.components.miuix.miuixPageContentPadding
import me.joxquin.notivas.ui.components.miuix.miuixPageScrollModifiers
import me.joxquin.notivas.ui.components.miuix.rememberMiuixBlurBackdrop
import me.joxquin.notivas.ui.profile.ProfileViewModel
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Orquestador declarativo de la pantalla de Ajustes y Perfil.
 * Presenta el perfil y hero trio de acciones arriba, y navega a subpantallas temáticas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen(
    viewModel: ProfileViewModel,
    onNavigateToAppearance: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToCopilot: () -> Unit = {},
    onNavigateToDrive: () -> Unit = {},
    onNavigateToToken: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
    modifier: Modifier = Modifier,
    lazyListState: LazyListState = rememberLazyListState()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showPairWebDialog by remember { mutableStateOf(false) }
    val backdrop = rememberMiuixBlurBackdrop()

    PairWebSessionDialog(

        show = showPairWebDialog,
        backdrop = backdrop,
        onDismissRequest = { showPairWebDialog = false },
        onAuthorizePairing = { pin -> viewModel.pairWebSession(pin) }
    )

    GlassConfirmDialog(
        show = showLogoutDialog,
        title = stringResource(Res.string.logout_dialog_title),
        summary = stringResource(Res.string.logout_dialog_text),
        cancelLabel = stringResource(Res.string.cancel),
        confirmLabel = stringResource(Res.string.logout_confirm),
        onDismissRequest = { showLogoutDialog = false },
        onConfirm = {
            showLogoutDialog = false
            viewModel.logout()
        },
        backdrop = backdrop,
        confirmRole = GlassDialogButtonRole.Destructive,
    )

    // ─── MODO MIUIX ─────────────────────────────────────────────────────────
    val scrollBehavior = MiuixScrollBehavior()

    top.yukonga.miuix.kmp.basic.Scaffold(
        popupHost = {},
        topBar = {
            MiuixBlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior
            ) {
                MiuixPageTopAppBar(
                    title = stringResource(Res.string.settings_title),
                    scrollBehavior = scrollBehavior,
                    actions = {
                        GlassIconButton(
                            onClick = { viewModel.verifyToken() },
                            backdrop = backdrop
                        ) {
                            top.yukonga.miuix.kmp.basic.Icon(
                                imageVector = MiuixIcons.Symbol.Refresh.toImageVector(),
                                contentDescription = stringResource(Res.string.sync),
                                modifier = Modifier.size(28.dp),
                                tint = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    }
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        val isWideScreen = me.joxquin.notivas.ui.util.LocalIsWideScreen.current
        val contentPadding = miuixPageContentPadding(
            innerPadding = paddingValues,
            extraTop = 8.dp,
            extraStart = 0.dp,
            extraEnd = 0.dp,
            extraBottom = if (isWideScreen) 24.dp else 120.dp
        )

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = lazyListState,
                contentPadding = contentPadding,
                overscrollEffect = null,
                modifier = Modifier
                    .fillMaxSize()
                    .miuixBackdropModifier(backdrop)
                    .miuixPageScrollModifiers(scrollBehavior)
            ) {
                // 1. Hero Header con Avatar y Trío de Acciones
                item {
                    SettingsProfileHeroHeader(
                        uiState = uiState,
                        onVerifyToken = { viewModel.verifyToken() },
                        onOpenDrive = onNavigateToDrive,
                        onPairWeb = { showPairWebDialog = true },
                        onRequestLogout = { showLogoutDialog = true },

                    )
                }

                item {
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // 2. Secciones / Categorías
                item {
                    SmallTitle(text = stringResource(Res.string.settings_categories_section))
                }

                val appearanceSummary = "HyperOS MIUIX" + " • " + when (uiState.appLanguage) {
                    AppLanguage.SPANISH -> "Español"
                    AppLanguage.ENGLISH -> "English"
                    AppLanguage.SYSTEM -> "Sistema"
                }
                val notifSummary = "${uiState.syncIntervalMinutes} min"
                val copilotSummary = if (uiState.copilotEnabled) {
                    when (uiState.copilotProvider) {
                        me.joxquin.notivas.data.local.CopilotProvider.OPENROUTER -> "OpenRouter"
                        me.joxquin.notivas.data.local.CopilotProvider.GOOGLE_AI_STUDIO -> "Google AI Studio"
                    }
                } else {
                    "Desactivado"
                }
                val driveSummary = if (uiState.googleDriveConnected) {
                    uiState.googleDriveEmail ?: "Conectado"
                } else {
                    "Sin vincular"
                }

                groupedCardItems(
                    keyPrefix = "settings_categories",
                    items = listOf(
                        CardItem("appearance") {
                            ArrowPreference(
                                title = stringResource(Res.string.settings_category_appearance),
                                summary = appearanceSummary,
                                onClick = onNavigateToAppearance
                            )
                        },
                        CardItem("notifications") {
                            ArrowPreference(
                                title = stringResource(Res.string.settings_category_notifications),
                                summary = notifSummary,
                                onClick = onNavigateToNotifications
                            )
                        },
                        CardItem("copilot") {
                            ArrowPreference(
                                title = stringResource(Res.string.settings_category_copilot),
                                summary = copilotSummary,
                                onClick = onNavigateToCopilot
                            )
                        },
                        CardItem("drive") {
                            ArrowPreference(
                                title = stringResource(Res.string.settings_category_drive),
                                summary = driveSummary,
                                onClick = onNavigateToDrive
                            )
                        },
                        CardItem("token") {
                            val tokenSummary = if (uiState.authMode == me.joxquin.notivas.data.model.AuthMode.COOKIE_SESSION) {
                                stringResource(Res.string.settings_token_summary_web)
                            } else {
                                stringResource(Res.string.settings_token_summary_token)
                            }
                            ArrowPreference(
                                title = stringResource(Res.string.settings_token_title),
                                summary = tokenSummary,
                                onClick = onNavigateToToken
                            )
                        },
                        CardItem("about") {
                            ArrowPreference(
                                title = stringResource(Res.string.settings_category_about),
                                summary = stringResource(Res.string.settings_category_about_desc),
                                onClick = onNavigateToAbout
                            )
                        },
                    )
                )
            }

            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(lazyListState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                trackPadding = contentPadding
            )
        }
    }
}
