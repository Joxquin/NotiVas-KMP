package me.joxquin.notivas.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import kotlin.js.ExperimentalWasmJsInterop
import me.joxquin.notivas.data.local.AppLanguage

/**
 * Cambia el idioma que lee Compose en la web. index.html hace que navigator.languages devuelva
 * window.__notivasLocale; aquí se actualiza, se guarda para la próxima visita y se avisa a Compose con
 * el evento languagechange para que olvide el idioma que tenía guardado.
 */
@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    """(locale) => {
        if (window.__notivasLocale === locale) return;
        window.__notivasLocale = locale;
        try { localStorage.setItem('notivas.webLocale', locale); } catch (e) {}
        window.dispatchEvent(new Event('languagechange'));
    }"""
)
private external fun applyWebLocale(locale: String)

/**
 * En la web el idioma no depende del navegador: NotiVas y su IA están en español, así que la app sale en
 * español salvo que el estudiante elija inglés en Ajustes. Al cambiarlo, key() vuelve a dibujar toda la
 * app con los textos del idioma nuevo.
 */
@Composable
actual fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val locale = if (language == AppLanguage.ENGLISH) "en" else "es"
    applyWebLocale(locale)
    key(locale) {
        content()
    }
}
