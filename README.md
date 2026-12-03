<p align="center">
  <img src="docs/assets/notivas-cover.svg" alt="NotiVas: tus notas de Canvas, claras y con un Copiloto con IA" width="100%">
</p>

<p align="center">
  <a href="https://github.com/Joxquin/NotiVas-KMP/actions/workflows/build.yml"><img src="https://github.com/Joxquin/NotiVas-KMP/actions/workflows/build.yml/badge.svg" alt="CI Android Build"></a>
  <img src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin Multiplatform">
  <img src="https://img.shields.io/badge/Compose-Multiplatform-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose Multiplatform">
  <img src="https://img.shields.io/badge/IA-Gemini%20incluida-F59E0B?logo=googlegemini&logoColor=white" alt="IA Gemini incluida">
  <img src="https://img.shields.io/badge/pruebas-125-4F6532" alt="125 pruebas">
  <img src="https://img.shields.io/badge/licencia-MIT-A23E18" alt="Licencia MIT">
</p>

<p align="center">
  <a href="https://joxquin.github.io/NotiVas-KMP/"><b>Probar en la web</b></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/Joxquin/NotiVas-KMP/releases"><b>Descargar el APK</b></a>
  &nbsp;·&nbsp;
  <a href="PRIVACY.md">Privacidad</a>
</p>

NotiVas es una app para estudiantes de Tecsup. Se conecta a Canvas LMS y reúne en un solo lugar tus notas, tareas, foros, horario y avance de cada curso, con un simulador de notas y un Copiloto con IA que responde usando tus datos reales.

Está hecha con Kotlin Multiplatform y Compose Multiplatform. Android es la plataforma principal; el mismo código corre en la web (Wasm), en escritorio (JVM) y tiene el proyecto de iOS.

## La app en movimiento

<table>
  <tr>
    <td align="center" width="25%"><img src="docs/assets/demo-inicio.gif" width="210" alt="Arranque de NotiVas: el promedio sube desde cero y los cursos entran uno por uno"><br><sub>Arranque: el promedio sube y los cursos entran uno por uno</sub></td>
    <td align="center" width="25%"><img src="docs/assets/pantalla-inicio.jpg" width="210" alt="Pantalla Inicio en Material 3"><br><sub>Inicio en Material 3</sub></td>
    <td align="center" width="25%"><img src="docs/assets/pantalla-curso.jpg" width="210" alt="Detalle de un curso con la tarjeta Pregúntale al Copiloto"><br><sub>Curso con "Pregúntale al Copiloto"</sub></td>
    <td align="center" width="25%"><img src="docs/assets/pantalla-inicio-miuix.jpg" width="210" alt="Pantalla Inicio con el diseño MIUIX de HyperOS"><br><sub>Inicio en MIUIX (HyperOS)</sub></td>
  </tr>
</table>

Esqueletos de carga con brillo, promedios que suben al aparecer, listas que entran escalonadas y respuestas del Copiloto que aparecen por bloques. Cada pantalla tiene dos diseños, Material 3 y MIUIX, con colores dinámicos (Monet) y modo oscuro.

## Qué hace

| Área | Qué ve el estudiante |
|---|---|
| Inicio | Promedio general, cursos con su nota y estado, actividad reciente y accesos rápidos. |
| Curso | Avance, entregables, módulos de Canvas, ruta de aprendizaje y preguntas rápidas al Copiloto. |
| Tareas | Consigna limpia, estado de entrega, borradores en Google Drive y una pre-revisión con IA antes de entregar. |
| Notas | Simulador por grupos de evaluación: qué nota necesitas para aprobar o llegar a tu meta. |
| Rendimiento | Promedio por curso y en riesgo, con la misma cifra en todas las pantallas. |
| Foros y horario | Debates del curso con su detalle y el horario semanal. |
| Copiloto IA | Chat que consulta tus notas y tareas con herramientas propias (ver abajo). |
| Ajustes | Tema Material 3 o MIUIX, colores dinámicos, idioma, notificaciones, token de Canvas y, si quieres, tu propia key de IA. |

