package me.joxquin.notivas.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.ui.animation.staggeredEntrance
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import me.joxquin.notivas.ui.dashboard.components.GreetingSection
import me.joxquin.notivas.ui.dashboard.components.QuickReloginSheet
import me.joxquin.notivas.ui.dashboard.components.SessionExpiredBanner
import me.joxquin.notivas.ui.dashboard.components.formatTokenExpiryDate
import me.joxquin.notivas.ui.dashboard.components.InicioQuickActionsFab
import me.joxquin.notivas.ui.dashboard.components.InicioTopAppBar
import me.joxquin.notivas.ui.dashboard.components.SelectedDateAssignmentsSection
import me.joxquin.notivas.ui.dashboard.components.UrgentAssignmentsSection
import me.joxquin.notivas.ui.dashboard.components.WeeklyTimelineStrip
import me.joxquin.notivas.ui.dashboard.miuix.InicioMiuixContent
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.*
import me.joxquin.notivas.shared.resources.dashboard_academic_title

/**
 * Orquestador declarativo de la pantalla de Inicio de NotiVas.
 * Conmuta entre Material Design 3 y HyperOS Miuix según el estilo visual activo.
 */
@Composable
fun InicioScreen(
    viewModel: DashboardViewModel,
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    onNavigateToCopilot: () -> Unit = {},
    onNavigateToUtilidades: () -> Unit = {},
    onNavigateToAjustes: () -> Unit = {},
    onNavigateToActivity: () -> Unit = {},
    onNavigateToSchedule: () -> Unit = {},
    onNavigateToAcademicPerformance: () -> Unit = onNavigateToUtilidades,
    onOpenAssignmentDraft: ((AssignmentUiModel) -> Unit)? = null,
    onNavigateToCourseProgreso: (me.joxquin.notivas.data.model.Course) -> Unit = {},
    onNavigateToCourseDetail: ((me.joxquin.notivas.data.model.Course) -> Unit)? = null,
    onNavigateToForoDetail: ((me.joxquin.notivas.data.model.CanvasDiscussionTopic) -> Unit)? = null,
    isEntranceTriggered: Boolean = true,
    modifier: Modifier = Modifier
) {
    val handleCourseClick: (me.joxquin.notivas.data.model.Course) -> Unit = { course ->
        if (onNavigateToCourseDetail != null) onNavigateToCourseDetail(course)
        else onNavigateToCourseProgreso(course)
    }

    InicioMiuixContent(
        viewModel = viewModel,
        listState = listState,
        onNavigateToAjustes = onNavigateToAjustes,
        onNavigateToCourseProgreso = onNavigateToCourseProgreso,
        onNavigateToCourseDetail = onNavigateToCourseDetail,
        onNavigateToCopilot = onNavigateToCopilot,
        onNavigateToUtilidades = onNavigateToUtilidades,
        onNavigateToSchedule = onNavigateToSchedule,
        onNavigateToRecentActivity = onNavigateToActivity,
        onNavigateToAcademicPerformance = onNavigateToAcademicPerformance,
        onOpenAssignmentDraft = onOpenAssignmentDraft,
        onNavigateToForoDetail = onNavigateToForoDetail,
        isEntranceTriggered = isEntranceTriggered,
        modifier = modifier
    )
}
