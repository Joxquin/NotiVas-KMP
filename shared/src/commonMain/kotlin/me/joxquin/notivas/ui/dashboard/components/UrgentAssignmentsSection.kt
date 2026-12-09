package me.joxquin.notivas.ui.dashboard.components

import top.yukonga.miuix.kmp.theme.MiuixTheme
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Timer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*
import me.joxquin.notivas.ui.dashboard.AssignmentUiModel
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Timer

@Composable
fun UrgentAssignmentsSection(
    urgentAssignments: List<AssignmentUiModel>,
    onViewAll: () -> Unit,
    onAssignmentClick: (AssignmentUiModel) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.urgent_tasks_title),
                    style = MiuixTheme.textStyles.body1.copy(fontWeight = FontWeight.Bold),
                    color = MiuixTheme.colorScheme.onSurface
                )
                val count = urgentAssignments.size
                if (count > 0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MiuixTheme.colorScheme.errorContainer,
                        contentColor = MiuixTheme.colorScheme.onErrorContainer
                    ) {
                        Text(
                            text = stringResource(Res.string.urgent_badge_count, count),
                            style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onViewAll)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.view_all),
                    style = MiuixTheme.textStyles.footnote1.copy(fontWeight = FontWeight.SemiBold),
                    color = MiuixTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (urgentAssignments.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                cornerRadius = 22.dp,
                colors = CardDefaults.defaultColors(
                    color = MiuixTheme.colorScheme.surfaceContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MiuixTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AssignmentTurnedIn,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "¡Todo al día!",
                            style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.Bold),
                            color = MiuixTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "No tienes entregas programadas para hoy ni mañana.",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(urgentAssignments, key = { it.assignment.id }) { item ->
                    UrgentCard(
                        item = item,
                        onClick = { onAssignmentClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun HeroUrgentCardMock(
    courseTag: String,
    timeRemaining: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        cornerRadius = 26.dp,
        colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainerHigh),
        modifier = modifier
            .width(300.dp)
            .height(180.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MiuixTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = courseTag,
                                style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.Bold),
                                color = MiuixTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MiuixTheme.colorScheme.tertiaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = MiuixIcons.Symbol.Timer.toImageVector(),
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = timeRemaining,
                                    style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.Bold),
                                    color = MiuixTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = title,
                        style = MiuixTheme.textStyles.body1.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 22.sp
                        ),
                        color = MiuixTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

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
                            imageVector = Icons.Default.AssignmentTurnedIn,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Rúbrica en PDF",
                            style = MiuixTheme.textStyles.footnote2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MiuixTheme.colorScheme.onSurface,
                        contentColor = MiuixTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Resolver",
                                style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.Bold)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecondUrgentCardMock(
    courseTag: String,
    deadline: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        cornerRadius = 26.dp,
        colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surface),
        modifier = modifier
            .width(280.dp)
            .height(180.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MiuixTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = courseTag,
                            style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.Bold),
                            color = MiuixTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MiuixTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = deadline,
                            style = MiuixTheme.textStyles.footnote2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = title,
                    style = MiuixTheme.textStyles.body1.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    listOf("LM", "CR", "+2").forEach { label ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MiuixTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MiuixTheme.textStyles.footnote2.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = MiuixTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MiuixTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = "Ver avance",
                        style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.SemiBold),
                        color = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun UrgentCard(
    item: AssignmentUiModel,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val now = me.joxquin.notivas.util.DateTimeUtil.nowEpochMillis()
    val dueComp = item.assignment.dueAt?.let { me.joxquin.notivas.util.DateTimeUtil.parseIsoToComponents(it) }
    val dueEpoch = dueComp?.epochMillis
    val isOverdue = dueEpoch != null && dueEpoch < now
    val diffMillis = if (dueEpoch != null) dueEpoch - now else null
    val isWithin12Hours = diffMillis != null && diffMillis in 1..(12 * 3600 * 1000L)
    val today = me.joxquin.notivas.util.DateTimeUtil.nowLocalDate()
    val tomorrow = me.joxquin.notivas.util.DateTimeUtil.addDays(today, 1)
    val isDueToday = dueComp != null && dueComp.date == today
    val isDueTomorrow = dueComp != null && dueComp.date == tomorrow

    val timeBadgeText = when {
        isOverdue -> "Vencida"
        isWithin12Hours && diffMillis != null -> {
            val hoursLeft = (diffMillis / (3600 * 1000L)).toInt()
            if (hoursLeft <= 0) "< 1h" else "En ${hoursLeft}h"
        }
        isDueToday -> "Hoy"
        isDueTomorrow -> "Mañana"
        diffMillis != null && diffMillis > 0 -> {
            val hoursLeft = (diffMillis / (3600 * 1000L)).toInt()
            "En ${hoursLeft}h"
        }
        else -> "Pendiente"
    }

    val barColor = when {
        isOverdue -> MiuixTheme.colorScheme.error
        isWithin12Hours || isDueToday -> MiuixTheme.colorScheme.tertiaryContainer
        else -> MiuixTheme.colorScheme.primary
    }

    val (badgeBg, badgeText) = when {
        isOverdue -> Pair(MiuixTheme.colorScheme.errorContainer, MiuixTheme.colorScheme.onErrorContainer)
        isWithin12Hours || isDueToday -> Pair(MiuixTheme.colorScheme.tertiaryContainer, MiuixTheme.colorScheme.onTertiaryContainer)
        else -> Pair(MiuixTheme.colorScheme.surfaceContainerHigh, MiuixTheme.colorScheme.onSurface)
    }

    val ptsText = item.assignment.pointsPossible?.let { "${it.toInt()} pts" } ?: "20 pts"

    Card(
        cornerRadius = 24.dp,
        colors = CardDefaults.defaultColors(
            color = MiuixTheme.colorScheme.surfaceContainer
        ),
        modifier = modifier
            .width(285.dp)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Barra lateral de urgencia (5dp)
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(140.dp)
                    .background(barColor)
            )

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .padding(start = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Fila Superior: Nombre del Curso + Badge de Tiempo Restante
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MiuixTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = item.courseName.take(16),
                            style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.Medium),
                            color = MiuixTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = timeBadgeText,
                            style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.Bold),
                            color = badgeText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                // Título de la Tarea
                Text(
                    text = item.assignment.name,
                    style = MiuixTheme.textStyles.body2.copy(
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp
                    ),
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Fila Inferior: Puntos/Modalidad + Badge de Estado Pendiente
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MiuixTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = "$ptsText • Virtual",
                            style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.SemiBold),
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = badgeBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AssignmentTurnedIn,
                                contentDescription = null,
                                tint = badgeText,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Pendiente",
                                style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.Medium),
                                color = badgeText
                            )
                        }
                    }
                }
            }
        }
    }
}