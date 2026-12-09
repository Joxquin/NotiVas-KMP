package me.joxquin.notivas.ui.copilot.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.util.CanvasDeepLinkHandler
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Schedule

enum class ResourceCardType {
    ASSIGNMENT,
    FORUM,
    MATERIAL,
    LINK
}

/**
 * Tarjeta interactiva integrada en las respuestas de Copilot IA.
 * Respeta 100% la paleta dinámica del sistema (Monet / Material You en Android y MIUIX en HyperOS),
 * adaptándose perfectamente a temas oscuros y claros sin colores fijos ni discordantes.
 */
@Composable
fun CopilotResourceCard(
    card: CopilotContentBlock.ResourceCardBlock,
    onOpenAssignmentDraft: ((Long, String) -> Unit)? = null,
    onOpenForoDetail: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // ─── RESOLUCIÓN DINÁMICA DE COLORES DE LA APP (MONET / MIUIX) ───
    val primaryColor: Color = MiuixTheme.colorScheme.primary

    val onPrimaryColor: Color = MiuixTheme.colorScheme.onPrimary

    val containerColor: Color = MiuixTheme.colorScheme.surfaceContainer

    val surfaceHighColor: Color = MiuixTheme.colorScheme.surfaceContainerHigh

    val onSurfaceColor: Color = MiuixTheme.colorScheme.onSurface

    val onSurfaceSecondaryColor: Color = MiuixTheme.colorScheme.onSurfaceSecondary

    val iconBoxBg: Color = MiuixTheme.colorScheme.primary.copy(alpha = 0.12f)

    val iconTint: Color = MiuixTheme.colorScheme.primary

    val borderColor: Color = MiuixTheme.colorScheme.outline.copy(alpha = 0.15f)

    val (typeIcon: ImageVector, actionText: String) = when (card.type) {
        ResourceCardType.ASSIGNMENT -> Pair(Icons.Default.AssignmentTurnedIn, "Ver consigna")
        ResourceCardType.FORUM -> Pair(Icons.Default.Forum, "Abrir debate")
        ResourceCardType.MATERIAL -> Pair(Icons.Default.FolderOpen, "Ver material")
        ResourceCardType.LINK -> Pair(Icons.Default.OpenInBrowser, "Abrir enlace")
    }

    val onPrimaryClick: () -> Unit = {
        when (card.type) {
            ResourceCardType.ASSIGNMENT -> {
                if (card.assignmentId != null) {
                    onOpenAssignmentDraft?.invoke(card.assignmentId, card.courseName ?: "")
                } else if (!card.url.isNullOrBlank()) {
                    CanvasDeepLinkHandler.openCanvasUrl(card.url)
                }
            }
            ResourceCardType.FORUM -> {
                if (card.forumTopicId != null) {
                    onOpenForoDetail?.invoke(card.forumTopicId)
                } else if (!card.url.isNullOrBlank()) {
                    CanvasDeepLinkHandler.openCanvasUrl(card.url)
                } else {
                    onOpenForoDetail?.invoke(0L)
                }
            }
            ResourceCardType.MATERIAL,
            ResourceCardType.LINK -> {
                if (!card.url.isNullOrBlank()) {
                    CanvasDeepLinkHandler.openCanvasUrl(card.url)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .squircleSurface(
                color = containerColor,
                cornerRadius = 16.dp
            )
            .squircleBorder(
                width = 1.dp,
                color = borderColor,
                cornerRadius = 16.dp
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onPrimaryClick
            )
            .padding(12.dp)
    ) {
        ResourceCardBody(
            card = card,
            primaryColor = primaryColor,
            onPrimaryColor = onPrimaryColor,
            surfaceHighColor = surfaceHighColor,
            onSurfaceColor = onSurfaceColor,
            onSurfaceSecondaryColor = onSurfaceSecondaryColor,
            iconBoxBg = iconBoxBg,
            iconTint = iconTint,
            typeIcon = typeIcon,
            actionText = actionText,

            onPrimaryClick = onPrimaryClick
        )
    }
}

@Composable
private fun ResourceCardBody(
    card: CopilotContentBlock.ResourceCardBlock,
    primaryColor: Color,
    onPrimaryColor: Color,
    surfaceHighColor: Color,
    onSurfaceColor: Color,
    onSurfaceSecondaryColor: Color,
    iconBoxBg: Color,
    iconTint: Color,
    typeIcon: ImageVector,
    actionText: String,
    onPrimaryClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Fila Superior (Opcional): Badge del curso + Puntos + Botón Canvas/Web
        val hasCourse = !card.courseName.isNullOrBlank()
        val hasPoints = card.pointsPossible != null && card.pointsPossible > 0
        val hasUrl = !card.url.isNullOrBlank()

        if (hasCourse || hasPoints || hasUrl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (hasCourse) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = surfaceHighColor,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = card.courseName.orEmpty(),
                                style = MiuixTheme.textStyles.footnote1.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                color = primaryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (hasPoints) {
                        Text(
                            text = "• ${card.pointsPossible?.toInt()} pts",
                            style = MiuixTheme.textStyles.footnote2.copy(fontSize = 10.5.sp),
                            color = onSurfaceSecondaryColor,
                            maxLines = 1
                        )
                    }
                }

                if (hasUrl) {
                    IconButton(
                        onClick = { CanvasDeepLinkHandler.openCanvasUrl(card.url!!) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInBrowser,
                            contentDescription = stringResource(Res.string.cd_open_in_browser),
                            tint = onSurfaceSecondaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Fila Principal: Icono + Título/Vencimiento + Botón de Acción
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono del recurso en caja redondeada
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBoxBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = typeIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Textos del centro: Título y Fecha
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = card.title,
                    style = MiuixTheme.textStyles.body1.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                    color = onSurfaceColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!card.dueDate.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = MiuixIcons.Symbol.Schedule.toImageVector(),
                            contentDescription = null,
                            tint = onSurfaceSecondaryColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = card.dueDate,
                            style = MiuixTheme.textStyles.footnote2.copy(fontSize = 11.5.sp),
                            color = onSurfaceSecondaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Botón de Acción primario en color de la app (Monet / MIUIX Primary)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = primaryColor,
                contentColor = onPrimaryColor
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = actionText,
                        style = MiuixTheme.textStyles.footnote1.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
