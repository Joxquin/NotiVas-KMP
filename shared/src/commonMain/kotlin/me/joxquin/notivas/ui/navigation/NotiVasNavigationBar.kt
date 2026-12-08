package me.joxquin.notivas.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.nav_ajustes
import me.joxquin.notivas.shared.resources.nav_copilot
import me.joxquin.notivas.shared.resources.nav_inicio
import me.joxquin.notivas.shared.resources.nav_utilidades
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.symbol.Settings

enum class MainDestination(
    val titleRes: StringResource,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    Inicio(Res.string.nav_inicio, Icons.Filled.Home, Icons.Outlined.Home),
    Utilidades(Res.string.nav_utilidades, Icons.Filled.Analytics, Icons.Outlined.Analytics),
    Copilot(Res.string.nav_copilot, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    Ajustes(Res.string.nav_ajustes, MiuixIcons.Symbol.Settings.toImageVector(), MiuixIcons.Symbol.Settings.toImageVector())
}

@Composable
fun NotiVasNavigationBar(
    currentDestination: MainDestination,
    onNavigate: (MainDestination) -> Unit,
    isVisible: Boolean = true,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(200)) + slideInVertically(animationSpec = tween(250)) { it },
        exit = fadeOut(animationSpec = tween(150)) + slideOutVertically(animationSpec = tween(200)) { it },
        modifier = modifier
    ) {
        val outlineVariant = MiuixTheme.colorScheme.dividerLine
        NavigationBar(
            modifier = Modifier.drawBehind {
                drawLine(
                    color = outlineVariant.copy(alpha = 0.4f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            },
            color = MiuixTheme.colorScheme.surfaceContainer,
            showDivider = false,
        ) {
            MainDestination.entries.forEach { destination ->
                val isSelected = currentDestination == destination
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onNavigate(destination) },
                    icon = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                    label = stringResource(destination.titleRes),
                )
            }
        }
    }
}
