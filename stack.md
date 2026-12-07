# Frontend Stack — SimpMusic (legacy UI)

Reference document for rebuilding the SimpMusic frontend on the **same stack** as the
original UI. The backend (`core/*`, `media3`, services) is intentionally untouched;
this file captures only the presentation/app-shell layer that was removed.

## Module layout (old frontend)

| Module | Role |
|---|---|
| `:composeApp` | Shared KMP library holding all Compose UI, ViewModels, navigation, theme, resources, expect/actuals. Targets: `android` (KMP library) + `jvm`. iOS targets (`iosArm64`, `iosSimulatorArm64`) are present but commented out. |
| `:androidApp` | Android application shell (Application, MainActivity, services, widgets, manifest). Depends on `:composeApp`. |
| `:vivoAndroidApp` | Thin clone of `:androidApp` shipped under vivo's package name (`com.spotify.music`) so vivo's Origin Island / music widget recognize it. Otherwise mirrors `:androidApp`. |
| `:desktopApp` | JVM application shell (main entry, jpackage/Conveyor packaging, desktop-only UI: title bar, mini player window, crash dialog). Depends on `:composeApp`. |

Dependency direction: `androidApp`/`desktopApp` → `:composeApp` → `core/*`. No core module depends on the frontend.

## Core tooling

| Tool | Version |
|---|---|
| Kotlin | 2.4.21 |
| Kotlin Serialization (plugin) | 2.4.21 |
| KSP | 2.3.9 |
| Gradle AGP | 9.5.3 |
| Compose Compiler (Kotlin plugin) | 2.4.21 |
| Compose Multiplatform (JetBrains) | 1.13.0-rc01 |
| Android Compose BOM | 2026.09.00 |
| androidx Material3 (expressive) | 1.5.0-rc01 |
| JDK (compile/target) | 21 |
| Kotlin coroutines | 1.11.0 |

## Android targets

- `compileSdk` 37 (Android 16, `minorApiLevel = 2`)
- `minSdk` 26
- `targetSdk` 36
- `namespace` `com.maxrave.simpmusic` (app), `com.maxrave.simpmusic.composeapp` (shared lib)
- Core library desugaring enabled (`desugar_jdk_libs_nio` 2.1.5)
- View binding + Compose + BuildConfig enabled
- Multi-dex enabled; ABI splits `armeabi-v7a`, `arm64-v8a`, `x86_64`

## UI framework

- **Jetpack Compose** (Android) via Compose BOM `2026.09.00` + `material3` `1.5.0-rc01`
- **Compose Multiplatform** (JetBrains) `1.13.0-rc01` for shared UI across Android/Desktop (and iOS when re-enabled)
- `compose.material3` (multiplatform), `compose.material3.adaptive` `1.4.0-alpha01`
- `compose.ui`, `compose.foundation`, `compose.runtime`, `components-resources`
- Material ripple, Material Kolor `5.0.1`, KMPalette `3.1.0`
- Liquid glass effect: `io.github.kyant0:backdrop` `2.0.1` + `shapes` `1.2.1`

## Architecture / state

- **Koin** `4.2.2` (BOM) for DI: `koin-core`, `koin-compose`, `koin-compose-viewmodel`, `koin-android`, `koin-androidx-compose`
- **androidx.lifecycle** `2.11.0`: `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose` (multiplatform variants)
- **Navigation Compose** `2.10.0` (`org.jetbrains.androidx.navigation:navigation-compose`)
- **Kotlinx Serialization JSON** `1.13.0`
- **Kotlinx Coroutines** `1.11.0` (Android + Swing dispatcher for desktop)
- **Kotlinx DateTime** `0.8.0`

## Data / persistence (frontend-facing)

- **DataStore Preferences** `1.3.0`
- **Paging 3** `3.5.3` (`paging-common`, `paging-compose`)
- **Room** `2.8.5` (runtime/compiler, used by data layer)
- **Okio** `3.18.2`, **OkHttp** `5.5.1`

## Media / playback UI

- **AndroidX Media3** `1.11.1`: exoplayer, ui, compose (`media3-ui-compose`), session, dash/hls/rtsp/smoothstreaming, datasource-okhttp, cast
- Custom `:media3` and `:media3Ui` / `:mediaJvmUi` modules (backend-owned, consumed by frontend)
- **Google Cast** `23.0.0` (`play-services-cast-framework`) + `androidx.mediarouter` `1.9.0`
- Car App `1.9.0-alpha03` (Android Auto)

