package me.joxquin.notivas.ui.ajustes.subscreens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.about_app_description
import me.joxquin.notivas.shared.resources.about_developer_name
import me.joxquin.notivas.shared.resources.about_developer_title
import me.joxquin.notivas.shared.resources.about_license_name
import me.joxquin.notivas.shared.resources.about_license_title
import me.joxquin.notivas.shared.resources.about_licenses_summary
import me.joxquin.notivas.shared.resources.about_licenses_title
import me.joxquin.notivas.shared.resources.about_repo_subtitle
import me.joxquin.notivas.shared.resources.about_repo_title
import me.joxquin.notivas.shared.resources.settings_category_about
import me.joxquin.notivas.ui.ajustes.components.AjustesAppInfoFooter
import me.joxquin.notivas.ui.components.miuix.BackNavigationIcon
import me.joxquin.notivas.ui.components.miuix.CardItem
import me.joxquin.notivas.ui.components.miuix.MiuixBlurredBar
import me.joxquin.notivas.ui.components.miuix.MiuixPageTopAppBar
import me.joxquin.notivas.ui.components.miuix.groupedCardItems
import me.joxquin.notivas.ui.components.miuix.miuixBackdropModifier
import me.joxquin.notivas.ui.components.miuix.miuixPageContentPadding
import me.joxquin.notivas.ui.components.miuix.miuixPageScrollModifiers
import me.joxquin.notivas.ui.components.miuix.rememberMiuixBlurBackdrop
import me.joxquin.notivas.util.AppVersion
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.preference.ArrowPreference
import me.joxquin.notivas.shared.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesAboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLicenses: () -> Unit = {},
    lazyListState: LazyListState = rememberLazyListState()
) {
    val title = stringResource(Res.string.settings_category_about)
    val uriHandler = LocalUriHandler.current
    val versionName = AppVersion.get().versionName
    val versionCode = AppVersion.get().versionCode

    val backdrop = rememberMiuixBlurBackdrop()
    val scrollBehavior = MiuixScrollBehavior()
    val isWideScreen = me.joxquin.notivas.ui.util.LocalIsWideScreen.current

    MiuixScaffold(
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
        val contentPadding = miuixPageContentPadding(
            innerPadding = paddingValues,
            extraTop = 8.dp,
            extraStart = 0.dp,
            extraEnd = 0.dp,
            extraBottom = if (isWideScreen) 24.dp else 32.dp
        )

        Box(modifier = Modifier.fillMaxSize()) {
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
                    SmallTitle(text = stringResource(Res.string.settings_category_about))
                }

                groupedCardItems(
                    keyPrefix = "about",
                    items = listOf(
                        CardItem("version") {
                            ArrowPreference(
                                title = "NotiVas",
                                summary = "v$versionName ($versionCode) • " + stringResource(Res.string.about_app_description),
                                onClick = {}
                            )
                        },
                        CardItem("developer") {
                            ArrowPreference(
                                title = stringResource(Res.string.about_developer_title),
                                summary = stringResource(Res.string.about_developer_name),
                                onClick = {}
                            )
                        },
                        CardItem("repo") {
                            ArrowPreference(
                                title = stringResource(Res.string.about_repo_title),
                                summary = stringResource(Res.string.about_repo_subtitle),
                                onClick = {
                                    try {
                                        uriHandler.openUri("https://github.com/Joxquin/NotiVas-KMP")
                                    } catch (_: Exception) {}
                                }
                            )
                        },
                        CardItem("license") {
                            ArrowPreference(
                                title = stringResource(Res.string.about_license_title),
                                summary = stringResource(Res.string.about_license_name),
                                onClick = onOpenLicenses
                            )
                        },
                        CardItem("licenses") {
                            ArrowPreference(
                                title = stringResource(Res.string.about_licenses_title),
                                summary = stringResource(Res.string.about_licenses_summary),
                                onClick = onOpenLicenses
                            )
                        },
                    )
                )

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    AjustesAppInfoFooter(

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
