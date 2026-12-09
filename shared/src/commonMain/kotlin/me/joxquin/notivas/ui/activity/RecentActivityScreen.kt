package me.joxquin.notivas.ui.activity

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.data.local.db.entities.ActivityLogEntity
import me.joxquin.notivas.shared.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import me.joxquin.notivas.ui.components.miuix.BackNavigationIcon
import me.joxquin.notivas.ui.components.miuix.MiuixBlurredBar
import me.joxquin.notivas.ui.components.miuix.MiuixPageTopAppBar
import me.joxquin.notivas.ui.components.miuix.miuixPageContentPadding
import me.joxquin.notivas.ui.components.miuix.miuixPageScrollModifiers
import me.joxquin.notivas.ui.components.miuix.rememberMiuixBlurBackdrop
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Schedule

@Composable
fun RecentActivityScreen(
    viewModel: ActivityViewModel,
    onBack: () -> Unit,
    onNavigateToAssignment: (assignmentId: Long) -> Unit,
    onNavigateToForum: (topicId: Long) -> Unit,
    onOpenUrl: (url: String) -> Unit,
    lazyListState: LazyListState,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    val isScrolled by androidx.compose.runtime.remember {
        androidx.compose.runtime.derivedStateOf {
            lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 40
        }
    }

    val backdrop = me.joxquin.notivas.ui.components.miuix.rememberMiuixBlurBackdrop()
    val scrollBehavior = top.yukonga.miuix.kmp.basic.MiuixScrollBehavior()

    top.yukonga.miuix.kmp.basic.Scaffold(
        popupHost = {},
        topBar = {
            me.joxquin.notivas.ui.components.miuix.MiuixBlurredBar(
                backdrop = backdrop) {
                me.joxquin.notivas.ui.components.miuix.MiuixPageTopAppBar(
                    title = stringResource(Res.string.recent_activity_title),
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        me.joxquin.notivas.ui.components.miuix.BackNavigationIcon(onClick = onBack)
                    },
                    bottomContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            InputField(
                                query = uiState.searchQuery,
                                onQueryChange = { viewModel.onSearchQueryChange(it) },
                                onSearch = { viewModel.onSearchQueryChange(it) },
                                label = stringResource(Res.string.recent_activity_search_hint),
                                expanded = false,
                                onExpandedChange = {},
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        val contentPadding = me.joxquin.notivas.ui.components.miuix.miuixPageContentPadding(
            innerPadding = innerPadding,
            outerPadding = PaddingValues(bottom = 24.dp),
            extraStart = 16.dp,
            extraEnd = 16.dp,
            extraBottom = 16.dp,
        )
        Box(
            modifier = if (backdrop != null) {
                Modifier.fillMaxSize().layerBackdrop(backdrop)
            } else {
                Modifier.fillMaxSize()
            }
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.miuixPageScrollModifiers(scrollBehavior),
                contentPadding = contentPadding,
                overscrollEffect = null,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Chips horizontales de filtrado rápido
                item {
                    ActivityFilterChipsRow(
                        selectedFilter = uiState.selectedFilter,
                        totalCount = uiState.totalCount,
                        onFilterSelected = { viewModel.onFilterSelected(it) }
                    )
                }

                // Contenido agrupado por fecha
                if (uiState.groupedActivities.isEmpty()) {
                    item {
                        EmptyActivityPlaceholder()
                    }
                } else {
                    uiState.groupedActivities.forEach { (group, items) ->
                        item {
                            ActivityGroupHeader(
                                group = group,
                                count = items.size
                            )
                        }

                        items(items, key = { it.id }) { log ->
                            MiuixActivityCard(
                                log = log,
                                onCardClick = {
                                    handleItemClick(log, onNavigateToAssignment, onNavigateToForum, onOpenUrl)
                                }
                            )
                        }
                    }
                }
            }
            top.yukonga.miuix.kmp.basic.VerticalScrollBar(
                adapter = top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter(lazyListState),
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                trackPadding = contentPadding
            )
        }
    }
}

private fun handleItemClick(
    log: ActivityLogEntity,
    onNavigateToAssignment: (Long) -> Unit,
    onNavigateToForum: (Long) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    when (log.type) {
        "ASSIGNMENT_SUBMISSION", "DRIVE_SYNC", "CANVAS_NOTIFICATION" -> {
            log.targetId?.let { onNavigateToAssignment(it) }
                ?: log.actionUrl?.let { onOpenUrl(it) }
        }
        "FORUM_POST" -> {
            log.targetId?.let { onNavigateToForum(it) }
                ?: log.actionUrl?.let { onOpenUrl(it) }
        }
        else -> {
            log.targetId?.let { onNavigateToAssignment(it) }
                ?: log.actionUrl?.let { onOpenUrl(it) }
        }
    }
}

@Composable
private fun ActivityFilterChipsRow(
    selectedFilter: ActivityFilter,
    totalCount: Int,
    onFilterSelected: (ActivityFilter) -> Unit,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ActivityFilter.entries.forEach { filter ->
            val isSelected = selectedFilter == filter
            val label = when (filter) {
                ActivityFilter.TODOS -> stringResource(Res.string.recent_activity_filter_all, totalCount)
                ActivityFilter.SUBMISSIONS -> stringResource(Res.string.recent_activity_filter_submissions)
                ActivityFilter.FORUMS -> stringResource(Res.string.recent_activity_filter_forums)
                ActivityFilter.NOTIFICATIONS -> stringResource(Res.string.recent_activity_filter_notifications)
                ActivityFilter.DRIVE -> stringResource(Res.string.recent_activity_filter_drive)
            }

            val bgColor = if (isSelected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.surfaceContainer

            val textColor = if (isSelected) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSurfaceVariantSummary

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(bgColor)
                    .clickable { onFilterSelected(filter) }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun ActivityGroupHeader(
    group: ActivityTimeGroup,
    count: Int,
) {
    val title = when (group) {
        ActivityTimeGroup.HOY -> stringResource(Res.string.recent_activity_section_today)
        ActivityTimeGroup.AYER -> stringResource(Res.string.recent_activity_section_yesterday)
        ActivityTimeGroup.ESTA_SEMANA -> stringResource(Res.string.recent_activity_section_this_week)
        ActivityTimeGroup.ANTERIORES -> stringResource(Res.string.recent_activity_section_older)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val dotColor = if (group == ActivityTimeGroup.HOY) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.outline
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface
            )
        }

        Text(
            text = stringResource(Res.string.recent_activity_records_count, count),
            fontSize = 12.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )
    }
}

@Composable
private fun MiuixActivityCard(
    log: ActivityLogEntity,
    onCardClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainer),
        insideMargin = PaddingValues(16.dp),
        pressFeedbackType = PressFeedbackType.Sink,
        onClick = onCardClick
    ) {
        ActivityCardContent(
            log = log,
            onCardClick = onCardClick
        )
    }
}

@Composable
private fun ActivityCardContent(
    log: ActivityLogEntity,
    onCardClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Encabezado del Card: Chip de Curso + Badge de Tipo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val courseText = remember(log.courseCode, log.courseName) {
                me.joxquin.notivas.util.CourseUtil.extractCourseTag(log.courseCode, log.courseName)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        MiuixTheme.colorScheme.surfaceContainerHigh
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = courseText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurface
                )
            }

            ActivityTypeBadge(type = log.type)
        }

        // Título y Descripción del Evento
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = log.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )
            Text(
                text = log.description,
                fontSize = 13.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                lineHeight = 18.sp
            )
        }

        // Pie de Card: Horas y Botón de Acción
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
                    imageVector = MiuixIcons.Symbol.Schedule.toImageVector(),
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
                Text(
                    text = formatRelativeTime(log.timestamp),
                    fontSize = 12.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }

            // Botón de Acción contextual
            ActivityActionButton(
                type = log.type,
                onClick = onCardClick
            )
        }
    }
}

