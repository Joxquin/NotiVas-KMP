package me.joxquin.notivas.ui.theme

/**
 * Determina si la plataforma y versión actual del sistema operativo soporta
 * el sistema visual y los efectos avanzados de HyperOS MIUIX.
 *
 * En Android requiere Android 13+ (API 33+) debido al uso de RuntimeShader/AGSL.
 * En versiones anteriores (Android 8 a 12) se mantiene la interfaz MIUIX pero
 * se desactivan los efectos avanzados de desenfoque y recorte de esquinas.
 */
expect fun isMiuixThemeSupported(): Boolean

