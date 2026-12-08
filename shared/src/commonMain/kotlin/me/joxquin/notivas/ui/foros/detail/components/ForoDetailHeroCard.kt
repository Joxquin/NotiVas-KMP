package me.joxquin.notivas.ui.foros.detail.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.data.model.CanvasDiscussionTopic
import top.yukonga.miuix.kmp.basic.Card as Card
import top.yukonga.miuix.kmp.theme.MiuixTheme
import me.joxquin.notivas.util.DateTimeUtil
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Schedule

@Composable
fun ForoDetailHeroCard(
    topic: CanvasDiscussionTopic,
    modifier: Modifier = Modifier
) {
    val nowMs = DateTimeUtil.nowEpochMillis()
    val dueStr = topic.assignment?.dueAt ?: topic.lockAt ?: topic.assignment?.lockAt
    var isExpired = topic.locked == true
    var dueText = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_due_none)
    var isUrgent = false

    if (dueStr != null) {
        val dueComponents = DateTimeUtil.parseIsoToComponents(dueStr)
        if (dueComponents != null) {
            val diffMs = dueComponents.epochMillis - nowMs
            if (diffMs <= 0) {
                isExpired = true
                dueText = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_due_closed)
            } else {
                val totalHours = diffMs / (1000 * 60 * 60)
                val today = DateTimeUtil.nowLocalDate()
                val tomorrow = DateTimeUtil.addDays(today, 1)

                when {
                    dueComponents.date == tomorrow -> {
                        dueText = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.urgent_due_tomorrow)
                        isUrgent = true
                    }
                    dueComponents.date == today -> {
                        if (totalHours > 0) {
                            dueText = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.urgent_due_hours_format, totalHours.toInt())
                        } else {
                            dueText = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.bento_foros_soon)
                        }
                        isUrgent = true
                    }
                    else -> {
                        val days = maxOf(2, (diffMs / (1000L * 60 * 60 * 24)).toInt())
                        dueText = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foro_due_days, days)
                    }
                }
            }
        }
    }

    val authorInitials = rememberInitials(topic.author?.displayName ?: topic.userName ?: "Canvas")
    val defaultAuthor = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_author_default)
    val authorName = topic.author?.displayName ?: topic.userName ?: defaultAuthor

    val dueColor = when {
        isExpired -> MiuixTheme.colorScheme.error
        isUrgent -> MiuixTheme.colorScheme.secondary
        else -> MiuixTheme.colorScheme.onSurfaceVariantSummary
    }
    Card(
        cornerRadius = 18.dp,
        colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainer),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Fila 1: Badges de Curso y Puntaje
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val points = topic.assignment?.pointsPossible
                if (points != null && points > 0) {
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = MiuixTheme.colorScheme.primary.copy(alpha = 0.18f),
                        modifier = Modifier.clip(RoundedCornerShape(9999.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Grade,
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${points.toInt()} Pts • Calificado",
                                style = MiuixTheme.textStyles.footnote2.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                color = MiuixTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Fila 2: Título Principal
            Text(
                text = topic.title,
                style = MiuixTheme.textStyles.title1.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                color = MiuixTheme.colorScheme.onSurface,
                lineHeight = 24.sp
            )

            // Fila 3: Datos del Docente / Autor y Fecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MiuixTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = authorInitials,
                            style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.Bold),
                            color = MiuixTheme.colorScheme.primary
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = authorName,
                            style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.SemiBold),
                            color = MiuixTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = stringResource(Res.string.cd_verified),
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Docente Canvas",
                            style = MiuixTheme.textStyles.footnote1.copy(fontSize = 11.sp),
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                        Text(
                            text = "•",
                            style = MiuixTheme.textStyles.footnote1.copy(fontSize = 11.sp),
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = MiuixIcons.Symbol.Schedule.toImageVector(),
                                contentDescription = null,
                                tint = dueColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = dueText,
                                style = MiuixTheme.textStyles.footnote1.copy(
                                    fontSize = 11.sp,
                                    fontWeight = if (isExpired || isUrgent) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = dueColor
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun rememberInitials(name: String): String {
    val clean = name.trim().replace("Prof.", "").replace("Dr.", "").replace("Dra.", "").trim()
    val parts = clean.split(" ").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        parts.isNotEmpty() && parts[0].isNotEmpty() -> "${parts[0].first()}".uppercase()
        else -> "C"
    }
}