@Composable
private fun ActivityTypeBadge(
    type: String,
) {
    val (label, icon, containerColor, contentColor) = when (type) {
        "ASSIGNMENT_SUBMISSION" -> {
            val bg = MiuixTheme.colorScheme.surfaceContainerHighest
            val text = MiuixTheme.colorScheme.primary
            Quad("Entrega Canvas", Icons.Default.CheckCircle, bg, text)
        }
        "FORUM_POST" -> {
            val bg = MiuixTheme.colorScheme.surfaceContainerHighest
            val text = MiuixTheme.colorScheme.primary
            Quad("Foro participado", Icons.Default.Forum, bg, text)
        }
        "CANVAS_NOTIFICATION" -> {
            val bg = MiuixTheme.colorScheme.surfaceContainerHighest
            val text = MiuixTheme.colorScheme.primary
            Quad("Notificación Canvas", Icons.Default.NotificationsActive, bg, text)
        }
        "DRIVE_SYNC" -> {
            val bg = MiuixTheme.colorScheme.surfaceContainerHighest
            val text = MiuixTheme.colorScheme.primary
            Quad("Drive Sync", Icons.Default.CloudSync, bg, text)
        }
        else -> {
            val bg = MiuixTheme.colorScheme.surfaceContainerHighest
            val text = MiuixTheme.colorScheme.onSurface
            Quad("Actividad", Icons.Default.Star, bg, text)
        }
    }

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = contentColor
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

@Composable
private fun ActivityActionButton(
    type: String,
    onClick: () -> Unit
) {
    val (label, icon) = when (type) {
        "ASSIGNMENT_SUBMISSION" -> stringResource(Res.string.recent_activity_action_view_receipt) to Icons.AutoMirrored.Filled.ArrowForward
        "FORUM_POST" -> stringResource(Res.string.recent_activity_action_view_thread) to Icons.AutoMirrored.Filled.ArrowForward
        "CANVAS_NOTIFICATION" -> stringResource(Res.string.recent_activity_action_view_assignment) to Icons.AutoMirrored.Filled.ArrowForward
        else -> stringResource(Res.string.recent_activity_action_open_document) to Icons.AutoMirrored.Outlined.OpenInNew
    }

    val containerColor = MiuixTheme.colorScheme.primary
    val contentColor = MiuixTheme.colorScheme.onPrimary

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = contentColor
        )
    }
}

