package me.joxquin.notivas

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlin.js.ExperimentalWasmJsInterop
import me.joxquin.notivas.data.local.BuiltInAi

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("() => new URLSearchParams(window.location.search).get('demo') === '1'")
private external fun shouldOpenSemesterDemo(): Boolean

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    // IA incluida: key del build (secreto NOTIVAS_AI_KEY); vacía = el estudiante pone la suya.
    BuiltInAi.install(GeneratedBuiltInAi.key())
    val startInDemo = shouldOpenSemesterDemo()
    ComposeViewport {
        App(startInDemo = startInDemo)
    }
}

