package me.joxquin.notivas.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.ui.components.BackHandler
import me.joxquin.notivas.ui.components.miuix.GlassConfirmDialog
import me.joxquin.notivas.ui.components.miuix.GlassSheetHeaderAction
import me.joxquin.notivas.ui.dashboard.AssignmentUiModel
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import androidx.compose.foundation.layout.navigationBarsPadding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentQuickSubmenuSheet(
    assignmentUi: AssignmentUiModel?,
    backdrop: Backdrop? = null,
    onDismissRequest: () -> Unit,
    onOpenDraftScreen: (AssignmentUiModel) -> Unit,
    onMarkCompleted: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Retener el modelo de tarea no nulo para permitir que las animaciones de salida concluyan
    var currentAssignment by remember { mutableStateOf(assignmentUi) }
    if (assignmentUi != null) {
        currentAssignment = assignmentUi
    }

    val item = currentAssignment ?: return
    val isVisible = assignmentUi != null

    val coroutineScope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingCompleteAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showConfirmCompleteDialog by remember { mutableStateOf(false) }
    var showCustomReminderSheet by remember { mutableStateOf(false) }
    val sheetListState = rememberLazyListState()
    val headerScrollOffset = remember(sheetListState) {
        derivedStateOf {
            if (sheetListState.firstVisibleItemIndex == 0) {
                sheetListState.firstVisibleItemScrollOffset.toFloat()
            } else {
                10_000f
            }
        }
    }

    GlassConfirmDialog(
        show = showConfirmCompleteDialog,
        title = stringResource(Res.string.task_mark_completed_dialog_title),
        summary = stringResource(Res.string.task_mark_completed_dialog_desc),
        cancelLabel = stringResource(Res.string.task_mark_completed_dialog_cancel),
        confirmLabel = stringResource(Res.string.task_mark_completed_dialog_confirm),
        onDismissRequest = { showConfirmCompleteDialog = false },
        onConfirm = {
            pendingCompleteAction = {
                onMarkCompleted?.invoke(item.assignment.id)
                onDismissRequest()
            }
            showConfirmCompleteDialog = false
        },
        backdrop = backdrop,
        onDismissFinished = {
            val action = pendingCompleteAction
            pendingCompleteAction = null
            action?.invoke()
        }
    )


    CustomReminderBottomSheet(
        show = showCustomReminderSheet,
        onDismissRequest = { showCustomReminderSheet = false },
        assignment = item.assignment,
        courseName = item.courseName,

        backdrop = backdrop,
        onReminderSet = {
            onDismissRequest()
        }
    )

    GlassBottomSheet(
        title = stringResource(Res.string.task_actions_title),
        show = isVisible,
        onDismissRequest = onDismissRequest,
        backdrop = backdrop,
        progressiveBlur = true,
        scrollOffset = { headerScrollOffset.value },
        onDismissFinished = {
            val action = pendingAction
            pendingAction = null
            action?.invoke()
            if (!isVisible) {
                currentAssignment = null
            }
        },
        startAction = {
            val dismissState = LocalDismissState.current
            GlassSheetHeaderAction(
                onClick = { dismissState?.invoke() ?: onDismissRequest() },
                imageVector = MiuixIcons.Symbol.Close1.toImageVector(),
                contentDescription = stringResource(Res.string.close),
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            state = sheetListState,
            contentPadding = PaddingValues(top = innerPadding.calculateTopPadding()),
            modifier = Modifier
                .fillMaxWidth()
                .scrollEndHaptic()
                .navigationBarsPadding()
        ) {
            // Sección 1: Cabecera con Información de la Tarea
            item {
                SmallTitle(
                    text = stringResource(Res.string.assignment_detail_title),
                    insideMargin = PaddingValues(16.dp, 8.dp)
                )
                Card(
                    modifier = Modifier.padding(bottom = 12.dp),
                    colors = CardDefaults.defaultColors(
                        color = MiuixTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.courseName.ifBlank { "Canvas LMS" },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MiuixTheme.colorScheme.primary
                        )
                        Text(
                            text = item.assignment.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MiuixTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val pointsText = item.assignment.pointsPossible?.let { "${it.toInt()} pts" } ?: "Sin calificar"
                            Surface(
                                shape = CircleShape,
                                color = MiuixTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FactCheck,
                                        contentDescription = null,
                                        tint = MiuixTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = pointsText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                }
                            }

                            val dueText = remember(item.assignment.dueAt) {
                                item.assignment.dueAt?.let { iso ->
                                    val comp = me.joxquin.notivas.util.DateTimeUtil.parseIsoToComponents(iso)
                                    if (comp != null) {
                                        val timeStr = "${comp.hour.toString().padStart(2, '0')}:${comp.minute.toString().padStart(2, '0')}"
                                        "${comp.date.toIsoDateString()} $timeStr"
                                    } else iso.take(10)
                                } ?: "Sin fecha"
                            }
                            Surface(
                                shape = CircleShape,
                                color = MiuixTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Rule,
                                        contentDescription = null,
                                        tint = MiuixTheme.colorScheme.secondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${stringResource(Res.string.task_due_label)} $dueText",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sección 2: Consigna y entregable o Evaluación Quiz
            val isQuiz = item.assignment.isQuiz
            item {
                val sectionTitle = if (isQuiz) {
                    stringResource(Res.string.task_submenu_view_quiz_detail)
                } else {
                    stringResource(Res.string.task_submenu_manage_draft)
                }
                val actionTitle = if (isQuiz) {
                    stringResource(Res.string.task_submenu_view_quiz_detail)
                } else {
                    stringResource(Res.string.task_submenu_manage_draft)
                }
                val actionDesc = if (isQuiz) {
                    stringResource(Res.string.task_submenu_view_quiz_detail_desc)
                } else {
                    stringResource(Res.string.task_submenu_manage_draft_desc)
                }
                val actionIcon = if (isQuiz) Icons.Default.FactCheck else Icons.Default.Description

                SmallTitle(
                    text = sectionTitle,
                    insideMargin = PaddingValues(16.dp, 8.dp)
                )
                Card(
                    modifier = Modifier.padding(bottom = 12.dp),
                    colors = CardDefaults.defaultColors(
                        color = MiuixTheme.colorScheme.primary.copy(alpha = 0.12f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                pendingAction = {
                                    onOpenDraftScreen(item)
                                }
                                onDismissRequest()
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = actionIcon,
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = actionTitle,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MiuixTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = actionDesc,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp
                                ),
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Sección 3: Acciones Adicionales
            item {
                SmallTitle(
                    text = stringResource(Res.string.task_actions_title),
                    insideMargin = PaddingValues(16.dp, 8.dp)
                )
                Card(
                    modifier = Modifier.padding(bottom = 12.dp),
                    colors = CardDefaults.defaultColors(
                        color = MiuixTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column {
                        MiuixSubmenuRow(
                            icon = Icons.Default.OpenInBrowser,
                            title = stringResource(
                                if (isQuiz) Res.string.task_submenu_open_quiz else Res.string.task_submenu_open_canvas
                            ),
                            iconTint = MiuixTheme.colorScheme.primary,
                            onClick = {
                                item.assignment.htmlUrl?.let { url ->
                                    pendingAction = {
                                        me.joxquin.notivas.util.CanvasDeepLinkHandler.openCanvasUrl(url)
                                    }
                                }
                                onDismissRequest()
                            }
                        )
                        MiuixSubmenuRow(
                            icon = Icons.Default.CheckCircle,
                            title = stringResource(Res.string.task_submenu_mark_completed),
                            iconTint = MiuixTheme.colorScheme.primary,
                            onClick = {
                                showConfirmCompleteDialog = true
                            }
                        )
                        MiuixSubmenuRow(
                            icon = Icons.Default.Alarm,
                            title = stringResource(Res.string.task_submenu_custom_reminder),
                            iconTint = MiuixTheme.colorScheme.primary,
                            onClick = {
                                showCustomReminderSheet = true
                            }
                        )
                        MiuixSubmenuRow(
                            icon = Icons.Default.Share,
                            title = stringResource(Res.string.task_submenu_share),
                            iconTint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            onClick = onDismissRequest
                        )
                    }
                }

                Spacer(
                    Modifier.padding(
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                            WindowInsets.captionBar.asPaddingValues().calculateBottomPadding() + 16.dp
                    )
                )
            }
        }
    }
}

@Composable
private fun MiuixSubmenuRow(
    icon: ImageVector,
    title: String,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = iconTint.copy(alpha = 0.12f),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MiuixTheme.colorScheme.onSurface
        )
    }
}
