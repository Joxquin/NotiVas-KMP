package me.joxquin.notivas.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.onboarding_login_sso
import me.joxquin.notivas.shared.resources.onboarding_token_switch_btn
import me.joxquin.notivas.shared.resources.onboarding_token_dialog_title
import me.joxquin.notivas.shared.resources.onboarding_token_dialog_desc
import me.joxquin.notivas.shared.resources.onboarding_token_dialog_btn_generate
import me.joxquin.notivas.shared.resources.onboarding_token_dialog_btn_cookies
import me.joxquin.notivas.ui.components.CanvasLoginWebView
import me.joxquin.notivas.ui.components.miuix.GlassDialogActions
import me.joxquin.notivas.ui.onboarding.components.OnboardingStepIndicator
import me.joxquin.notivas.getPlatform
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Text as Text
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Key
import top.yukonga.miuix.kmp.icon.symbol.Lock

@Composable
fun OnboardingWebLoginScreen(
    universityUrl: String,
    onLoginSuccess: (cookies: String, csrfToken: String?, generateStudentToken: Boolean) -> Unit,
    onUseManualToken: () -> Unit,
    onBack: () -> Unit,
) {
    var isLoading by remember { mutableStateOf(true) }
    var pendingLoginCredentials by remember { mutableStateOf<Pair<String, String?>?>(null) }

    val isWebPlatform = remember { getPlatform().name.contains("Web") }

    val formattedLoginUrl = remember(universityUrl) {
        val clean = universityUrl.trim().trimEnd('/')
        if (clean.endsWith("/login/canvas") || clean.endsWith("/login")) {
            clean
        } else {
            "$clean/login/canvas"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = stringResource(Res.string.onboarding_login_sso),
                subtitle = universityUrl.removePrefix("https://").removePrefix("http://"),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back),
                            tint = MiuixTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onUseManualToken) {
                        Icon(
                            imageVector = MiuixIcons.Symbol.Key.toImageVector(),
                            contentDescription = stringResource(Res.string.onboarding_token_switch_btn),
                            tint = MiuixTheme.colorScheme.primary
                        )
                    }
                    OnboardingStepIndicator(
                        currentStep = 2,
                        totalSteps = if (isWebPlatform) 2 else 4,
                        modifier = Modifier.padding(end = 16.dp, start = 4.dp)
                    )
                },
                color = MiuixTheme.colorScheme.surface
            )
        },
        containerColor = MiuixTheme.colorScheme.surface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    colors = ProgressIndicatorDefaults.progressIndicatorColors(foregroundColor = MiuixTheme.colorScheme.primary)
                )
            }

            // Barra informativa sutil
            Surface(
                color = MiuixTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = MiuixIcons.Symbol.Lock.toImageVector(),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MiuixTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Inicia sesion con tu cuenta institucional. NotiVas capturara tu sesion automaticamente de forma segura.",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // WebView embebido con esquinas suaves
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                CanvasLoginWebView(
                    url = formattedLoginUrl,
                    onLoginSuccess = { cookies, csrfToken ->
                        val isAlreadyToken = cookies.startsWith("access_token=") || cookies.startsWith("Bearer ")
                        if (isAlreadyToken || isWebPlatform) {
                            onLoginSuccess(cookies, csrfToken, false)
                        } else {
                            pendingLoginCredentials = Pair(cookies, csrfToken)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    onPageStarted = { isLoading = true },
                    onPageFinished = { isLoading = false }
                )
            }
        }

        // Diálogo de consentimiento para generar el token de estudiante permanente
        val creds = pendingLoginCredentials
        GlassDialog(
            show = creds != null,
            backdrop = null,
            title = stringResource(Res.string.onboarding_token_dialog_title),
            summary = stringResource(Res.string.onboarding_token_dialog_desc),
            onDismissRequest = { pendingLoginCredentials = null },
        ) {
            GlassDialogActions {
                GlassDialogButton(
                    onClick = {
                        if (creds != null) {
                            pendingLoginCredentials = null
                            onLoginSuccess(creds.first, creds.second, true)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    role = GlassDialogButtonRole.Primary,
                ) {
                    Text(
                        text = stringResource(Res.string.onboarding_token_dialog_btn_generate),
                        style = MiuixTheme.textStyles.button,
                    )
                }
                GlassDialogButton(
                    onClick = {
                        if (creds != null) {
                            pendingLoginCredentials = null
                            onLoginSuccess(creds.first, creds.second, false)
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(Res.string.onboarding_token_dialog_btn_cookies),
                        style = MiuixTheme.textStyles.button,
                    )
                }
            }
        }
    }
}
