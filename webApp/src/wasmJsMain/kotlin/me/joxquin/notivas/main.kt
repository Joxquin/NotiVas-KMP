package me.joxquin.notivas

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import me.joxquin.notivas.data.local.BuiltInAi

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    // IA incluida: key del build (secreto NOTIVAS_AI_KEY); vacía = el estudiante pone la suya.
    BuiltInAi.install(GeneratedBuiltInAi.key())
    ComposeViewport {
        App()
    }
}