## Image loading & visuals

- **Coil 3** `3.6.3` (`coil-compose`, `coil-network-okhttp`)
- **KMPalette** `3.1.0` (core + network extensions)
- **Haze** `2.1.0` (`haze`, `haze-blur`, `haze-blur-materials`) for blur effects
- **Lottie** (commented out in legacy build)

## Content rendering

- **Markdown**: `com.mikepenz:multiplatform-markdown-renderer-m3` `0.46.0`
- **AboutLibraries** `15.3.0` (core + compose-m3)
- **CMPC toast** `network.chaintech:cmptoast` `1.0.71`
- **ZXing** `3.5.4` (QR encode/decode for login sync)
- **CameraX** `1.7.0` (Android scanner)

## Networking / extraction (frontend-consumed)

- **Ktor** `3.6.2` (client core/cio/okhttp, websockets, content-negotiation, serialization)
- NewPipe extractor, BravePipe extractor, PipePipe extractor
- QuickJS `1.0.18` (challenge solving)
- KSoup `0.6.0`, Gemini client, Kotaml

## Crash reporting / monitoring

- **Sentry** Android `8.66.0` + Gradle plugin `6.27.0` (full builds only; FOSS uses empty stub)
- Sentry JVM `8.66.0` (desktop)

## Desktop-specific

- **Compose Desktop** `1.13.0-rc01` (current OS runtime)
- **Conveyor** `2.0` (`dev.hydraulic.conveyor`) for packaging
- **JNA** `5.19.1` (native window handling)
- **Nucleus** `2.5.18` (`composenativetray`, `nucleus.core-runtime`, notification-common) for system tray / single-instance
- **Swing dispatcher** `kotlinx-coroutines-swing`
- mpv native library staging (libmpv) per-arch for media playback
- JVM toolchain 21

## Android app-shell extras

- **WorkManager** `2.12.0` (library sync, RSS, backup workers)
- **Startup runtime** `1.2.0`
- **EasyPermissions** `3.0.0`
- **CustomActivityOnCrash** `2.4.0`
- **Glance** `1.2.0` (home-screen widgets: ListeningInsights, Playlists, Turntable)
- **androidx.webkit** `1.18.0` (login WebViews)
- **AppCompat** `1.8.0`, **Core KTX** `1.19.1`

## Build features / plugins used by frontend

- `kotlin-multiplatform`, `compose-multiplatform`, `android-kotlin-multiplatform-library` (for `:composeApp`)
- `android-application` (for `:androidApp`, `:vivoAndroidApp`)
- `compose-compiler`, `kotlin-serialization`, `kotlin-parcelize`, `ksp`
- `build-config` (BuildKonfig), `osdetector`, `packagedeps`
- `conveyor`, `compose-hotReload`
- `sentry-gradle`, `aboutlibraries` / `aboutlibraries-multiplatform`

## Gating (full vs FOSS)

The frontend was built in two variants controlled by `isFullBuild`:
- **Full**: real Cast, Last.fm scrobbler, Discord RPC, Crashlytics/Sentry, Gemini.
- **FOSS**: empty no-op stubs (`cast-empty`, `lastfm-empty`, `crashlytics-empty`) and Sentry disabled.

Keep this gating when rebuilding so FOSS builds stay free of proprietary SDKs.

## Notes for rebuild

- The shared module should remain a KMP **library** (`android.kotlin.multiplatform.library`) so `Res` resources generate; force `compose.resources { generateResClass = always }`.
- iOS targets are commented out; re-enable `iosArm64()` / `iosSimulatorArm64()` and a framework export when iOS support is wanted.
- Backend modules (`:common`, `:domain`, `:data`, `:ktorExt`, `:spotify`, `:lyricsService`, `:autoEqService`, `:aiService`, `:media3`, `:media3Ui`, `:mediaJvmUi`, `:cast`/`:cast-empty`, `:lastfm`/`:lastfm-empty`, `:crashlytics`/`:crashlytics-empty`, `:discord`) must stay as the data/domain layer the new frontend consumes.
- Version catalog lives at `gradle/libs.versions.toml`; reuse it rather than introducing new dependency management.
