package me.joxquin.notivas.ui

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.icon.symbol.Alarm
import top.yukonga.miuix.kmp.icon.symbol.Weeks
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import me.joxquin.notivas.data.local.PreferencesManager
import me.joxquin.notivas.data.repository.CanvasRepository
import me.joxquin.notivas.data.repository.CopilotChatRepository
import me.joxquin.notivas.data.repository.CopilotRepository
import me.joxquin.notivas.data.model.UpdateInfo
import me.joxquin.notivas.ui.components.UpdateDialog
import me.joxquin.notivas.ui.components.BackHandler
import me.joxquin.notivas.ui.components.miuix.FloatingNavigationBar
import me.joxquin.notivas.ui.components.miuix.LocalAppPageInsets
import me.joxquin.notivas.ui.components.miuix.LocalMiuixBlurEnabled
import me.joxquin.notivas.ui.components.miuix.LocalTopLayer
import me.joxquin.notivas.ui.components.miuix.TopLayerHost
import me.joxquin.notivas.ui.components.miuix.TopLayerState
import me.joxquin.notivas.ui.components.miuix.rememberAppPageInsets
import me.joxquin.notivas.ui.copilot.CopilotViewModel
import me.joxquin.notivas.ui.dashboard.DashboardViewModel
import me.joxquin.notivas.ui.dashboard.InicioScreen
import me.joxquin.notivas.ui.navigation.MainDestination
import me.joxquin.notivas.ui.navigation.NotiVasNavigationBar
import me.joxquin.notivas.ui.notas.NotasViewModel
import me.joxquin.notivas.ui.profile.ProfileViewModel
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Create
import top.yukonga.miuix.kmp.icon.symbol.Filter
import top.yukonga.miuix.kmp.icon.symbol.Recent
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.CompositionLocalProvider
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavCornerClipMode
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.utils.PagerGestureNestedScrollConnection
import top.yukonga.miuix.kmp.utils.PagerInterceptionMode
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.pagerGestureOverride
import top.yukonga.miuix.kmp.utils.springAnimateToPage
import me.joxquin.notivas.ui.components.miuix.MiuixPersistentNavigationRail
import me.joxquin.notivas.ui.navigation.NotiVasNavigationRail
import me.joxquin.notivas.ui.util.LocalIsWideScreen
import me.joxquin.notivas.ui.util.shouldShowSplitPane
import me.joxquin.notivas.ui.navigation.miuix.CrossActivityTransition
import me.joxquin.notivas.ui.navigation.miuix.LocalMiuixNavigator
import me.joxquin.notivas.ui.navigation.miuix.LocalMiuixSnackbarHostState
import me.joxquin.notivas.ui.navigation.miuix.MiuixNavigator
import me.joxquin.notivas.ui.navigation.miuix.MiuixRoute
import me.joxquin.notivas.ui.navigation.NotificationNavHandler
import me.joxquin.notivas.ui.navigation.NotificationNavTarget
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import me.joxquin.notivas.ui.notas.NotasScreen
import me.joxquin.notivas.ui.notas.detail.SimulationGroupDetailScreen
import me.joxquin.notivas.ui.foros.ForosScreen
import me.joxquin.notivas.ui.activity.RecentActivityScreen
import me.joxquin.notivas.ui.dashboard.schedule.ScheduleScreen
import me.joxquin.notivas.ui.dashboard.draft.AssignmentDraftScreen
import me.joxquin.notivas.ui.utilidades.archive.TaskHistoryArchiveScreen
import me.joxquin.notivas.ui.foros.detail.ForoDetailScreen
import me.joxquin.notivas.ui.dashboard.AssignmentUiModel
import me.joxquin.notivas.data.model.Assignment
import me.joxquin.notivas.data.model.Course
import me.joxquin.notivas.ui.course.CourseDetailScreen
import me.joxquin.notivas.ui.course.CourseDetailViewModel
import me.joxquin.notivas.ui.course.modules.CourseModulesScreen
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text

@Stable
class MainPagerState(
    val pagerState: PagerState,
    private val coroutineScope: CoroutineScope,
) {
    var selectedPage by mutableIntStateOf(pagerState.currentPage)
        private set

    var isNavigating by mutableStateOf(false)
        private set

    private var navJob: Job? = null

    /**
     * Navega a [targetIndex] con el resorte oficial de Miuix ([springAnimateToPage]):
     * usa MutatePriority.UserInput para que el scroll de foco no interrumpa el deslizamiento,
     * actualiza la página destino antes de animar y cierra la mutación en la página final.
     */
    fun animateToPage(targetIndex: Int) {
        if (targetIndex == selectedPage) return

        navJob?.cancel()
        selectedPage = targetIndex
        isNavigating = true

        navJob = coroutineScope.launch {
            val myJob = coroutineContext.job
            try {
                pagerState.springAnimateToPage(targetIndex)
            } finally {
                if (navJob == myJob) {
                    isNavigating = false
                    if (pagerState.currentPage != targetIndex) {
                        selectedPage = pagerState.currentPage
                    }
                }
            }
        }
    }

    fun syncPage() {
        if (!isNavigating && selectedPage != pagerState.currentPage) {
            selectedPage = pagerState.currentPage
        }
    }
}

/**
 * MainAppShell:
 * Orquestador principal de navegación.
 * - En Material 3: Utiliza Scaffold con NavigationBar adosada al pie y pila de historial para BackHandler.
 * - En HyperOS Miuix: Utiliza la Arquitectura de 3 Capas Root Overlay con
 *   HorizontalPager interpolado para transiciones 100% fluidas sin tirones,
 *   MiuixBlurredBar colapsable, FloatingNavigationBar Liquid Glass y BackHandler con historial.
 */
