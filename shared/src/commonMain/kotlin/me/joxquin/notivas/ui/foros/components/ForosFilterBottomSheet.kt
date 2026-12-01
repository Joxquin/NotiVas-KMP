package me.joxquin.notivas.ui.foros.components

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import me.joxquin.notivas.data.local.AppThemeStyle
import me.joxquin.notivas.data.model.Course
import me.joxquin.notivas.ui.components.miuix.GlassSheetHeaderAction
import me.joxquin.notivas.ui.foros.DiscussionFilterTab
import me.joxquin.notivas.ui.foros.DiscussionSortOption
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import androidx.compose.foundation.layout.navigationBarsPadding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForosFilterBottomSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    selectedTab: DiscussionFilterTab,
    onTabSelected: (DiscussionFilterTab) -> Unit,
    totalCount: Int,
    withPointsCount: Int,
    withoutPointsCount: Int,
    expiredCount: Int,
    courses: List<Course>,
    selectedCourseId: Long?,
    onCourseSelected: (Long?) -> Unit,
    sortOption: DiscussionSortOption,
    onSortOptionSelected: (DiscussionSortOption) -> Unit,
    themeStyle: AppThemeStyle,
    backdrop: Backdrop? = null,
    isWeeksReversed: Boolean = true,
    onWeeksReversedChange: (Boolean) -> Unit = {}
) {
    val filterListState = rememberLazyListState()
    val headerScrollOffset = remember(filterListState) {
        derivedStateOf {
            if (filterListState.firstVisibleItemIndex == 0) {
                filterListState.firstVisibleItemScrollOffset.toFloat()
            } else {
                10_000f
            }
        }
    }

    if (themeStyle == AppThemeStyle.MIUIX) {
        GlassBottomSheet(
            title = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_sheet_title),
            show = show,
            onDismissRequest = onDismissRequest,
            backdrop = backdrop,
            progressiveBlur = true,
            scrollOffset = { headerScrollOffset.value },
            startAction = {
                val dismissState = LocalDismissState.current
                GlassSheetHeaderAction(
                    onClick = { dismissState?.invoke() ?: onDismissRequest() },
                    imageVector = MiuixIcons.Symbol.Close1.toImageVector(),
                    contentDescription = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.close),
                )
            },
            endAction = {
                val dismissState = LocalDismissState.current
                GlassSheetHeaderAction(
                    onClick = { dismissState?.invoke() ?: onDismissRequest() },
                    imageVector = MiuixIcons.Symbol.Ok.toImageVector(),
                    contentDescription = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_action_done),
                )
            }
        ) { innerPadding ->
            LazyColumn(
                state = filterListState,
                contentPadding = PaddingValues(top = innerPadding.calculateTopPadding()),
                modifier = Modifier
                    .fillMaxWidth()
                    .scrollEndHaptic()
                    .navigationBarsPadding()
            ) {
                // Sección 1: Estado del Foro
                item {
                    SmallTitle(
                        text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_section_category),
                        insideMargin = PaddingValues(16.dp, 8.dp)
                    )
                    Card(
                        modifier = Modifier.padding(bottom = 12.dp),
                        colors = CardDefaults.defaultColors(
                            color = MiuixTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        DiscussionFilterTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            val label = when (tab) {
                                DiscussionFilterTab.TODOS -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_tab_all)
                                DiscussionFilterTab.CON_PUNTOS -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_tab_points)
                                DiscussionFilterTab.SIN_PUNTOS -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_tab_no_points)
                                DiscussionFilterTab.VENCIDOS -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_tab_expired)
                            }
                            val count = when (tab) {
                                DiscussionFilterTab.TODOS -> totalCount
                                DiscussionFilterTab.CON_PUNTOS -> withPointsCount
                                DiscussionFilterTab.SIN_PUNTOS -> withoutPointsCount
                                DiscussionFilterTab.VENCIDOS -> expiredCount
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onTabSelected(tab) }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = if (isSelected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = count.toString(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (isSelected) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSurfaceVariantSummary
                                            )
                                        }
                                    }

                                    if (isSelected) {
                                        top.yukonga.miuix.kmp.basic.Icon(
                                            imageVector = MiuixIcons.Symbol.Ok.toImageVector(),
                                            contentDescription = null,
                                            tint = MiuixTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Sección 2: Curso
                item {
                    val allCoursesLabel = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_all_courses)
                    val courseOptions = listOf(allCoursesLabel) + courses.map { it.name }
                    val currentCourseIndex = if (selectedCourseId == null) 0 else {
                        val idx = courses.indexOfFirst { it.id == selectedCourseId }
                        if (idx >= 0) idx + 1 else 0
                    }

                    SmallTitle(
                        text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_section_subject),
                        insideMargin = PaddingValues(16.dp, 8.dp)
                    )
                    Card(
                        modifier = Modifier.padding(bottom = 12.dp),
                        colors = CardDefaults.defaultColors(
                            color = MiuixTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        GlassDropdownPreference(
                            title = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_selected_course),
                            items = courseOptions,
                            selectedIndex = currentCourseIndex,
                            onSelectedIndexChange = { index ->
                                if (index == 0) {
                                    onCourseSelected(null)
                                } else {
                                    val course = courses.getOrNull(index - 1)
                                    onCourseSelected(course?.id)
                                }
                            },
                            backdrop = backdrop
                        )
                    }
                }

                // Sección 3: Criterio de Ordenamiento
                item {
                    val sortOptions = DiscussionSortOption.entries.map { option ->
                        when (option) {
                            DiscussionSortOption.DUE_DATE_ASC -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_sort_due_asc)
                            DiscussionSortOption.DUE_DATE_DESC -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_sort_due_desc)
                            DiscussionSortOption.RECENT_POSTED -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_sort_recent)
                            DiscussionSortOption.MOST_REPLIES -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_sort_replies)
                            DiscussionSortOption.TITLE_ASC -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_sort_title_asc)
                        }
                    }
                    val currentSortIndex = DiscussionSortOption.entries.indexOf(sortOption).coerceAtLeast(0)

                    SmallTitle(
                        text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_section_sort),
                        insideMargin = PaddingValues(16.dp, 8.dp)
                    )
                    Card(
                        modifier = Modifier.padding(bottom = 12.dp),
                        colors = CardDefaults.defaultColors(
                            color = MiuixTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        GlassDropdownPreference(
                            title = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_sort_criteria),
                            items = sortOptions,
                            selectedIndex = currentSortIndex,
                            onSelectedIndexChange = { index ->
                                val selected = DiscussionSortOption.entries.getOrNull(index) ?: DiscussionSortOption.DUE_DATE_ASC
                                onSortOptionSelected(selected)
                            },
                            backdrop = backdrop
                        )
                    }

                    // Sección 4: Orden de semanas
                    val weeksOrderOptions = listOf(
                        org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_weeks_order_desc),
                        org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_weeks_order_asc)
                    )
                    val selectedWeeksOrderIndex = if (isWeeksReversed) 0 else 1

                    SmallTitle(
                        text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_section_weeks_order),
                        insideMargin = PaddingValues(16.dp, 8.dp)
                    )
                    Card(
                        modifier = Modifier.padding(bottom = 12.dp),
                        colors = CardDefaults.defaultColors(
                            color = MiuixTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        GlassDropdownPreference(
                            title = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_section_weeks_order),
                            items = weeksOrderOptions,
                            selectedIndex = selectedWeeksOrderIndex,
                            onSelectedIndexChange = { index ->
                                onWeeksReversedChange(index == 0)
                            },
                            backdrop = backdrop
                        )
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
    } else {
        // Material Design 3 Window Bottom Sheet (Natively supports back gesture & hardware back button)
        WindowBottomSheet(
            show = show,
            onDismissRequest = onDismissRequest,
            backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow,
            dragHandleColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            insideMargin = androidx.compose.ui.unit.DpSize(0.dp, 0.dp),
            cornerRadius = 28.dp
        ) {
            val dismissState = LocalDismissState.current
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_sheet_title),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_sheet_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            IconButton(onClick = { dismissState?.invoke() }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.close),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }

                    // Categoría / Estado
                    item {
                        Text(
                            text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_section_category),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DiscussionFilterTab.entries.forEach { tab ->
                                val isSelected = selectedTab == tab
                                val label = when (tab) {
                                    DiscussionFilterTab.TODOS -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_tab_all)
                                    DiscussionFilterTab.CON_PUNTOS -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_tab_points)
                                    DiscussionFilterTab.SIN_PUNTOS -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_tab_no_points)
                                    DiscussionFilterTab.VENCIDOS -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_tab_expired)
                                }
                                val count = when (tab) {
                                    DiscussionFilterTab.TODOS -> totalCount
                                    DiscussionFilterTab.CON_PUNTOS -> withPointsCount
                                    DiscussionFilterTab.SIN_PUNTOS -> withoutPointsCount
                                    DiscussionFilterTab.VENCIDOS -> expiredCount
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onTabSelected(tab) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = count.toString(),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Curso
                    item {
                        Text(
                            text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_section_subject),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            val allCoursesLabel = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_all_courses)
                            val allCoursesOption = Course(id = -1L, name = allCoursesLabel, courseCode = "")
                            val courseList = listOf(allCoursesOption) + courses

                            courseList.forEach { course ->
                                val isSelected = if (course.id == -1L) selectedCourseId == null else selectedCourseId == course.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (course.id == -1L) {
                                                onCourseSelected(null)
                                            } else {
                                                onCourseSelected(course.id)
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = course.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Ordenamiento
                    item {
                        Text(
                            text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_section_sort),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DiscussionSortOption.entries.forEach { option ->
                                val isSelected = sortOption == option
                                val optionDisplayName = when (option) {
                                    DiscussionSortOption.DUE_DATE_ASC -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_sort_due_asc)
                                    DiscussionSortOption.DUE_DATE_DESC -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_sort_due_desc)
                                    DiscussionSortOption.RECENT_POSTED -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_sort_recent)
                                    DiscussionSortOption.MOST_REPLIES -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_sort_replies)
                                    DiscussionSortOption.TITLE_ASC -> org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_sort_title_asc)
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSortOptionSelected(option) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = optionDisplayName,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Orden de semanas
                    item {
                        Text(
                            text = org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_filter_section_weeks_order),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            val options = listOf(
                                true to org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_weeks_order_desc),
                                false to org.jetbrains.compose.resources.stringResource(me.joxquin.notivas.shared.resources.Res.string.foros_weeks_order_asc)
                            )
                            options.forEach { (reversed, label) ->
                                val isSelected = isWeeksReversed == reversed
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onWeeksReversedChange(reversed) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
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
    }