## Copiloto con IA

<p align="center">
  <img src="docs/assets/copiloto-flujo.svg" alt="Tu pregunta va a Gemini, que llama a las herramientas de NotiVas y responde con tus notas reales" width="100%">
</p>

El Copiloto usa la API de chat de Gemini (Google AI Studio) u OpenRouter con llamado a funciones. No inventa cifras: llama a herramientas de la app y responde con ese resultado.

- `get_grades_summary`: promedio de cada curso y promedio general, con la misma cuenta del simulador.
- `calculate_needed_grade`: cuánto necesitas en lo que falta para aprobar o llegar a una meta.
- Herramientas de Canvas para tareas, módulos, detalles y comentarios del docente.

La IA viene incluida: al compilar, la app (Android y web) toma una key de Gemini del secreto `NOTIVAS_AI_KEY` de GitHub Actions, así el Copiloto y la pre-revisión de tareas funcionan sin configurar nada. En la web la key va ofuscada dentro de los archivos publicados. Cada estudiante puede poner su propia key en Ajustes; la suya tiene prioridad y se queda en su dispositivo. Si el proveedor está saturado (503) o limita las peticiones (429), la app reintenta y muestra un mensaje claro en lugar del error crudo.

## Semestre de prueba

En la pantalla de bienvenida, toca **Probar un semestre sin cuenta**. La demo usa tareas y notas ficticias. En la versión web, añade `?demo=1` a la dirección de NotiVas para entrar directamente.

1. Abre **Modo Rescate** y elige 30, 60 o 90 minutos. Ajusta la duración de cada pendiente para ver cuáles puedes terminar antes de su plazo.
2. Toca **Adelantar la entrega de Redes**. El **Radar de cambios** muestra el plazo anterior y el nuevo, y el plan se recalcula.
3. En **Simular una nota**, cambia la nota del informe para ver cómo varía el promedio proyectado.
4. Toca el **Informe de Redes** y abre **Entrega en equipo**. Edita los pasos de la consigna, asigna responsables y fechas, y revisa el texto antes de compartirlo.

## Arquitectura

La app sigue MVVM con flujo de datos en una sola dirección (UDF): la pantalla dibuja el estado que le da su ViewModel y le avisa de cada acción; el ViewModel pide los datos a repositorios y casos de uso, y publica un nuevo estado.

```mermaid
flowchart LR
    subgraph UI["ui (Compose)"]
        S["Pantallas MIUIX y Material 3"]
    end
    subgraph VM["ViewModels"]
        V["UiState en StateFlow"]
    end
    subgraph D["domain"]
        U["Casos de uso<br/>AcademicCalculatorUseCase<br/>GradeInsights"]
    end
    subgraph DATA["data"]
        R["Repositorios<br/>Canvas, Copilot, Simulación"]
        L[("Room<br/>caché sin conexión")]
        API["Ktor<br/>Canvas API, IA"]
        C["Firebase<br/>Auth y Firestore"]
    end
    S -- eventos --> V
    V -- estado --> S
    V --> U
    V --> R
    U --> R
    R --> L
    R --> API
    R --> C
```

- `shared/src/commonMain/kotlin/me/joxquin/notivas/`
  - `ui/`: pantallas, componentes y ViewModels. Cada pantalla tiene su versión MIUIX y su versión Material 3 (reglas en [AGENTS.md](AGENTS.md)).
  - `domain/`: cálculo de promedios, nota necesaria y otras reglas de negocio, sin dependencias de UI.
  - `data/`: repositorios, servicios remotos (Ktor), base local (Room) y sincronización en la nube.
  - `di/AppModule.kt`: crea y comparte las dependencias.
