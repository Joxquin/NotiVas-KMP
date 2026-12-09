package me.joxquin.notivas.ui.foros.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.data.model.CanvasDiscussionTopic
import androidx.compose.foundation.layout.PaddingValues
import top.yukonga.miuix.kmp.basic.Card as Card
import top.yukonga.miuix.kmp.basic.CardDefaults as CardDefaults
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.theme.MiuixTheme
import me.joxquin.notivas.util.DateTimeUtil
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Schedule
import top.yukonga.miuix.kmp.icon.symbol.Timer

private val HTML_TAG_REGEX = Regex("<[^>]*>")
private val HTML_NBSP_REGEX = Regex("&nbsp;")

@Composable
fun ForosCardItem(
    topic: CanvasDiscussionTopic,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nowMs = remember { DateTimeUtil.nowEpochMillis() }
    val dueStr = topic.assignment?.dueAt ?: topic.lockAt ?: topic.assignment?.lockAt
    var isExpired = topic.locked == true
    var dueText = stringResource(Res.string.foro_due_none)
    var isUrgent = false

    if (dueStr != null) {
        val dueComponents = remember(dueStr) { DateTimeUtil.parseIsoToComponents(dueStr) }
        if (dueComponents != null) {
            val diffMs = dueComponents.epochMillis - nowMs
            if (diffMs <= 0) {
                isExpired = true
                dueText = stringResource(Res.string.foro_due_closed)
            } else {
                val hours = diffMs / (1000 * 60 * 60)
                val days = hours / 24

                if (hours <= 24) {
                    isUrgent = true
                    val minutes = diffMs / (1000 * 60)
                    dueText = if (hours > 0) stringResource(Res.string.foro_due_today_hours, hours) else stringResource(Res.string.foro_due_today_minutes, minutes)
                } else {
                    dueText = stringResource(Res.string.foro_due_days, days)
                }
            }
        }
    }

    val points = topic.assignment?.pointsPossible
    val score = topic.assignment?.submission?.score
    val hasPoints = points != null && points > 0
    val isGraded = score != null

    val cardBg = if (isExpired) MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f) else MiuixTheme.colorScheme.surfaceContainer

    val primaryColor = MiuixTheme.colorScheme.primary
    val verifiedColor = MiuixTheme.colorScheme.primary
    val errorColor = MiuixTheme.colorScheme.error
    val errorContainerColor = MiuixTheme.colorScheme.errorContainer
    val onErrorContainerColor = MiuixTheme.colorScheme.onErrorContainer
    val authorName = topic.author?.displayName ?: topic.userName ?: stringResource(Res.string.foros_author_default)
    val repliesCount = topic.discussionSubentryCount ?: 0

    // Limpieza rápida y memoizada de HTML en el preview del mensaje
    val defaultPrompt = stringResource(Res.string.foros_default_message_prompt)
    val rawMessage = topic.message
    val cleanMessage = remember(rawMessage, defaultPrompt) {
        rawMessage
            ?.replace(HTML_TAG_REGEX, " ")
            ?.replace(HTML_NBSP_REGEX, " ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: defaultPrompt
    }

    val cardContent = @Composable {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Fila superior: Curso + Badge de Puntos / Estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MiuixTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = topic.courseName ?: "Canvas",
                        style = MiuixTheme.textStyles.footnote2.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = primaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.width(8.dp))

                if (isExpired) {
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = errorContainerColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = if (isGraded) stringResource(Res.string.foro_graded_closed) else stringResource(Res.string.foro_closed_expired),
                            style = MiuixTheme.textStyles.footnote2.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = onErrorContainerColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else if (hasPoints) {
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = if (isUrgent) errorContainerColor.copy(alpha = 0.15f) else primaryColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = stringResource(Res.string.foro_points_graded, points?.toInt() ?: 0),
                            style = MiuixTheme.textStyles.footnote2.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isUrgent) onErrorContainerColor else primaryColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = MiuixTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = stringResource(Res.string.foro_formative),
                            style = MiuixTheme.textStyles.footnote2.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Título del Foro
            Text(
                text = topic.title,
                style = MiuixTheme.textStyles.body1.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp
                ),
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Resumen de la consigna / mensaje
            Text(
                text = cleanMessage,
                style = MiuixTheme.textStyles.footnote1.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Bloque de nota obtenida si ya está calificado
            if (isGraded && score != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MiuixTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(verifiedColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = verifiedColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        Column {
                            Text(
                                text = stringResource(Res.string.foro_score_obtained),
                                style = MiuixTheme.textStyles.footnote2.copy(fontSize = 10.sp),
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )
                            Text(
                                text = "$score / ${points ?: score} pts",
                                style = MiuixTheme.textStyles.footnote1.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = verifiedColor
                            )
                        }
                    }
                }
            }

            // Metadatos: Vencimiento, respuestas y docente
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isUrgent) MiuixIcons.Symbol.Timer.toImageVector() else MiuixIcons.Symbol.Schedule.toImageVector(),
                        contentDescription = null,
                        tint = if (isUrgent) errorColor else primaryColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = dueText,
                        style = MiuixTheme.textStyles.footnote2.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                        color = if (isUrgent) errorColor else primaryColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Forum,
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(Res.string.foro_replies_count, repliesCount),
                        style = MiuixTheme.textStyles.footnote2.copy(fontSize = 11.sp),
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = authorName,
                        style = MiuixTheme.textStyles.footnote2.copy(fontSize = 11.sp),
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Fila inferior: Estado de participación + Botón de acción
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isExpired) {
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = MiuixTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isUrgent) errorColor else primaryColor)
                            )
                            Text(
                                text = stringResource(Res.string.foro_available_to_participate),
                                style = MiuixTheme.textStyles.footnote2.copy(fontSize = 10.sp),
                                color = MiuixTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(Res.string.foro_closed_status),
                        style = MiuixTheme.textStyles.footnote2.copy(fontSize = 11.sp),
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = primaryColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.foros_btn_enter_forum),
                            style = MiuixTheme.textStyles.footnote1.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MiuixTheme.colorScheme.onPrimary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.defaultColors(color = cardBg),
        insideMargin = PaddingValues(16.dp),
        pressFeedbackType = PressFeedbackType.Sink,
        onClick = onClick
    ) {
        cardContent()
    }
}
