package me.joxquin.notivas.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.outlined.Sync
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.close
import me.joxquin.notivas.shared.resources.drive_auth_error_title
import me.joxquin.notivas.shared.resources.drive_connected_status
import me.joxquin.notivas.shared.resources.onboarding_drive_link_btn
import me.joxquin.notivas.shared.resources.onboarding_drive_skip_btn
import me.joxquin.notivas.shared.resources.onboarding_finish_btn
import me.joxquin.notivas.shared.resources.onboarding_cloud_link_title
import me.joxquin.notivas.shared.resources.onboarding_cloud_link_desc
import me.joxquin.notivas.shared.resources.onboarding_cloud_card_drive_title
import me.joxquin.notivas.shared.resources.onboarding_cloud_card_drive_desc
import me.joxquin.notivas.shared.resources.onboarding_cloud_card_firebase_title
import me.joxquin.notivas.shared.resources.onboarding_cloud_card_firebase_desc
import me.joxquin.notivas.shared.resources.onboarding_cloud_card_privacy_title
import me.joxquin.notivas.shared.resources.onboarding_cloud_card_privacy_desc
import me.joxquin.notivas.shared.resources.onboarding_skip_dialog_title
import me.joxquin.notivas.shared.resources.onboarding_skip_dialog_desc
import me.joxquin.notivas.shared.resources.onboarding_skip_dialog_btn_confirm
import me.joxquin.notivas.shared.resources.onboarding_skip_dialog_btn_cancel
import me.joxquin.notivas.ui.components.miuix.GlassDialogActions
import me.joxquin.notivas.ui.onboarding.components.OnboardingStepIndicator
import me.joxquin.notivas.util.rememberGoogleAuthLauncher
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Text as Text
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Lock

@Composable
fun OnboardingGoogleDriveScreen(
    onFinish: () -> Unit,
    onBack: () -> Unit,
    onSaveGoogleAuth: (accessToken: String, refreshToken: String?, userEmail: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var connectedEmail by remember { mutableStateOf<String?>(null) }
    var authErrorMsg by remember { mutableStateOf<String?>(null) }
    var isAuthenticating by remember { mutableStateOf(false) }
    var showSkipWarningDialog by remember { mutableStateOf(false) }

    val authLauncher = rememberGoogleAuthLauncher(
        onAuthSuccess = { token, refresh, email ->
            isAuthenticating = false
            connectedEmail = email ?: "Google Drive"
            onSaveGoogleAuth(token, refresh, email)
        },
        onAuthError = { error ->
            isAuthenticating = false
            authErrorMsg = error
        }
    )

    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.back),
                        tint = MiuixTheme.colorScheme.onSurface
                    )
                }

                OnboardingStepIndicator(
                    currentStep = 4,
                    totalSteps = 4,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
        },
        containerColor = MiuixTheme.colorScheme.surface
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // 1. Hero Scalloped Badge con icono de nube
                DriveScallopedHeroBadge(
                    icon = Icons.Outlined.CloudQueue,
                    modifier = Modifier.size(112.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 2. Titulo Expresivo y Subtitulo Claro
                Text(
                    text = stringResource(Res.string.onboarding_cloud_link_title),
                    style = MiuixTheme.textStyles.title1.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5f).sp
                    ),
                    color = MiuixTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(Res.string.onboarding_cloud_link_desc),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 3. Banner de Cuenta Conectada (si la vinculacion fue exitosa)
                AnimatedVisibility(
                    visible = connectedEmail != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MiuixTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MiuixTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(Res.string.drive_connected_status),
                                    style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.Bold),
                                    color = MiuixTheme.colorScheme.primary
                                )
                                Text(
                                    text = connectedEmail ?: "",
                                    style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.SemiBold),
                                    color = MiuixTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 4. Tarjetas Bento de Beneficios
                DriveFeatureCard(
                    icon = Icons.Outlined.CloudUpload,
                    title = stringResource(Res.string.onboarding_cloud_card_drive_title),
                    description = stringResource(Res.string.onboarding_cloud_card_drive_desc)
                )

                Spacer(modifier = Modifier.height(12.dp))

                DriveFeatureCard(
                    icon = Icons.Outlined.Sync,
                    title = stringResource(Res.string.onboarding_cloud_card_firebase_title),
                    description = stringResource(Res.string.onboarding_cloud_card_firebase_desc)
                )

                Spacer(modifier = Modifier.height(12.dp))

                DriveFeatureCard(
                    icon = MiuixIcons.Symbol.Lock.toImageVector(),
                    title = stringResource(Res.string.onboarding_cloud_card_privacy_title),
                    description = stringResource(Res.string.onboarding_cloud_card_privacy_desc)
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            // 5. Botones de Accion Inferiores
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (connectedEmail != null) {
                            onFinish()
                        } else {
                            isAuthenticating = true
                            authLauncher.launchSignIn()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    cornerRadius = 28.dp,
                    colors = ButtonDefaults.buttonColors(
                        color = MiuixTheme.colorScheme.primary,
                        contentColor = MiuixTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = if (connectedEmail != null) {
                            stringResource(Res.string.onboarding_finish_btn)
                        } else {
                            stringResource(Res.string.onboarding_drive_link_btn)
                        },
                        style = MiuixTheme.textStyles.body1.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (connectedEmail == null) {
                    TextButton(
                        text = stringResource(Res.string.onboarding_drive_skip_btn),
                        onClick = { showSkipWarningDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        textStyle = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.SemiBold),
                        colors = ButtonDefaults.textButtonColors(
                            textColor = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    )
                }
            }
        }
    }

    GlassDialog(
        show = showSkipWarningDialog,
        backdrop = null,
        title = stringResource(Res.string.onboarding_skip_dialog_title),
        summary = stringResource(Res.string.onboarding_skip_dialog_desc),
        onDismissRequest = { showSkipWarningDialog = false },
    ) {
        GlassDialogActions {
            GlassDialogButton(
                onClick = {
                    if (showSkipWarningDialog) {
                        showSkipWarningDialog = false
                        onFinish()
                    }
                },
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
            ) {
                Text(
                    text = stringResource(Res.string.onboarding_skip_dialog_btn_confirm),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = { showSkipWarningDialog = false },
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(Res.string.onboarding_skip_dialog_btn_cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }

    GlassDialog(
        show = authErrorMsg != null,
        backdrop = null,
        title = stringResource(Res.string.drive_auth_error_title),
        summary = authErrorMsg,
        onDismissRequest = { authErrorMsg = null },
    ) {
        GlassDialogActions {
            GlassDialogButton(
                onClick = { authErrorMsg = null },
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
            ) {
                Text(
                    text = stringResource(Res.string.close),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}

@Composable
private fun DriveFeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MiuixTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MiuixTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.size(44.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.Bold),
                    color = MiuixTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun DriveScallopedHeroBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val badgeColor = MiuixTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f)
    val iconColor = MiuixTheme.colorScheme.primary

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension / 2f
            val innerRadius = outerRadius * 0.84f
            val petals = 12

            val path = Path()
            val totalSteps = petals * 4
            for (step in 0..totalSteps) {
                val angle = (step.toFloat() / totalSteps) * (2f * PI.toFloat())
                val wave = (cos(step.toFloat() / totalSteps * petals * 2f * PI.toFloat()) + 1f) / 2f
                val r = innerRadius + (outerRadius - innerRadius) * wave
                val x = center.x + r * cos(angle)
                val y = center.y + r * sin(angle)
                if (step == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            path.close()
            drawPath(path = path, color = badgeColor)
        }

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(52.dp)
        )
    }
}