- Persistencia: Room 3 con SQLite (también en la web con `sqlite-web`). Los datos de Canvas quedan en caché y la app sigue funcionando sin internet.
- Nube: Firebase Authentication y Firestore guardan el respaldo del simulador por usuario. Las reglas están en [firebase/firestore.rules](firebase/firestore.rules): cada usuario solo lee y escribe lo suyo.
- `cloudflare-proxy/`: Worker de Cloudflare que da CORS a la versión web y la vinculación temporal por QR o PIN.
- `ponderacion/`: plantillas de ponderación de Tecsup para importar al simulador.

## Multiplataforma

El 93 % del código vive en `shared/commonMain` y se escribe una sola vez. Lo propio de cada plataforma (notificaciones, almacenamiento seguro, compartir) va con `expect`/`actual`.

| Plataforma | Estado | Código propio |
|---|---|---|
| Android | App principal | 2 902 líneas |
| Web (Wasm) | Publicada en GitHub Pages | 1 104 líneas |
| Escritorio (JVM) | Mismo código sobre la JVM | 1 162 líneas |
| iOS | Proyecto listo; probada en Android y web | 679 líneas |
| **Compartido** | `shared/commonMain` | **78 146 líneas (93 %)** |

## Seguridad

- El repositorio no contiene llaves, tokens ni archivos de configuración privados. `local.properties`, `google-services.json` y los keystores están en `.gitignore`.
- La firma de release toma el keystore y sus contraseñas de los secretos de GitHub Actions, y la key de la IA incluida llega igual, del secreto `NOTIVAS_AI_KEY` al compilar.
- El token de Canvas se renueva solo antes de vencer y los registros (logs) no imprimen datos del estudiante.

## Tecnologías

Kotlin 2.4 · Compose Multiplatform 1.13 · MIUIX 0.9.5 · Material 3 · Room 3 · Ktor 3 · kotlinx.serialization · Coil 3 · Firebase · Android Gradle Plugin 9 · GitHub Actions.

## Cómo compilar

Requisitos: JDK 21 y Android Studio (o solo el Android SDK).

1. Clona el repositorio.
2. Copia [local.properties.example](local.properties.example) como `local.properties` y pon la ruta de tu SDK.
3. Pide `androidApp/google-services.json` al dueño del proyecto para tener login y respaldo en la nube.
4. Compila e instala:

```bash
./gradlew :androidApp:assembleDebug        # APK de depuración
./gradlew :shared:jvmTest                  # pruebas unitarias
./gradlew :webApp:wasmJsBrowserDevelopmentRun   # versión web local
```

## Integración continua

| Workflow | Cuándo corre | Qué hace |
|---|---|---|
| [build.yml](.github/workflows/build.yml) | Push o pull request a `main`, `feature/**`, `refactor/**` y `fix/**` que toque el código | Compila el APK de depuración y lo deja como artefacto. |
| [release.yml](.github/workflows/release.yml) | A mano, eligiendo patch, minor o major | Sube la versión, firma el APK, redacta las notas con Gemini y crea el Release. |
| [pages.yml](.github/workflows/pages.yml) | Push a `main` que toque la web o el código compartido | Publica la versión web en GitHub Pages. |

## Pruebas

125 pruebas unitarias en `shared/src/commonTest` y `shared/src/jvmTest`. Cubren el cálculo de promedios y de la nota necesaria, la IA incluida y la detección del proveedor por la API key, la clasificación de errores de la IA, la lectura de consignas, el vencimiento del token, la sincronización con la nube y que cada texto tenga su traducción. Se corren con `./gradlew :shared:jvmTest`.

## Equipo

Proyecto final del curso Programación en Móviles, Tecsup.

- Aguilar Albarracin, Joaquin Mateo ([@Joxquin](https://github.com/Joxquin))
- Alvarez Sayaverde, Alejandro Aaron
- Carrillo López, Mirly Rudy
- Quispe Turpo, David Daniel
- Surco Alvarez, Ruth Anabel

## Licencia

[MIT](LICENSE)
