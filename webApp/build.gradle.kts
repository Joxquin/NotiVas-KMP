import java.util.Properties
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

// IA incluida, igual que en Android: la key llega al compilar desde el secreto NOTIVAS_AI_KEY (CI)
// o notivas.aiKey en local.properties, y nunca va en el repositorio. Todo lo que publica la web es
// público, así que la key se escribe ofuscada en un archivo generado dentro de build/ para que no
// aparezca tal cual en los archivos de la página. Vacía = cada estudiante pone su propia key en Ajustes.
val notivasAiKey: String = (providers.environmentVariable("NOTIVAS_AI_KEY").orNull
    ?: rootProject.file("local.properties").takeIf { it.isFile }?.let { file ->
        Properties().apply { file.inputStream().use { load(it) } }.getProperty("notivas.aiKey")
    })?.trim().orEmpty()
require(notivasAiKey.all { it.isLetterOrDigit() || it in "._-" }) { "NOTIVAS_AI_KEY has unexpected characters" }

val generateBuiltInAiKey = tasks.register("generateBuiltInAiKey") {
    val salt = "NotiVas-Web-Tecsup"
    val encoded = notivasAiKey.mapIndexed { i, c -> c.code xor salt[i % salt.length].code }.joinToString(", ")
    val outputDir = layout.buildDirectory.dir("generated/builtInAi/kotlin")
    inputs.property("keyFingerprint", encoded.hashCode())
    outputs.dir(outputDir)
    doLast {
        val file = outputDir.get().file("me/joxquin/notivas/GeneratedBuiltInAi.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |// Generado por la tarea :webApp:generateBuiltInAiKey al compilar. No editar ni subir al repositorio.
            |package me.joxquin.notivas
            |
            |internal object GeneratedBuiltInAi {
            |    private const val SALT = "$salt"
            |    private val DATA = intArrayOf($encoded)
            |
            |    fun key(): String = CharArray(DATA.size) { i -> Char(DATA[i] xor SALT[i % SALT.length].code) }.concatToString()
            |}
            |""".trimMargin()
        )
    }
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "notivasApp.js"
                devServer = (devServer ?: KotlinWebpackConfig.DevServer()).apply {
                    port = 8080
                    open = false
                }
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
        }
        wasmJsMain {
            kotlin.srcDir(generateBuiltInAiKey)
        }
    }
}
