package me.joxquin.notivas.ui.dashboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.session_expired_banner_action
import me.joxquin.notivas.shared.resources.session_expired_banner_desc
import me.joxquin.notivas.shared.resources.session_expired_banner_title
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.ButtonDefaults as ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Text as Text
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import me.joxquin.notivas.util.DateTimeUtil
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface

@Composable
fun SessionExpiredBanner(
    onReconnect: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null
) {
    // Por defecto avisa de sesion vencida; con title/description sirve para avisar antes del vencimiento.
    val bannerTitle = title ?: stringResource(Res.string.session_expired_banner_title)
    val bannerDescription = description ?: stringResource(Res.string.session_expired_banner_desc)
    MiuixCard(
        modifier = modifier.fillMaxWidth(),
        colors = MiuixCardDefaults.defaultColors(color = MiuixTheme.colorScheme.errorContainer),
        insideMargin = androidx.compose.foundation.layout.PaddingValues(16.dp),
        onClick = onReconnect
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MiuixTheme.colorScheme.error,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bannerTitle,
                    style = MiuixTheme.textStyles.title2,
                    color = MiuixTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = bannerDescription,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            MiuixTextButton(
                text = stringResource(Res.string.session_expired_banner_action),
                onClick = onReconnect,
                colors = ButtonDefaults.textButtonColors(
                    color = MiuixTheme.colorScheme.error,
                    textColor = MiuixTheme.colorScheme.onErrorContainer
                )
            )
        }
    }
}

/** Fecha legible del vencimiento del token (ej. "Jueves 17 de Diciembre"), en la zona del dispositivo. */
fun formatTokenExpiryDate(expiresAtMillis: Long): String =
    me.joxquin.notivas.util.tokenExpiryDisplay(expiresAtMillis)?.let { DateTimeUtil.formatFullDate(it.date) } ?: ""
