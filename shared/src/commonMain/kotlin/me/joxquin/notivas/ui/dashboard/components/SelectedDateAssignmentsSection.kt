package me.joxquin.notivas.ui.dashboard.components

import androidx.compose.foundation.shape.RoundedCornerShape
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.joxquin.notivas.ui.dashboard.AssignmentUiModel
import me.joxquin.notivas.util.DateComponents
import me.joxquin.notivas.util.DateTimeUtil
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton

@Composable
fun SelectedDateAssignmentsSection(
    selectedDate: DateComponents,
    assignments: List<AssignmentUiModel>,
    onClearDate: () -> Unit,
    onAssignmentClick: (AssignmentUiModel) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val dateFormatted = DateTimeUtil.formatFullDate(selectedDate)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Entregas: $dateFormatted",
                style = MiuixTheme.textStyles.body2,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.primary
            )
            TextButton(
                text = "Ver todo",
                onClick = onClearDate,
                insideMargin = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                textStyle = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.SemiBold)
            )
        }

        if (assignments.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                colors = CardDefaults.defaultColors(
                    color = MiuixTheme.colorScheme.surfaceContainer
                )
            ) {
                Text(
                    text = "No hay entregas programadas para esta fecha.",
                    modifier = Modifier.padding(16.dp),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
        } else {
            assignments.forEach { item ->
                ExpressiveAssignmentCard(
                    uiModel = item,
                    onClick = { onAssignmentClick(item) }
                )
            }
        }
    }
}

@Composable
fun ExpressiveAssignmentCard(
    uiModel: AssignmentUiModel,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val assignment = uiModel.assignment
    val accentColor = when (assignment.status) {
        "upcoming" -> MiuixTheme.colorScheme.primary
        "completed" -> MiuixTheme.colorScheme.tertiaryContainer
        else -> MiuixTheme.colorScheme.error
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 16.dp,
        colors = CardDefaults.defaultColors(
            color = MiuixTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiModel.courseName,
                    style = MiuixTheme.textStyles.footnote2,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                when (assignment.status) {
                    "completed" -> {
                        val gradeText = when {
                            assignment.score != null -> "${assignment.score} pts"
                            assignment.grade != null -> assignment.grade
                            else -> "Entregada"
                        }
                        Badge(
                            containerColor = MiuixTheme.colorScheme.tertiaryContainer,
                            contentColor = MiuixTheme.colorScheme.onTertiaryContainer
                        ) {
                            Text(gradeText, fontWeight = FontWeight.Bold)
                        }
                    }

                    "missing" -> {
                        Badge(
                            containerColor = MiuixTheme.colorScheme.errorContainer,
                            contentColor = MiuixTheme.colorScheme.onErrorContainer
                        ) {
                            Text("Vencida", fontWeight = FontWeight.Bold)
                        }
                    }

                    else -> {
                        if (assignment.dueAt == null) {
                            Badge(
                                containerColor = MiuixTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            ) {
                                Text("Sin fecha", fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = assignment.name,
                style = MiuixTheme.textStyles.body1,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val ptsText = assignment.pointsPossible?.let { "${it.toInt()} pts" } ?: "Sin puntos"
                Text(
                    text = "Valor: $ptsText",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )

                val dueText = assignment.dueAt?.let { iso ->
                    val comp = DateTimeUtil.parseIsoToComponents(iso)
                    if (comp != null) {
                        val d = comp.date
                        val h = if (comp.hour < 10) "0${comp.hour}" else "${comp.hour}"
                        val m = if (comp.minute < 10) "0${comp.minute}" else "${comp.minute}"
                        "${d.day}/${d.month} $h:$m"
                    } else {
                        iso
                    }
                } ?: "Sin fecha límite"

                val dueLabel = if (assignment.status == "missing") "Venció:" else "Vence:"
                Text(
                    text = "$dueLabel $dueText",
                    style = MiuixTheme.textStyles.footnote1,
                    fontWeight = FontWeight.Medium,
                    color = if (assignment.status == "missing") MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.onSurface
                )
            }
        }
    }
}
