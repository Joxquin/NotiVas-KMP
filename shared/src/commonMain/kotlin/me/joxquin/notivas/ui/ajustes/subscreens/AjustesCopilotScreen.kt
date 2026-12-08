package me.joxquin.notivas.ui.ajustes.subscreens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.joxquin.notivas.data.local.CopilotProvider
import me.joxquin.notivas.data.repository.OpenRouterAccountBalance
import me.joxquin.notivas.data.model.CustomModelAnalysisResult
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.settings_category_copilot
import me.joxquin.notivas.ui.ajustes.components.CopilotSettingsSection
import me.joxquin.notivas.ui.components.miuix.BackNavigationIcon
import me.joxquin.notivas.ui.components.miuix.MiuixBlurredBar
import me.joxquin.notivas.ui.components.miuix.MiuixPageTopAppBar
import me.joxquin.notivas.ui.components.miuix.miuixBackdropModifier
import me.joxquin.notivas.ui.components.miuix.miuixPageContentPadding
import me.joxquin.notivas.ui.components.miuix.miuixPageScrollModifiers
import me.joxquin.notivas.ui.components.miuix.rememberMiuixBlurBackdrop
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold as Scaffold
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults

@Composable
fun AjustesCopilotScreen(
    enabled: Boolean,
    provider: CopilotProvider,
    apiKey: String?,
    selectedModel: String,
    googleAiStudioApiKey: String?,
    googleAiStudioModel: String,
    totalTokens: Long,
    balance: OpenRouterAccountBalance?,
    isLoadingBalance: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onProviderChange: (CopilotProvider) -> Unit,
    onApiKeyChange: (String?) -> Unit,
    onModelChange: (String) -> Unit,
    onGoogleAiStudioApiKeyChange: (String?) -> Unit,
    onGoogleAiStudioModelChange: (String) -> Unit,
    onRefreshBalance: () -> Unit,
    onAnalyzeModel: (suspend (String) -> CustomModelAnalysisResult)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    lazyListState: LazyListState = rememberLazyListState()
) {
    val title = stringResource(Res.string.settings_category_copilot)

    val backdrop = rememberMiuixBlurBackdrop()
    val scrollBehavior = MiuixScrollBehavior()

    Scaffold(
        popupHost = {},
        topBar = {
            MiuixBlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior
            ) {
                MiuixPageTopAppBar(
                    title = title,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        BackNavigationIcon(onClick = onBack)
                    }
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        val isWideScreen = me.joxquin.notivas.ui.util.LocalIsWideScreen.current
        val contentPadding = miuixPageContentPadding(
            innerPadding = paddingValues,
            extraTop = 8.dp,
            extraStart = 0.dp,
            extraEnd = 0.dp,
            extraBottom = if (isWideScreen) 24.dp else 32.dp
        )

        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = lazyListState,
                contentPadding = contentPadding,
                overscrollEffect = null,
                modifier = Modifier
                    .fillMaxSize()
                    .miuixBackdropModifier(backdrop)
                    .miuixPageScrollModifiers(scrollBehavior)
            ) {
                item {
                    CopilotSettingsSection(
                        enabled = enabled,
                        provider = provider,
                        apiKey = apiKey,
                        selectedModel = selectedModel,
                        googleAiStudioApiKey = googleAiStudioApiKey,
                        googleAiStudioModel = googleAiStudioModel,
                        totalTokens = totalTokens,
                        balance = balance,
                        isLoadingBalance = isLoadingBalance,
                        onEnabledChange = onEnabledChange,
                        onProviderChange = onProviderChange,
                        onApiKeyChange = onApiKeyChange,
                        onModelChange = onModelChange,
                        onGoogleAiStudioApiKeyChange = onGoogleAiStudioApiKeyChange,
                        onGoogleAiStudioModelChange = onGoogleAiStudioModelChange,
                        onRefreshBalance = onRefreshBalance,
                        onAnalyzeModel = onAnalyzeModel,

                        backdrop = backdrop
                    )
                }
            }

            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(lazyListState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                trackPadding = contentPadding
            )
        }
    }
}