@Composable
fun MainAppShell(
    canvasRepository: CanvasRepository,
    copilotRepository: CopilotRepository,
    chatRepository: CopilotChatRepository,
    preferencesManager: PreferencesManager,
    isEntranceTriggered: Boolean = true
) {
    val destinations = remember {
        listOf(
            MainDestination.Inicio,
            MainDestination.Utilidades,
            MainDestination.Copilot,
            MainDestination.Ajustes
        )
    }

    val pagerState = rememberPagerState(pageCount = { destinations.size })
    val coroutineScope = rememberCoroutineScope()
    val mainPagerState = remember(pagerState, coroutineScope) {
        MainPagerState(pagerState, coroutineScope)
    }

    LaunchedEffect(mainPagerState.pagerState.currentPage) {
        mainPagerState.syncPage()
    }

    val currentDestination by remember {
        derivedStateOf {
            val page = if (mainPagerState.isNavigating) {
                mainPagerState.selectedPage
            } else {
                mainPagerState.pagerState.currentPage
            }
            destinations.getOrElse(page) { MainDestination.Inicio }
        }
    }

    val dashboardViewModel = remember { DashboardViewModel(canvasRepository) }
    val notasViewModel = remember { NotasViewModel(canvasRepository) }
    val forosViewModel = remember {
        me.joxquin.notivas.ui.foros.ForosViewModel(canvasRepository, copilotRepository, preferencesManager)
    }
    val copilotViewModel = remember {
        CopilotViewModel(canvasRepository, copilotRepository, chatRepository, preferencesManager)
    }
    val profileViewModel = remember {
        ProfileViewModel(canvasRepository, copilotRepository, preferencesManager)
    }
    val archiveViewModel = remember {
        me.joxquin.notivas.ui.utilidades.archive.ArchiveViewModel(canvasRepository, preferencesManager)
    }
    val activityViewModel = remember {
        me.joxquin.notivas.ui.activity.ActivityViewModel(canvasRepository)
    }

    val mainShellViewModel = remember { MainShellViewModel(canvasRepository) }
    DisposableEffect(mainShellViewModel) {
        onDispose { mainShellViewModel.cancelUpdateCheck() }
    }
    val activeUpdateInfo by mainShellViewModel.updateInfo.collectAsState()
    // Retener el último dato para que GlassDialog pueda completar su animación de salida.
    var lastUpdateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    if (activeUpdateInfo != null) lastUpdateInfo = activeUpdateInfo

    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

    var toastMessage by remember { mutableStateOf<String?>(null) }
    val miuixSnackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(dashboardViewModel) {
        dashboardViewModel.uiEffect.collect { effect ->
            when (effect) {
                is me.joxquin.notivas.ui.dashboard.DashboardViewModel.UiEffect.OpenUrl -> {
                    try {
                        uriHandler.openUri(effect.url)
                    } catch (_: Exception) {}
                }
                is me.joxquin.notivas.ui.dashboard.DashboardViewModel.UiEffect.ShowToast -> {
                    toastMessage = effect.message
                }
            }
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            kotlinx.coroutines.delay(3500)
            toastMessage = null
        }
    }

    val inicioListState = androidx.compose.foundation.lazy.rememberLazyListState()
    val activityListState = androidx.compose.foundation.lazy.rememberLazyListState()
    val utilidadesListState = androidx.compose.foundation.lazy.rememberLazyListState()
    val ajustesListState = androidx.compose.foundation.lazy.rememberLazyListState()
    val copilotListState = androidx.compose.foundation.lazy.rememberLazyListState()

    val surfaceColor = MiuixTheme.colorScheme.surface
    val blurEnabled = LocalMiuixBlurEnabled.current
    val contentBackdrop = if (blurEnabled) {
        rememberLayerBackdrop {
            drawRect(surfaceColor)
            drawContent()
        }
    } else {
        null
    }
    var showingNotasDetail by remember { mutableStateOf(false) }
    var showingForosDetail by remember { mutableStateOf(false) }
    var showingArchiveDetail by remember { mutableStateOf(false) }
    var showingActivityDetail by remember { mutableStateOf(false) }
    var showingScheduleDetail by remember { mutableStateOf(false) }
    var selectedCourseForDetail by remember { mutableStateOf<Course?>(null) }
    var selectedCourseForModules by remember { mutableStateOf<Course?>(null) }
    var showCatalogImportDialog by remember { mutableStateOf(false) }

    val forosUiState by forosViewModel.uiState.collectAsState()
    val activityUiState by activityViewModel.uiState.collectAsState()

    val isWideScreen = shouldShowSplitPane()
    val pendingNavTarget by NotificationNavHandler.pendingTarget.collectAsState()

    fun navigateToTarget(target: NotificationNavTarget, navigator: MiuixNavigator) {
        when (target) {
            is NotificationNavTarget.Assignment -> {
                coroutineScope.launch {
                    val assignment = mainShellViewModel.resolveAssignment(target.assignmentId)
                    val courseName = target.courseName
                        ?: assignment?.courseId?.let { cId -> notasViewModel.uiState.value.courses.find { it.id == cId }?.name }
                        ?: "Curso"
                    val assignmentUi = if (assignment != null) {
                        AssignmentUiModel(assignment, courseName)
                    } else {
                        dashboardViewModel.allAssignmentsUi.value.find { it.assignment.id == target.assignmentId }
                    }
                    if (assignmentUi != null) {
                        dashboardViewModel.openDraft(assignmentUi)
                    } else {
                        dashboardViewModel.openDraftById(target.assignmentId, courseName)
                    }
                    navigator.push(MiuixRoute.AssignmentDraft(target.assignmentId, courseName))
                }
            }
            is NotificationNavTarget.Forum -> {
                forosViewModel.selectDiscussionById(target.topicId, target.courseId)
                navigator.push(MiuixRoute.ForoDetail(target.topicId))
            }
            is NotificationNavTarget.RecentActivity -> {
                navigator.push(MiuixRoute.RecentActivity)
            }
            is NotificationNavTarget.Schedule -> {
                navigator.push(MiuixRoute.Schedule)
            }
            is NotificationNavTarget.Course -> {
                navigator.push(MiuixRoute.CourseDetail(target.courseId))
            }
        }
    }

    val miuixBackStack = rememberNavBackStack<MiuixRoute>(MiuixRoute.Main)
    val miuixNavigator = remember(miuixBackStack) { MiuixNavigator(miuixBackStack) }

    LaunchedEffect(pendingNavTarget, isEntranceTriggered) {
        if (!isEntranceTriggered) return@LaunchedEffect
        val target = pendingNavTarget ?: return@LaunchedEffect
        NotificationNavHandler.consumePendingTarget()
        navigateToTarget(target, miuixNavigator)
    }
    val navCornerRadius = if (isWideScreen) 0.dp else rememberNavSystemCornerRadius()
    val isDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
    val backdropColor = MiuixTheme.colorScheme.surface

    val navDisplayEffects = remember<NavDisplayEffects>(navCornerRadius, backdropColor, isDarkTheme, isWideScreen) {
        NavDisplayEffects(
            enableCornerClip = !isWideScreen && navCornerRadius > 0.dp,
            cornerClipRadius = if (navCornerRadius <= 0.dp) 0.dp else navCornerRadius,
            cornerClipMode = NavCornerClipMode.Leading,
            dimAmount = 0.35f,
            backdropColor = backdropColor,
        )
    }

    fun handleMiuixBack(): Boolean {
        val current = miuixNavigator.current()
        when (current) {
            is MiuixRoute.AssignmentDraft -> dashboardViewModel.closeDraft()
            is MiuixRoute.ForoDetail -> forosViewModel.clearSelectedDiscussion()
            else -> {}
        }
        return miuixNavigator.pop()
    }


    // Interceptar boton Atras fisico/gestual para HyperOS MIUIX:
    // IMPORTANTE: Unicamente habilitado cuando estemos en la ruta raíz (MiuixRoute.Main) y en una pestaña
    // distinta de la primera (Inicio). Cuando haya pantallas apiladas (miuixNavigator.canPop == true),
    // este callback DEBE estar deshabilitado para que el NavDisplay (PredictiveBackHandlerWithSessions)
    // reciba los eventos del gesto predictivo del sistema de Android y ejecute la animación 1:1.
    val isMainBackHandlerEnabled by remember {
        derivedStateOf {
            miuixNavigator.current() is MiuixRoute.Main && !miuixNavigator.canPop && mainPagerState.selectedPage != 0
        }
    }

    BackHandler(enabled = isMainBackHandlerEnabled) {
        if (mainPagerState.selectedPage != 0) {
            mainPagerState.animateToPage(0)
        }
    }

    val layoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
    val swipeBackDirection = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) {
        NavSwipeDirection.RightToLeft
    } else {
        NavSwipeDirection.LeftToRight
    }

    val topLayer = remember { TopLayerState() }
    val pageInsets = rememberAppPageInsets(
        startAlreadyReserved = isWideScreen,
    )

    CompositionLocalProvider(
        LocalMiuixNavigator provides miuixNavigator,
        LocalMiuixSnackbarHostState provides miuixSnackbarHostState,
        LocalIsWideScreen provides isWideScreen,
        LocalTopLayer provides topLayer,
        LocalAppPageInsets provides pageInsets,
    ) {
        top.yukonga.miuix.kmp.basic.Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                Row(modifier = Modifier.fillMaxSize()) {
            if (isWideScreen) {
                MiuixPersistentNavigationRail(
                    destinations = destinations,
                    currentDestination = currentDestination,
                    onNavigate = { destination ->
                        showingNotasDetail = false
                        showingForosDetail = false
                        miuixNavigator.popUntil { it is MiuixRoute.Main }
                        val targetIndex = destinations.indexOf(destination)
                        if (targetIndex != -1) {
                            mainPagerState.animateToPage(targetIndex)
                        }
                    }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(if (isWideScreen) Modifier.clipToBounds() else Modifier)
            ) {
                NavDisplay(
                    backStack = miuixBackStack,
                    modifier = Modifier.fillMaxSize(),
                    onBack = { handleMiuixBack() },
                    transition = NavTransitions.MiuixDefault,
                    effects = navDisplayEffects,
                ) {
            entry<MiuixRoute.Main> {
                val dashboardSearchStatus by dashboardViewModel.searchStatus.collectAsState()
                val copilotUiState by copilotViewModel.uiState.collectAsState()
                val isDashboardSearchExpandingOrExpanded = currentDestination == MainDestination.Inicio && dashboardSearchStatus.shouldExpand()
                val isCopilotHistoryVisible = currentDestination == MainDestination.Copilot && copilotUiState.isHistorySheetVisible
                val isFloatingBarVisible = !isDashboardSearchExpandingOrExpanded && !isCopilotHistoryVisible

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MiuixTheme.colorScheme.surface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (contentBackdrop != null) Modifier.layerBackdrop(contentBackdrop) else Modifier)
                    ) {
                        val flingBehavior = PagerDefaults.flingBehavior(
                            state = mainPagerState.pagerState,
                            snapAnimationSpec = PagerNavigationSpringSpec,
                        )
                        HorizontalPager(
                            state = mainPagerState.pagerState,
                            modifier = Modifier
                                .fillMaxSize()
                                .pagerGestureOverride(
                                    pagerState = mainPagerState.pagerState,
                                    flingBehavior = flingBehavior,
                                    mode = PagerInterceptionMode.CrossAxis,
                                    enabled = !isDashboardSearchExpandingOrExpanded && !isCopilotHistoryVisible,
                                ),
                            userScrollEnabled = false,
                            pageNestedScrollConnection = PagerGestureNestedScrollConnection,
                            verticalAlignment = Alignment.Top,
                            flingBehavior = flingBehavior,
                            beyondViewportPageCount = 1
                        ) { page ->
                            when (destinations[page]) {
                                MainDestination.Inicio -> {
                                    InicioScreen(
                                        viewModel = dashboardViewModel,

                                        listState = inicioListState,
                                        onNavigateToCopilot = {
                                            showingNotasDetail = false
                                            showingForosDetail = false
                                            mainPagerState.animateToPage(2)
                                        },
                                        onNavigateToUtilidades = {
                                            showingNotasDetail = false
                                            showingForosDetail = false
                                            mainPagerState.animateToPage(1)
                                        },
                                        onNavigateToAjustes = {
                                            showingNotasDetail = false
                                            showingForosDetail = false
                                            mainPagerState.animateToPage(3)
                                        },
                                        onNavigateToActivity = {
                                            miuixNavigator.push(MiuixRoute.RecentActivity)
                                        },
                                        onNavigateToSchedule = {
                                            miuixNavigator.push(MiuixRoute.Schedule)
                                        },
                                        onNavigateToAcademicPerformance = {
                                            miuixNavigator.push(MiuixRoute.AcademicPerformance)
                                        },
                                        onOpenAssignmentDraft = { assignmentUi ->
                                            dashboardViewModel.openDraft(assignmentUi)
                                            miuixNavigator.push(
                                                MiuixRoute.AssignmentDraft(
                                                    assignmentUi.assignment.id,
                                                    assignmentUi.courseName
                                                )
                                            )
                                        },
                                        onNavigateToCourseProgreso = { course ->
                                            notasViewModel.selectCourse(course)
                                            miuixNavigator.push(MiuixRoute.CourseProgreso(course.id))
                                        },
                                        onNavigateToCourseDetail = { course ->
                                            miuixNavigator.push(MiuixRoute.CourseDetail(course.id))
                                        },
                                        onNavigateToForoDetail = { topic ->
                                            forosViewModel.selectDiscussion(topic)
                                            miuixNavigator.push(MiuixRoute.ForoDetail(topic.id))
                                        },
                                        isEntranceTriggered = isEntranceTriggered
                                    )
                                }

                                MainDestination.Utilidades -> {
                                    me.joxquin.notivas.ui.utilidades.UtilidadesScreen(
                                        viewModel = notasViewModel,
                                        forosViewModel = forosViewModel,
                                        archiveViewModel = archiveViewModel,
                                        showingNotasDetail = false,
                                        showingForosDetail = false,
                                        showingArchiveDetail = false,
                                        onOpenProgreso = {
                                            val selectedCourseId = notasViewModel.uiState.value.selectedCourse?.id ?: 0L
                                            miuixNavigator.push(MiuixRoute.CourseProgreso(selectedCourseId))
                                        },
                                        onOpenForos = {
                                            miuixNavigator.push(MiuixRoute.ForosHub)
                                        },
                                        onOpenForoDetail = { topic ->
                                            forosViewModel.selectDiscussion(topic)
                                            miuixNavigator.push(MiuixRoute.ForoDetail(topic.id))
                                        },
                                        onOpenArchive = {
                                            miuixNavigator.push(MiuixRoute.TaskHistoryArchive)
                                        },
                                        onOpenAssignmentDetail = { assignment ->
                                            val courseName = notasViewModel.uiState.value.courses.find { it.id == assignment.courseId }?.name ?: "Curso"
                                            val assignmentUi = me.joxquin.notivas.ui.dashboard.AssignmentUiModel(
                                                assignment = assignment,
                                                courseName = courseName
                                            )
                                            dashboardViewModel.openDraft(assignmentUi)
                                            miuixNavigator.push(MiuixRoute.AssignmentDraft(assignment.id, courseName))
                                        },
                                        onOpenGroupDetail = { gid, cid ->
                                            miuixNavigator.push(MiuixRoute.SimulationGroupDetail(gid, cid))
                                        },
                                        onBack = {},

                                        lazyListState = utilidadesListState
                                    )
                                }

                                MainDestination.Copilot -> {
                                    me.joxquin.notivas.ui.copilot.CopilotScreen(
                                        viewModel = copilotViewModel,

                                        lazyListState = copilotListState,
                                        onNavigateToSettings = {
                                            mainPagerState.animateToPage(3)
                                        },
                                        onOpenAssignmentDraft = { assignmentId, courseName ->
                                            coroutineScope.launch {
                                                val assignmentUi = dashboardViewModel.allAssignmentsUi.value.find { it.assignment.id == assignmentId }
                                                    ?: mainShellViewModel.resolveAssignment(assignmentId)?.let {
                                                        me.joxquin.notivas.ui.dashboard.AssignmentUiModel(it, courseName)
                                                    }
                                                if (assignmentUi != null) {
                                                    dashboardViewModel.openDraft(assignmentUi)
                                                    miuixNavigator.push(MiuixRoute.AssignmentDraft(assignmentId, courseName))
                                                }
                                            }
                                        },
                                        knownDiscussions = forosUiState.discussions,
                                        onOpenForoDetail = { topicId ->
                                            if (topicId > 0L) {
                                                val topic = forosUiState.discussions.find { it.id == topicId }
                                                if (topic != null) {
                                                    forosViewModel.selectDiscussion(topic)
                                                    miuixNavigator.push(MiuixRoute.ForoDetail(topic.id))
                                                } else {
                                                    forosViewModel.selectDiscussionById(topicId)
                                                    miuixNavigator.push(MiuixRoute.ForoDetail(topicId))
                                                }
                                            } else {
                                                miuixNavigator.push(MiuixRoute.ForosHub)
                                            }
                                        }
                                    )
                                }

                                MainDestination.Ajustes -> {
                                    me.joxquin.notivas.ui.ajustes.AjustesScreen(
                                        viewModel = profileViewModel,

                                        lazyListState = ajustesListState,
                                        onNavigateToAppearance = {
                                            miuixNavigator.push(MiuixRoute.SettingsAppearance)
                                        },
                                        onNavigateToNotifications = {
                                            miuixNavigator.push(MiuixRoute.SettingsNotifications)
                                        },
                                        onNavigateToCopilot = {
                                            miuixNavigator.push(MiuixRoute.SettingsCopilot)
                                        },
                                        onNavigateToDrive = {
                                            miuixNavigator.push(MiuixRoute.SettingsDrive)
                                        },
                                        onNavigateToToken = {
                                            miuixNavigator.push(MiuixRoute.SettingsToken)
                                        },
                                        onNavigateToAbout = {
                                            miuixNavigator.push(MiuixRoute.SettingsAbout)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Capa 3: FloatingNavigationBar ("Liquid Glass")
                    if (!isWideScreen) {
                        CapturedAnimatedVisibility(
                            visible = isFloatingBarVisible,
                            enter = fadeIn(animationSpec = tween(200)) +
                                    slideInVertically(animationSpec = tween(300)) { it },
                            exit = fadeOut(animationSpec = tween(150)) +
                                    slideOutVertically(animationSpec = tween(250)) { it },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            FloatingNavigationBar(
                                currentDestination = currentDestination,
                                onNavigate = { destination ->
                                    showingNotasDetail = false
                                    showingForosDetail = false
                                    val targetIndex = destinations.indexOf(destination)
                                    if (targetIndex != -1) {
                                        mainPagerState.animateToPage(targetIndex)
                                    }
                                },
                                backdrop = contentBackdrop,
                                isBlurActive = blurEnabled,
                                onSearchClick = {
                                    dashboardViewModel.setSearchExpanded(true)
                                },
                                onHistoryClick = {
                                    copilotViewModel.setHistoryVisible(true)
                                }
                            )
                        }
                    }

                    // Feedback Toast / Banner Flotante en MIUIX
                    androidx.compose.animation.AnimatedVisibility(
                        visible = toastMessage != null,
                        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.slideInVertically { it / 2 },
                        exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.slideOutVertically { it / 2 },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 90.dp, start = 20.dp, end = 20.dp)
                    ) {
                        toastMessage?.let { msg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .squircleSurface(
                                        color = if (msg.contains("Error", ignoreCase = true) || msg.contains("Fallo", ignoreCase = true) || msg.contains("No se pudo", ignoreCase = true))
                                            androidx.compose.ui.graphics.Color(0xFFE53935)
                                        else if (msg.contains("exitosamente", ignoreCase = true) || msg.contains("listo", ignoreCase = true) || msg.contains("cancelada", ignoreCase = true))
                                            androidx.compose.ui.graphics.Color(0xFF388E3C)
                                        else
                                            MiuixTheme.colorScheme.primary,
                                        cornerRadius = 18.dp
                                    )
                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = msg,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                    maxLines = 3
                                )
                            }
                        }
                    }
                }
            }

            entry<MiuixRoute.RecentActivity>(swipeDismiss = swipeBackDirection) {
                RecentActivityScreen(
                    viewModel = activityViewModel,

                    lazyListState = activityListState,
                    onBack = { handleMiuixBack() },
                    onNavigateToAssignment = { assignmentId: Long ->
                        coroutineScope.launch {
                            val assignment = mainShellViewModel.resolveAssignment(assignmentId)
                            if (assignment != null) {
                                val courseName = notasViewModel.uiState.value.courses.find { it.id == assignment.courseId }?.name ?: "Curso"
                                val assignmentUi = AssignmentUiModel(
                                    assignment = assignment,
                                    courseName = courseName
                                )
                                dashboardViewModel.openDraft(assignmentUi)
                                miuixNavigator.push(MiuixRoute.AssignmentDraft(assignment.id, courseName))
                            }
                        }
                    },
                    onNavigateToForum = { topicId: Long ->
                        val topic = forosUiState.discussions.find { it.id == topicId }
                        if (topic != null) {
                            forosViewModel.selectDiscussion(topic)
                            miuixNavigator.push(MiuixRoute.ForoDetail(topic.id))
                        }
                    },
                    onOpenUrl = { url: String ->
                        try {
                            uriHandler.openUri(url)
                        } catch (_: Exception) {}
                    }
                )
            }

            entry<MiuixRoute.Schedule>(swipeDismiss = swipeBackDirection) {
                ScheduleScreen(
                    viewModel = dashboardViewModel,

                    onBack = { handleMiuixBack() },
                    onAssignmentClick = { assignmentUi: AssignmentUiModel ->
                        dashboardViewModel.openDraft(assignmentUi)
                        miuixNavigator.push(MiuixRoute.AssignmentDraft(assignmentUi.assignment.id, assignmentUi.courseName))
                    }
                )
            }

            entry<MiuixRoute.AssignmentDraft>(swipeDismiss = swipeBackDirection) { route: MiuixRoute.AssignmentDraft ->
                val selectedAssignmentForDraft by dashboardViewModel.selectedAssignmentForDraft.collectAsState()
                val currentDraft = selectedAssignmentForDraft ?: remember(route) {
                    dashboardViewModel.allAssignmentsUi.value.find { it.assignment.id == route.assignmentId }
                }
                LaunchedEffect(route.assignmentId) {
                    if (selectedAssignmentForDraft?.assignment?.id != route.assignmentId) {
                        dashboardViewModel.openDraftById(route.assignmentId, route.courseName)
                    }
                }
                if (currentDraft != null) {
                    AssignmentDraftScreen(
                        assignmentUi = currentDraft,
                        onBack = { handleMiuixBack() },
                        viewModel = dashboardViewModel,

                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            colors = ProgressIndicatorDefaults.progressIndicatorColors(
                                foregroundColor = MiuixTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }

            entry<MiuixRoute.TaskHistoryArchive>(swipeDismiss = swipeBackDirection) {
                TaskHistoryArchiveScreen(
                    viewModel = archiveViewModel,

                    onBack = { handleMiuixBack() },
                    onOpenAssignmentDetail = { assignment: Assignment ->
                        val courseName = notasViewModel.uiState.value.courses.find { it.id == assignment.courseId }?.name ?: "Curso"
                        val assignmentUi = AssignmentUiModel(
                            assignment = assignment,
                            courseName = courseName
                        )
                        dashboardViewModel.openDraft(assignmentUi)
                        miuixNavigator.push(MiuixRoute.AssignmentDraft(assignment.id, courseName))
                    }
                )
            }

            entry<MiuixRoute.ForoDetail>(swipeDismiss = swipeBackDirection) { route: MiuixRoute.ForoDetail ->
                LaunchedEffect(route.topicId) {
                    if (forosUiState.selectedDiscussion?.id != route.topicId) {
                        forosViewModel.selectDiscussionById(route.topicId)
                    }
                }
                ForoDetailScreen(
                    viewModel = forosViewModel,

                    onBack = { handleMiuixBack() }
                )
            }

            entry<MiuixRoute.SimulationGroupDetail>(swipeDismiss = swipeBackDirection) { route: MiuixRoute.SimulationGroupDetail ->
                SimulationGroupDetailScreen(
                    groupId = route.groupId,
                    courseId = route.courseId,
                    viewModel = notasViewModel,

                    onBack = { handleMiuixBack() }
                )
            }

            entry<MiuixRoute.CourseProgreso>(swipeDismiss = swipeBackDirection) { route: MiuixRoute.CourseProgreso ->
                LaunchedEffect(route.courseId) {
                    if (route.courseId != 0L && notasViewModel.uiState.value.selectedCourse?.id != route.courseId) {
                        val target = notasViewModel.uiState.value.courses.find { it.id == route.courseId }
                        if (target != null) {
                            notasViewModel.selectCourse(target)
                        }
                    }
                }
                NotasScreen(
                    viewModel = notasViewModel,

                    onOpenGroupDetail = { groupId, courseId ->
                        miuixNavigator.push(MiuixRoute.SimulationGroupDetail(groupId, courseId))
                    },
                    onBack = { handleMiuixBack() }
                )
            }

            entry<MiuixRoute.ForosHub>(swipeDismiss = swipeBackDirection) {
                ForosScreen(
                    viewModel = forosViewModel,

                    onBack = { handleMiuixBack() },
                    onOpenTopic = { topic ->
                        forosViewModel.selectDiscussion(topic)
                        miuixNavigator.push(MiuixRoute.ForoDetail(topic.id))
                    }
                )
            }

            entry<MiuixRoute.CourseDetail>(swipeDismiss = swipeBackDirection) { route: MiuixRoute.CourseDetail ->
                val detailViewModel = remember(route.courseId) {
                    CourseDetailViewModel(
                        courseId = route.courseId,
                        repository = canvasRepository
                    )
                }
                CourseDetailScreen(
                    viewModel = detailViewModel,

                    onBack = { handleMiuixBack() },
                    onNavigateToAssignmentDraft = { assignmentId, courseName ->
                        coroutineScope.launch {
                            val assignment = mainShellViewModel.resolveAssignment(assignmentId)
                            if (assignment != null) {
                                val assignmentUi = AssignmentUiModel(assignment, courseName)
                                dashboardViewModel.openDraft(assignmentUi)
                                miuixNavigator.push(MiuixRoute.AssignmentDraft(assignment.id, courseName))
                            }
                        }
                    },
                    onNavigateToForoDetail = { topicId ->
                        val topic = forosUiState.discussions.find { it.id == topicId }
                        if (topic != null) {
                            forosViewModel.selectDiscussion(topic)
                            miuixNavigator.push(MiuixRoute.ForoDetail(topic.id))
                        } else {
                            coroutineScope.launch {
                                val fetched = mainShellViewModel.resolveDiscussionTopic(route.courseId, topicId)
                                if (fetched != null) {
                                    forosViewModel.selectDiscussion(fetched)
                                    miuixNavigator.push(MiuixRoute.ForoDetail(fetched.id))
                                }
                            }
                        }
                    },
                    onNavigateToProgreso = {
                        val course = notasViewModel.uiState.value.courses.find { it.id == route.courseId }
                        if (course != null) {
                            notasViewModel.selectCourse(course)
                        }
                        miuixNavigator.push(MiuixRoute.CourseProgreso(route.courseId))
                    },
                    onNavigateToCopilot = { prompt ->
                        handleMiuixBack()
                        mainPagerState.animateToPage(2)
                        copilotViewModel.startNewSession()
                        copilotViewModel.sendMessage(prompt)
                    },
                    onNavigateToAnnouncements = {
                        miuixNavigator.push(MiuixRoute.ForosHub)
                    },
                    onNavigateToAllModules = {
                        miuixNavigator.push(MiuixRoute.CourseModules(route.courseId))
                    },
                    onOpenUrl = { url ->
                        try {
                            uriHandler.openUri(url)
                        } catch (_: Exception) {}
                    }
                )
            }

            entry<MiuixRoute.CourseModules>(swipeDismiss = swipeBackDirection) { route: MiuixRoute.CourseModules ->
                val detailViewModel = remember(route.courseId) {
                    CourseDetailViewModel(
                        courseId = route.courseId,
                        repository = canvasRepository
                    )
                }
                CourseModulesScreen(
                    viewModel = detailViewModel,

                    onBack = { handleMiuixBack() },
                    onNavigateToAssignmentDraft = { assignmentId, courseName ->
                        coroutineScope.launch {
                            val assignment = mainShellViewModel.resolveAssignment(assignmentId)
                            if (assignment != null) {
                                val assignmentUi = AssignmentUiModel(assignment, courseName)
                                dashboardViewModel.openDraft(assignmentUi)
                                miuixNavigator.push(MiuixRoute.AssignmentDraft(assignment.id, courseName))
                            }
                        }
                    },
                    onNavigateToForoDetail = { topicId ->
                        val topic = forosUiState.discussions.find { it.id == topicId }
                        if (topic != null) {
                            forosViewModel.selectDiscussion(topic)
                            miuixNavigator.push(MiuixRoute.ForoDetail(topic.id))
                        } else {
                            coroutineScope.launch {
                                val fetched = mainShellViewModel.resolveDiscussionTopic(route.courseId, topicId)
                                if (fetched != null) {
                                    forosViewModel.selectDiscussion(fetched)
                                    miuixNavigator.push(MiuixRoute.ForoDetail(fetched.id))
                                }
                            }
                        }
                    },
                    onOpenUrl = { url ->
                        try {
                            uriHandler.openUri(url)
                        } catch (_: Exception) {}
                    }
                )
            }

            entry<MiuixRoute.AcademicPerformance>(swipeDismiss = swipeBackDirection) {
                me.joxquin.notivas.ui.dashboard.performance.AcademicPerformanceScreen(
                    viewModel = dashboardViewModel,

                    onBack = { handleMiuixBack() },
                    onNavigateToCourseProgreso = { courseId ->
                        coroutineScope.launch {
                            val course = mainShellViewModel.resolveCourse(courseId)
                            if (course != null) notasViewModel.selectCourse(course)
                            miuixNavigator.push(MiuixRoute.CourseProgreso(courseId))
                        }
                    },
                    onNavigateToAssignmentDraft = { assignmentId, courseName ->
                        coroutineScope.launch {
                            val assignment = mainShellViewModel.resolveAssignment(assignmentId)
                            if (assignment != null) {
                                val assignmentUi = AssignmentUiModel(assignment, courseName)
                                dashboardViewModel.openDraft(assignmentUi)
                                miuixNavigator.push(MiuixRoute.AssignmentDraft(assignment.id, courseName))
                            }
                        }
                    }
                )
            }

            entry<MiuixRoute.SettingsAppearance>(swipeDismiss = swipeBackDirection) {
                val uiState by profileViewModel.uiState.collectAsState()
                me.joxquin.notivas.ui.ajustes.subscreens.AjustesAppearanceScreen(
                    dynamicColorEnabled = uiState.dynamicColorEnabled,
                    onDynamicColorChange = { profileViewModel.setDynamicColorEnabled(it) },
                    blurEnabled = uiState.blurEnabled,
                    onBlurEnabledChange = { profileViewModel.setBlurEnabled(it) },
                    appLanguage = uiState.appLanguage,
                    onLanguageChange = { profileViewModel.setAppLanguage(it) },
                    onBack = { handleMiuixBack() }
                )
            }

            entry<MiuixRoute.SettingsNotifications>(swipeDismiss = swipeBackDirection) {
                val uiState by profileViewModel.uiState.collectAsState()
                me.joxquin.notivas.ui.ajustes.subscreens.AjustesNotificationsScreen(
                    notif24h = uiState.notif24h,
                    notif3h = uiState.notif3h,
                    notif30m = uiState.notif30m,
                    notifNewAssignments = uiState.notifNewAssignments,
                    notifNewQuizzes = uiState.notifNewQuizzes,
                    notifNewForos = uiState.notifNewForos,
                    syncIntervalMinutes = uiState.syncIntervalMinutes,
                    onNotif24hChange = { profileViewModel.setNotif24h(it) },
                    onNotif3hChange = { profileViewModel.setNotif3h(it) },
                    onNotif30mChange = { profileViewModel.setNotif30m(it) },
                    onNotifNewAssignmentsChange = { profileViewModel.setNotifNewAssignments(it) },
                    onNotifNewQuizzesChange = { profileViewModel.setNotifNewQuizzes(it) },
                    onNotifNewForosChange = { profileViewModel.setNotifNewForos(it) },
                    onSyncIntervalChange = { profileViewModel.setSyncIntervalMinutes(it) },

                    onBack = { handleMiuixBack() }
                )
            }

            entry<MiuixRoute.SettingsCopilot>(swipeDismiss = swipeBackDirection) {
                val uiState by profileViewModel.uiState.collectAsState()
                me.joxquin.notivas.ui.ajustes.subscreens.AjustesCopilotScreen(
                    enabled = uiState.copilotEnabled,
                    provider = uiState.copilotProvider,
                    apiKey = uiState.openRouterApiKey,
                    selectedModel = uiState.openRouterModel,
                    googleAiStudioApiKey = uiState.googleAiStudioApiKey,
                    googleAiStudioModel = uiState.googleAiStudioModel,
                    totalTokens = uiState.totalCopilotTokens,
                    balance = uiState.openRouterBalance,
                    isLoadingBalance = uiState.isLoadingBalance,
                    onEnabledChange = { profileViewModel.setCopilotEnabled(it) },
                    onProviderChange = { profileViewModel.setCopilotProvider(it) },
                    onApiKeyChange = { profileViewModel.setOpenRouterApiKey(it) },
                    onModelChange = { profileViewModel.setOpenRouterModel(it) },
                    onGoogleAiStudioApiKeyChange = { profileViewModel.setGoogleAiStudioApiKey(it) },
                    onGoogleAiStudioModelChange = { profileViewModel.setGoogleAiStudioModel(it) },
                    onRefreshBalance = { profileViewModel.refreshOpenRouterBalance() },
                    onAnalyzeModel = { profileViewModel.analyzeCustomModel(it) },

                    onBack = { handleMiuixBack() }
                )
            }

            entry<MiuixRoute.SettingsDrive>(swipeDismiss = swipeBackDirection) {
                val uiState by profileViewModel.uiState.collectAsState()
                me.joxquin.notivas.ui.ajustes.subscreens.AjustesDriveScreen(
                    connected = uiState.googleDriveConnected,
                    email = uiState.googleDriveEmail,
                    lastSyncText = uiState.lastSyncAgoText,
                    cacheSize = uiState.googleDriveCacheSize,
                    onAuthSuccess = { token, refresh, email ->
                        profileViewModel.saveGoogleDriveAuth(token, refresh, email)
                    },
                    onUnlink = { profileViewModel.unlinkGoogleDrive() },
                    onClearCache = { profileViewModel.clearDraftsCache() },

                    onBack = { handleMiuixBack() }
                )
            }

            entry<MiuixRoute.SettingsToken>(swipeDismiss = swipeBackDirection) {
                val uiState by profileViewModel.uiState.collectAsState()
                me.joxquin.notivas.ui.ajustes.subscreens.AjustesTokenScreen(
                    authMode = uiState.authMode,
                    currentToken = uiState.currentToken,
                    autoRenewToken = uiState.autoRenewToken,
                    tokenExpiresAt = uiState.tokenExpiresAt,
                    isGeneratingToken = uiState.isGeneratingToken,
                    isUpdatingToken = uiState.isUpdatingToken,
                    onAutoRenewChange = { profileViewModel.setAutoRenewToken(it) },
                    onCreateStudentToken = { profileViewModel.createStudentToken() },
                    onUpdateManualToken = { profileViewModel.updateManualToken(it) },

                    onBack = { handleMiuixBack() }
                )
            }

            entry<MiuixRoute.SettingsAbout>(swipeDismiss = swipeBackDirection) {
                me.joxquin.notivas.ui.ajustes.subscreens.AjustesAboutScreen(

                    onOpenLicenses = { miuixNavigator.push(MiuixRoute.SettingsLicenses) },
                    onBack = { handleMiuixBack() }
                )
            }

            entry<MiuixRoute.SettingsLicenses>(swipeDismiss = swipeBackDirection) {
                me.joxquin.notivas.ui.ajustes.subscreens.AjustesLicensesScreen(

                    onBack = { handleMiuixBack() }
                )
            }
        }

        SnackbarHost(
            state = miuixSnackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (!isWideScreen) 88.dp else 24.dp)
        )
    }
        }
        TopLayerHost(topLayer)
    }
    }
    }

    lastUpdateInfo?.let { info ->
        UpdateDialog(
            updateInfo = info,

            backdrop = contentBackdrop,
            show = activeUpdateInfo != null && info.isUpdateAvailable,
            onDismiss = mainShellViewModel::dismissUpdate
        )
    }

    me.joxquin.notivas.ui.notas.components.ImportTemplateDialog(
        onDismiss = { showCatalogImportDialog = false },
        showApplyToAllToggle = true,

        backdrop = contentBackdrop,
        show = showCatalogImportDialog,
        onApplyTemplate = { template, applyToAll ->
            if (applyToAll) {
                notasViewModel.applyTemplateToAllCourses(template)
            } else {
                notasViewModel.applyTemplate(template)
            }
            showCatalogImportDialog = false
        }
    )
}