@Composable
private fun EmptyActivityPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.recent_activity_empty_title),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MiuixTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(Res.string.recent_activity_empty_desc),
            fontSize = 13.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun formatRelativeTime(timestamp: Long): String {
    if (timestamp <= 0L) return stringResource(Res.string.activity_time_recent)
    val now = me.joxquin.notivas.util.DateTimeUtil.nowEpochMillis()
    val diff = (now - timestamp).coerceAtLeast(0L)
    val mins = diff / (60 * 1000)
    val hours = diff / (3600 * 1000)
    val days = diff / (24 * 3600 * 1000)

    // Un solo formato ("Hace 5 min", "Hace 3 h", "Ayer", "Hace 2 días"). Antes decía
    // "Hoy, hace 23 h" aunque hubiera sido ayer, y los textos estaban fijos en español.
    return when {
        mins < 5 -> stringResource(Res.string.activity_time_just_now)
        mins < 60 -> stringResource(Res.string.activity_time_minutes_format, mins.toInt())
        hours < 24 -> stringResource(Res.string.activity_time_hours_format, hours.toInt())
        days == 1L -> stringResource(Res.string.activity_time_yesterday)
        days < 7 -> stringResource(Res.string.activity_time_days_format, days.toInt())
        else -> stringResource(Res.string.activity_time_over_week)
    }
}
