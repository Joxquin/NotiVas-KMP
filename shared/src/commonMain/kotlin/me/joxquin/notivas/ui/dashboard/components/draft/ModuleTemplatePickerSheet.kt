package me.joxquin.notivas.ui.dashboard.components.draft

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.data.model.TemplateCandidate
import me.joxquin.notivas.data.model.TemplateSourceType
import me.joxquin.notivas.shared.resources.*
import me.joxquin.notivas.ui.components.miuix.GlassSheetHeaderAction
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun ModuleTemplatePickerSheet(
    show: Boolean,
    courseName: String,
    templates: List<TemplateCandidate>,
    isLoading: Boolean,
    currentModuleName: String? = null,
    backdrop: Backdrop? = null,
    onSelectTemplate: (TemplateCandidate) -> Unit,
    onDismissRequest: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val miuixListState = rememberLazyListState()
    val materialListState = rememberLazyListState()
    var pendingTemplate by remember { mutableStateOf<TemplateCandidate?>(null) }
    val headerScrollOffset = remember(miuixListState) {
        derivedStateOf {
            if (miuixListState.firstVisibleItemIndex == 0) {
                miuixListState.firstVisibleItemScrollOffset.toFloat()
            } else {
                10_000f
            }
        }
    }

    val grouped = remember(templates) {
        templates.groupBy { it.moduleName ?: "General" }
    }

    LaunchedEffect(grouped, currentModuleName) {
        if (!currentModuleName.isNullOrBlank()) {
            var miuixIndex = 0
            for ((modName, _) in grouped) {
                if (modName.equals(currentModuleName, ignoreCase = true)) {
                    miuixListState.animateScrollToItem(miuixIndex)
                    break
                }
                // Cada módulo en MIUIX tiene 2 items en el LazyColumn: header item + card item
                miuixIndex += 2
            }
        }
    }

    GlassBottomSheet(
        title = stringResource(Res.string.template_picker_title),
        show = show,
        onDismissRequest = onDismissRequest,
        backdrop = backdrop,
        progressiveBlur = true,
        scrollOffset = { headerScrollOffset.value },
        onDismissFinished = {
            val template = pendingTemplate
            pendingTemplate = null
            template?.let(onSelectTemplate)
        },
        startAction = {
            val dismissState = LocalDismissState.current
            GlassSheetHeaderAction(
                onClick = { dismissState?.invoke() ?: onDismissRequest() },
                imageVector = MiuixIcons.Symbol.Close1.toImageVector(),
                contentDescription = stringResource(Res.string.close),
            )
        }
    ) { innerPadding ->
        LazyColumn(
            state = miuixListState,
            contentPadding = PaddingValues(top = innerPadding.calculateTopPadding()),
            modifier = Modifier
                .fillMaxWidth()
                .scrollEndHaptic()
                .navigationBarsPadding()
        ) {
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp,
                                colors = ProgressIndicatorDefaults.progressIndicatorColors(foregroundColor = MiuixTheme.colorScheme.primary))
                            MiuixText(
                                text = stringResource(Res.string.template_picker_loading),
                                fontSize = 13.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )
                        }
                    }
                }
            } else if (templates.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FindInPage,
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.size(32.dp)
                            )
                            MiuixText(
                                text = stringResource(Res.string.template_picker_empty),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )
                        }
                    }
                }
            } else {
                grouped.forEach { (moduleName, itemsInModule) ->
                    val isCurrentModule = moduleName.equals(currentModuleName, ignoreCase = true) ||
                            itemsInModule.any { it.isCurrentAssignmentModule }

                    item(key = "header_$moduleName") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, end = 6.dp, top = 14.dp, bottom = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MiuixText(
                                    text = moduleName.uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrentModule) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    modifier = Modifier.weight(1f, fill = false),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                if (isCurrentModule) {
                                    Surface(
                                        shape = RoundedCornerShape(9999.dp),
                                        color = MiuixTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        modifier = Modifier.wrapContentWidth()
                                    ) {
                                        MiuixText(
                                            text = stringResource(Res.string.template_picker_current_module_badge),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MiuixTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "card_$moduleName") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.defaultColors(
                                color = MiuixTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column {
                                itemsInModule.forEachIndexed { index, template ->
                                    if (index > 0) {
                                        HorizontalDivider(
                                            color = MiuixTheme.colorScheme.dividerLine,
                                            thickness = 0.6.dp
                                        )
                                    }
                                    TemplateCandidateItemMiuix(
                                        template = template,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            pendingTemplate = template
                                            onDismissRequest()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(
                        Modifier.padding(
                            bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                    WindowInsets.captionBar.asPaddingValues().calculateBottomPadding() + 20.dp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun TemplateCandidateItemMiuix(
    template: TemplateCandidate,
    onClick: () -> Unit
) {
    val isDrive = template.type == TemplateSourceType.DRIVE_URL
    val badgeText = when {
        isDrive -> "DRIVE"
        template.fileExtension.equals("docx", ignoreCase = true) -> "DOCX"
        template.fileExtension.equals("xlsx", ignoreCase = true) -> "XLSX"
        template.fileExtension.equals("pdf", ignoreCase = true) -> "PDF"
        else -> "DOC"
    }

    val tintColor = MiuixTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tintColor.copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isDrive) Icons.Default.CloudSync else Icons.Default.Description,
                        contentDescription = null,
                        tint = tintColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                MiuixText(
                    text = template.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                MiuixText(
                    text = if (isDrive) stringResource(Res.string.template_picker_drive_desc) else stringResource(Res.string.template_picker_canvas_desc),
                    fontSize = 11.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = tintColor.copy(alpha = 0.12f),
            modifier = Modifier.wrapContentWidth()
        ) {
            MiuixText(
                text = badgeText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = tintColor,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
    }
}
