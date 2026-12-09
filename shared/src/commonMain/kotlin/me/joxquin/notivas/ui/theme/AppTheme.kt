package me.joxquin.notivas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import me.joxquin.notivas.ui.components.miuix.LocalMiuixBlurEnabled
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Monet activado por defecto
    blurEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    SystemAppearanceEffect(darkTheme = darkTheme)

    val miuixColorSchemeMode = when {
        dynamicColor -> if (darkTheme) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight
        darkTheme -> ColorSchemeMode.Dark
        else -> ColorSchemeMode.Light
    }
    val miuixThemeController = remember(miuixColorSchemeMode, darkTheme) {
        ThemeController(
            colorSchemeMode = miuixColorSchemeMode,
            lightColors = WarmMiuixLightColors,
            darkColors = WarmMiuixDarkColors,
            isDark = darkTheme
        )
    }

    MiuixTheme(controller = miuixThemeController) {
        CompositionLocalProvider(LocalMiuixBlurEnabled provides blurEnabled) {
            content()
        }
    }
}
