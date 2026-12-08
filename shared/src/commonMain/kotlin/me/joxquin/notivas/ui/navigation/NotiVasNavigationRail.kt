package me.joxquin.notivas.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun NotiVasNavigationRail(
    currentDestination: MainDestination,
    onNavigate: (MainDestination) -> Unit,
    isVisible: Boolean = true,
    modifier: Modifier = Modifier,
    badgeCountForUtilidades: Int = 3,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + slideInHorizontally { -it },
        exit = fadeOut() + slideOutHorizontally { -it },
        modifier = modifier
    ) {
        val outlineVariant = MiuixTheme.colorScheme.dividerLine
        NavigationRail(
            modifier = Modifier.drawBehind {
                drawLine(
                    color = outlineVariant.copy(alpha = 0.4f),
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            },
            color = MiuixTheme.colorScheme.surfaceContainer,
            showDivider = false,
            header = {
                Spacer(modifier = Modifier.height(16.dp))
            }
        ) {
            MainDestination.entries.forEach { destination ->
                val isSelected = currentDestination == destination
                NavigationRailItem(
                    selected = isSelected,
                    onClick = { onNavigate(destination) },
                    icon = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                    label = stringResource(destination.titleRes),
                    badge = if (destination == MainDestination.Utilidades && badgeCountForUtilidades > 0) {
                        {
                            Badge {
                                Text(badgeCountForUtilidades.toString())
                            }
                        }
                    } else null,
                )
            }
        }
    }
}
