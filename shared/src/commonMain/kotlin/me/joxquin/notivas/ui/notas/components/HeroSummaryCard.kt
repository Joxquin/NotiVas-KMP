package me.joxquin.notivas.ui.notas.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.ui.notas.RiskLevel
import androidx.compose.ui.text.style.TextOverflow
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.hero_current_average
import me.joxquin.notivas.shared.resources.hero_evaluated_progress
import me.joxquin.notivas.shared.resources.hero_projected_final
import me.joxquin.notivas.shared.resources.hero_status_good
import me.joxquin.notivas.shared.resources.hero_status_no_data
import me.joxquin.notivas.shared.resources.hero_status_regular
import me.joxquin.notivas.shared.resources.hero_status_risk
import me.joxquin.notivas.shared.resources.hero_status_watch
import me.joxquin.notivas.shared.resources.hero_summary_title
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Info

@Composable
fun HeroSummaryCard(
    currentAverage: Float,
    progressRatio: Float,
    riskLevel: RiskLevel,
    projectedGrade: Float,
    modifier: Modifier = Modifier
) {
    // Sube animado y con el mismo truncado que Rendimiento (antes redondeaba: 16.85 salía 16.9 aquí y 16.8 allá).
    val formattedAvg = me.joxquin.notivas.ui.components.formatAverageOneDecimal(
        me.joxquin.notivas.ui.components.animatedCountUp(currentAverage.toDouble())
    )
    val formattedProj = ((projectedGrade * 10f).roundToInt() / 10f).toString()
    val evaluatedPct = (progressRatio * 100f).roundToInt().coerceIn(0, 100)

    val (statusLabel, statusBg, statusContentColor, statusIcon) = when (riskLevel) {
        RiskLevel.Safe -> Quadruple(
            stringResource(if (currentAverage >= 14f) Res.string.hero_status_good else Res.string.hero_status_regular),
            MiuixTheme.colorScheme.surfaceContainerHigh,
            MiuixTheme.colorScheme.primary,
            Icons.Default.CheckCircle
        )
        RiskLevel.ModerateRisk -> Quadruple(
            stringResource(Res.string.hero_status_watch),
            MiuixTheme.colorScheme.surfaceContainerHigh,
            MiuixTheme.colorScheme.onSurface,
            MiuixIcons.Symbol.Info.toImageVector()
        )
        RiskLevel.HighRisk -> Quadruple(
            stringResource(Res.string.hero_status_risk),
            MiuixTheme.colorScheme.errorContainer,
            MiuixTheme.colorScheme.onErrorContainer,
            Icons.Default.Warning
        )
        RiskLevel.NoData -> Quadruple(
            stringResource(Res.string.hero_status_no_data),
            MiuixTheme.colorScheme.surfaceContainerHigh,
            MiuixTheme.colorScheme.onSurfaceVariantSummary,
            MiuixIcons.Symbol.Info.toImageVector()
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainer),
        insideMargin = PaddingValues(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: Etiqueta y Badge de Rendimiento / Riesgo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.hero_summary_title),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(statusBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = null,
                        tint = statusContentColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusContentColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Grid: Promedio Actual y Proyección Final
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Promedio Actual
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MiuixTheme.colorScheme.surfaceContainerHigh)
                        .padding(14.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.hero_current_average),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formattedAvg,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.primary
                    )
                }

                // Proyección Final
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MiuixTheme.colorScheme.surfaceContainerHigh)
                        .padding(14.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.hero_projected_final),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formattedProj,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onSurface
                    )
                }
            }

            // Barra de Avance Evaluado
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(Res.string.hero_evaluated_progress),
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    Text(
                        text = "$evaluatedPct%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onSurface
                    )
                }
                LinearProgressIndicator(
                    progress = progressRatio.coerceIn(0f, 1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    colors = ProgressIndicatorDefaults.progressIndicatorColors(
                        foregroundColor = MiuixTheme.colorScheme.primary,
                        backgroundColor = MiuixTheme.colorScheme.surfaceContainerHigh
                    )
                )
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
