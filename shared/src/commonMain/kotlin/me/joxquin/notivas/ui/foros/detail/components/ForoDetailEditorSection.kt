package me.joxquin.notivas.ui.foros.detail.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.joxquin.notivas.data.model.CanvasDiscussionTopic
import androidx.compose.material.icons.filled.Lock
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Card as Card
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Bookmark
import top.yukonga.miuix.kmp.icon.symbol.Lock
import top.yukonga.miuix.kmp.icon.symbol.Send

@Composable
fun ForoDetailEditorSection(
    topic: CanvasDiscussionTopic,
    draftText: String,
    onDraftChange: (String) -> Unit,
    onSaveDraft: () -> Unit,
    isDraftSaved: Boolean,
    isExpired: Boolean = false,
    isPublishing: Boolean = false,
    onPublishToCanvas: () -> Unit = {},
    onOpenCopilotAssistant: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    val wordCount = remember(draftText) {
        val trimmed = draftText.trim()
        if (trimmed.isEmpty()) 0 else trimmed.split(Regex("\\s+")).size
    }
    val charCount = draftText.length
    val isWordCountMet = wordCount >= 150

    val primaryColor = MiuixTheme.colorScheme.primary
    val successColor = MiuixTheme.colorScheme.primary
    val onSurface = MiuixTheme.colorScheme.onSurface
    val onSurfaceVariant = MiuixTheme.colorScheme.onSurfaceVariantSummary
    val cardBg = MiuixTheme.colorScheme.surfaceContainer
    val editorBg = MiuixTheme.colorScheme.surfaceContainerHigh

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Título de la sección
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_your_reply_header),
                style = MiuixTheme.textStyles.body1.copy(fontWeight = FontWeight.Bold),
                color = onSurface
            )

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (isDraftSaved) successColor.copy(alpha = 0.2f) else editorBg
            ) {
                Text(
                    text = if (isDraftSaved) {
                        org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_draft_saved)
                    } else {
                        org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_draft_local)
                    },
                    style = MiuixTheme.textStyles.footnote2.copy(
                        fontSize = 11.sp,
                        fontWeight = if (isDraftSaved) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (isDraftSaved) successColor else onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // 1. Banner Inteligente Copilot IA
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = cardBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = primaryColor.copy(alpha = 0.18f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = primaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_copilot_banner_title),
                                style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.Bold),
                                color = onSurface
                            )
                            Text(
                                text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_copilot_banner_desc),
                                style = MiuixTheme.textStyles.footnote1.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                color = onSurfaceVariant
                            )
                        }
                    }

                    // Botón Protagónico Preguntar a Copilot
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = primaryColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(9999.dp))
                            .clickable {
                                onOpenCopilotAssistant()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_copilot_btn_structure),
                                    style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.SemiBold),
                                    color = MiuixTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Editor de Texto con Formato
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = cardBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Barra de herramientas de formato rápido
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FormatIconButton(icon = Icons.Default.FormatBold, onClick = { onDraftChange("$draftText **negrita**") })
                        FormatIconButton(icon = Icons.Default.FormatItalic, onClick = { onDraftChange("$draftText *cursiva*") })
                        FormatIconButton(icon = Icons.Default.Code, onClick = { onDraftChange("$draftText ```codigo```") })
                        FormatIconButton(icon = Icons.Default.Functions, onClick = { onDraftChange("$draftText O(n log n)") })
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spellcheck,
                            contentDescription = null,
                            tint = onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "AUTO",
                            style = MiuixTheme.textStyles.footnote2.copy(fontSize = 11.sp),
                            color = onSurfaceVariant
                        )
                    }
                }

                // Textarea
                val bringIntoViewRequester = remember { BringIntoViewRequester() }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = editorBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BasicTextField(
                        value = draftText,
                        onValueChange = onDraftChange,
                        textStyle = TextStyle(
                            color = onSurface,
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        ),
                        cursorBrush = SolidColor(primaryColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .bringIntoViewRequester(bringIntoViewRequester)
                            .onFocusEvent { focusState ->
                                if (focusState.isFocused) {
                                    coroutineScope.launch {
                                        delay(150)
                                        bringIntoViewRequester.bringIntoView()
                                    }
                                }
                            }
                            .padding(12.dp),
                        decorationBox = { innerTextField ->
                            if (draftText.isEmpty()) {
                                Text(
                                    text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_reply_placeholder),
                                    style = MiuixTheme.textStyles.body2.copy(fontSize = 13.sp, lineHeight = 19.sp),
                                    color = onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                            innerTextField()
                        }
                    )
                }

                // Contador de Palabras y Validación de Rúbrica
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isWordCountMet) successColor else onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_words_chars_count, wordCount, charCount),
                            style = MiuixTheme.textStyles.footnote1.copy(
                                fontSize = 11.sp,
                                fontWeight = if (isWordCountMet) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isWordCountMet) successColor else onSurfaceVariant
                        )
                    }

                    Text(
                        text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_min_suggested_words),
                        style = MiuixTheme.textStyles.footnote2.copy(fontSize = 11.sp),
                        color = onSurfaceVariant
                    )
                }
            }
        }

        // 3. Botones de Acción al Pie (Guardar Borrador / Publicar)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = editorBg,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSaveDraft)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isDraftSaved) Icons.Default.Check else MiuixIcons.Symbol.Bookmark.toImageVector(),
                        contentDescription = null,
                        tint = onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = if (isDraftSaved) {
                            org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_saved_badge)
                        } else {
                            org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_save_draft_btn)
                        },
                        style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.SemiBold),
                        color = onSurface
                    )
                }
            }

            val canPublish = !isExpired && !isPublishing && draftText.isNotBlank()
            val publishBtnBg = if (!canPublish) {
                MiuixTheme.colorScheme.surfaceContainerHigh
            } else {
                primaryColor
            }
            val publishBtnTextColor = if (!canPublish) {
                onSurfaceVariant
            } else {
                MiuixTheme.colorScheme.onPrimary
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = publishBtnBg,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = canPublish) {
                        onPublishToCanvas()
                    }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isPublishing) {
                        CircularProgressIndicator(
                            colors = ProgressIndicatorDefaults.progressIndicatorColors(foregroundColor = publishBtnTextColor),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_publishing),
                            style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.Bold),
                            color = publishBtnTextColor
                        )
                    } else {
                        Text(
                            text = if (isExpired) {
                                org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_closed_status)
                            } else {
                                org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_publish_btn)
                            },
                            style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.Bold),
                            color = publishBtnTextColor
                        )
                        Spacer(Modifier.size(6.dp))
                        Icon(
                            imageVector = if (isExpired) MiuixIcons.Symbol.Lock.toImageVector() else MiuixIcons.Symbol.Send.toImageVector(),
                            contentDescription = null,
                            tint = publishBtnTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormatIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    val bg = MiuixTheme.colorScheme.surfaceContainerHigh
    val onSurface = MiuixTheme.colorScheme.onSurface

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = onSurface,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}
