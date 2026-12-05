package me.joxquin.notivas.ui.dashboard.components.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.search_clear_history
import me.joxquin.notivas.shared.resources.search_copilot_card_subtitle
import me.joxquin.notivas.shared.resources.search_copilot_card_title
import me.joxquin.notivas.shared.resources.search_filter_labs
import me.joxquin.notivas.shared.resources.search_filter_pending_tasks
import me.joxquin.notivas.shared.resources.search_filter_term_courses
import me.joxquin.notivas.shared.resources.search_quick_filter_forums
import me.joxquin.notivas.shared.resources.search_quick_filter_materials
import me.joxquin.notivas.shared.resources.search_quick_suggestions
import me.joxquin.notivas.shared.resources.search_recent_title
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import me.joxquin.notivas.shared.resources.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchHistorySection(
    recentSearches: List<String>,
    onSelectQuery: (String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    onClearHistory: () -> Unit,
    onAskAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val onSurfaceColor = MiuixTheme.colorScheme.onSurface
    val onVariantColor = MiuixTheme.colorScheme.onSurfaceVariantSummary
    val primaryColor = MiuixTheme.colorScheme.primary
    val containerHigh = MiuixTheme.colorScheme.surfaceContainerHigh

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ─── 1. Búsquedas Recientes ─────────────────────────────────────────
        if (recentSearches.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallTitle(
                        text = stringResource(Res.string.search_recent_title).uppercase(),
                        modifier = Modifier.padding(start = 2.dp)
                    )

                    Text(
                        text = stringResource(Res.string.search_clear_history),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = primaryColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onClearHistory)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    recentSearches.forEach { term ->
                        SearchChip(
                            text = term,
                            leadingIcon = Icons.Default.History,
                            onClick = { onSelectQuery(term) },
                            onDelete = { onRemoveQuery(term) }
                        )
                    }
                }
            }
        }

        // ─── 2. Acceso Directo Copilot IA ────────────────────────────────────
        MiuixCard(
            modifier = Modifier.fillMaxWidth(),
            colors = MiuixCardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainer),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(14.dp),
            pressFeedbackType = PressFeedbackType.Sink,
            onClick = onAskAi
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .squircleSurface(
                            color = MiuixTheme.colorScheme.surfaceContainerHigh,
                            cornerRadius = 10.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.search_copilot_card_title),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = onSurfaceColor
                    )
                    Text(
                        text = stringResource(Res.string.search_copilot_card_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = onVariantColor
                    )
                }
            }
        }

        // ─── 3. Sugerencias Rápidas y Filtros ─────────────────────────────────
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SmallTitle(
                text = stringResource(Res.string.search_quick_suggestions).uppercase(),
                modifier = Modifier.padding(start = 2.dp)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickFilterChip(
                    label = stringResource(Res.string.search_filter_pending_tasks),
                    icon = Icons.Outlined.Assignment,
                    onClick = { onSelectQuery("tarea") }
                )
                QuickFilterChip(
                    label = stringResource(Res.string.search_filter_term_courses),
                    icon = Icons.Outlined.School,
                    onClick = { onSelectQuery("curso") }
                )
                QuickFilterChip(
                    label = stringResource(Res.string.search_quick_filter_forums),
                    icon = Icons.Default.Forum,
                    onClick = { onSelectQuery("foro") }
                )
                QuickFilterChip(
                    label = stringResource(Res.string.search_quick_filter_materials),
                    icon = Icons.Outlined.Description,
                    onClick = { onSelectQuery("semana") }
                )
                QuickFilterChip(
                    label = stringResource(Res.string.search_filter_labs),
                    icon = Icons.Outlined.Assignment,
                    onClick = { onSelectQuery("laboratorio") }
                )
            }
        }
    }
}

@Composable
private fun SearchChip(
    text: String,
    leadingIcon: ImageVector,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val containerColor = MiuixTheme.colorScheme.surfaceContainerHigh
    val contentColor = MiuixTheme.colorScheme.onSurface
    val variantColor = MiuixTheme.colorScheme.onSurfaceVariantSummary

    Surface(
        shape = RoundedCornerShape(9999.dp),
        color = containerColor,
        modifier = Modifier.clip(RoundedCornerShape(9999.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = variantColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = contentColor
            )
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(Res.string.delete),
                    tint = variantColor,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickFilterChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val containerColor = MiuixTheme.colorScheme.surfaceContainer
    val contentColor = MiuixTheme.colorScheme.onSurface
    val primaryColor = MiuixTheme.colorScheme.primary

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor
            )
        }
    }
}
