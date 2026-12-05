package me.joxquin.notivas.ui.utilidades

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import me.joxquin.notivas.ui.utilidades.miuix.UtilidadesMiuixContent
import me.joxquin.notivas.ui.notas.NotasScreen
import me.joxquin.notivas.ui.notas.NotasViewModel

import me.joxquin.notivas.ui.foros.ForosScreen
import me.joxquin.notivas.ui.foros.ForosViewModel
import me.joxquin.notivas.ui.utilidades.archive.ArchiveViewModel
import me.joxquin.notivas.ui.utilidades.archive.TaskHistoryArchiveScreen

enum class UtilidadesSubDestination {
    HUB,
    PROGRESO_DETAIL,
    FOROS_LIST,
    FORO_DETAIL,
    ARCHIVE
}

/**
 * Hub de Utilidades, Simulador de Notas y Foros Académicos.
 * Soporta de manera reactiva tanto Material Design 3 Monet como HyperOS Miuix.
 */
@Composable
fun UtilidadesScreen(
    viewModel: NotasViewModel? = null,
    forosViewModel: ForosViewModel? = null,
    archiveViewModel: ArchiveViewModel? = null,
    showingNotasDetail: Boolean = false,
    showingForosDetail: Boolean = false,
    showingArchiveDetail: Boolean = false,
    onOpenProgreso: () -> Unit = {},
    onOpenForos: () -> Unit = {},
    onOpenForoDetail: ((me.joxquin.notivas.data.model.CanvasDiscussionTopic) -> Unit)? = null,
    onOpenArchive: () -> Unit = {},
    onOpenAssignmentDetail: ((me.joxquin.notivas.data.model.Assignment) -> Unit)? = null,
    onOpenGroupDetail: ((Long, Long) -> Unit)? = null,
    onOpenCatalogImport: () -> Unit = {},
    onResetGroups: () -> Unit = {},
    onBack: () -> Unit = {},
    lazyListState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val forosUiState = forosViewModel?.uiState?.collectAsState()?.value
    val currentSubDestination = when {
        showingArchiveDetail -> UtilidadesSubDestination.ARCHIVE
        showingForosDetail && forosUiState?.selectedDiscussion != null -> UtilidadesSubDestination.FORO_DETAIL
        showingForosDetail -> UtilidadesSubDestination.FOROS_LIST
        showingNotasDetail -> UtilidadesSubDestination.PROGRESO_DETAIL
        else -> UtilidadesSubDestination.HUB
    }

    val handleOpenForoDetail: (me.joxquin.notivas.data.model.CanvasDiscussionTopic) -> Unit = { topic ->
        if (onOpenForoDetail != null) {
            onOpenForoDetail(topic)
        } else if (forosViewModel != null) {
            forosViewModel.selectDiscussion(topic)
            onOpenForos()
        }
    }

    UtilidadesMiuixContent(
        viewModel = viewModel,
        forosViewModel = forosViewModel,
        onOpenProgreso = onOpenProgreso,
        onOpenForos = onOpenForos,
        onOpenForoDetail = handleOpenForoDetail,
        onOpenArchive = onOpenArchive,
        lazyListState = lazyListState,
        modifier = modifier
    )
}
