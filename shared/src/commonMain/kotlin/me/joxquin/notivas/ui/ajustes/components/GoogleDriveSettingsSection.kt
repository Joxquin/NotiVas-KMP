package me.joxquin.notivas.ui.ajustes.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.ui.components.miuix.GlassConfirmDialog
import me.joxquin.notivas.ui.components.miuix.GlassDialogActions
import top.yukonga.miuix.kmp.basic.ButtonDefaults as ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text as Text
import top.yukonga.miuix.kmp.basic.TextButton as TextButton
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*

import me.joxquin.notivas.util.rememberGoogleAuthLauncher
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface

@Composable
fun GoogleDriveSettingsSection(
    connected: Boolean,
    email: String?,
    lastSyncText: String,
    cacheSize: String,
    onAuthSuccess: (accessToken: String, refreshToken: String?, userEmail: String?) -> Unit,
    onUnlink: () -> Unit,
    onClearCache: () -> Unit,
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    var showUnlinkDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var authErrorMsg by remember { mutableStateOf<String?>(null) }

    // Launcher nativo/desktop
    val authLauncher = rememberGoogleAuthLauncher(
        onAuthSuccess = { token, refresh, userEmail ->
            onAuthSuccess(token, refresh, userEmail)
        },
        onAuthError = { error ->
            authErrorMsg = error
        }
    )

    // Diálogo de Error de Autenticación
    GlassDialog(
        show = authErrorMsg != null,
        backdrop = backdrop,
        onDismissRequest = { authErrorMsg = null },
        title = stringResource(Res.string.drive_auth_error_title),
        summary = authErrorMsg ?: "",
    ) {
        GlassDialogActions {
            GlassDialogButton(
                onClick = { authErrorMsg = null },
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
            ) {
                Text(
                    text = stringResource(Res.string.close),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }

    // Diálogo de Confirmación: Desvincular
    GlassConfirmDialog(
        show = showUnlinkDialog,
        title = stringResource(Res.string.drive_unlink_dialog_title),
        summary = stringResource(Res.string.drive_unlink_dialog_desc),
        cancelLabel = stringResource(Res.string.cancel),
        confirmLabel = stringResource(Res.string.drive_unlink_btn),
        onDismissRequest = { showUnlinkDialog = false },
        onConfirm = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            showUnlinkDialog = false
            onUnlink()
        },
        backdrop = backdrop,
        confirmRole = GlassDialogButtonRole.Destructive,
    )

    // Diálogo de Confirmación: Vaciar Caché
    GlassConfirmDialog(
        show = showClearCacheDialog,
        title = stringResource(Res.string.drive_clear_cache_dialog_title),
        summary = stringResource(Res.string.drive_clear_cache_dialog_desc),
        cancelLabel = stringResource(Res.string.cancel),
        confirmLabel = stringResource(Res.string.drive_clear_cache_btn),
        onDismissRequest = { showClearCacheDialog = false },
        onConfirm = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            showClearCacheDialog = false
            onClearCache()
        },
        backdrop = backdrop,
        confirmRole = GlassDialogButtonRole.Destructive,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        SmallTitle(text = stringResource(Res.string.settings_drive_section_title))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Estado de Conexión + Correo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (connected) {
                                MiuixTheme.colorScheme.primary.copy(alpha = 0.15f)
                            } else {
                                MiuixTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (connected) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = if (connected) {
                                        MiuixTheme.colorScheme.primary
                                    } else {
                                        MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (connected) {
                                                MiuixTheme.colorScheme.primary
                                            } else {
                                                MiuixTheme.colorScheme.onSurfaceVariantSummary
                                            }
                                        )
                                )
                                Text(
                                    text = if (connected) {
                                        stringResource(Res.string.drive_connected_status)
                                    } else {
                                        stringResource(Res.string.drive_disconnected_status)
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (connected) {
                                        MiuixTheme.colorScheme.primary
                                    } else {
                                        MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    }
                                )
                            }
                            Text(
                                text = if (connected && !email.isNullOrBlank()) {
                                    email
                                } else {
                                    stringResource(Res.string.settings_drive_section_title)
                                },
                                fontSize = 13.sp,
                                color = MiuixTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (connected) {
                        Text(
                            text = stringResource(Res.string.drive_last_sync_format, lastSyncText),
                            fontSize = 11.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }
                }

                // Botones de Acción Miuix
                if (!connected) {
                    TextButton(
                        text = stringResource(Res.string.drive_connect_btn),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            authLauncher.launchSignIn()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.textButtonColorsPrimary()
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Botón Reconectar
                            TextButton(
                                text = stringResource(Res.string.drive_reconnect_btn),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    authLauncher.launchSignIn()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.textButtonColors(
                                    color = MiuixTheme.colorScheme.surfaceContainerHigh,
                                    textColor = MiuixTheme.colorScheme.primary
                                )
                            )

                            // Botón Vaciar Caché
                            TextButton(
                                text = stringResource(Res.string.drive_clear_cache_btn),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showClearCacheDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.textButtonColors(
                                    color = MiuixTheme.colorScheme.surfaceContainerHigh,
                                    textColor = MiuixTheme.colorScheme.onSurface
                                )
                            )
                        }

                        // Botón Desvincular
                        TextButton(
                            text = stringResource(Res.string.drive_unlink_btn),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showUnlinkDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.textButtonColors(
                                color = MiuixTheme.colorScheme.errorContainer,
                                textColor = MiuixTheme.colorScheme.onErrorContainer
                            )
                        )
                    }
                }
            }
        }
    }
}
