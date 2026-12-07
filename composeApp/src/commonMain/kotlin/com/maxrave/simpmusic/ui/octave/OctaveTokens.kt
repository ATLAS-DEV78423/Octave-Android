package com.maxrave.simpmusic.ui.octave

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.dp

/**
 * Octave spacing scale (design spec §2.2): 4, 8, 12, 16, 24, 32.
 * Screen side margin is 16dp, 20dp on Spotlight.
 */
object OctaveSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp

    val screenMargin = 16.dp
    val spotlightMargin = 20.dp
}

/** Corner radii from design spec §2.2. */
object OctaveRadius {
    val thumbnail = 10.dp
    val row = 12.dp
    val card = 28.dp
    val sheet = 32.dp
}

/** Fixed sizes shared by the dock, mini player and Now Playing. */
object OctaveSize {
    val dockHeight = 64.dp
    val dockInset = 16.dp
    val dockLift = 12.dp
    /** The circular glass lens behind the selected dock tab. */
    val dockLens = 40.dp
    val miniPlayerHeight = 52.dp
    val miniPlayerLift = 8.dp
    val miniPlayerArtwork = 40.dp
    val searchCircle = 64.dp
    val playButton = 52.dp
    val nowPlayingButton = 72.dp
    val cover = 280.dp
    val trackRow = 64.dp
    val touchTarget = 48.dp
}

/**
 * The blur radius every liquid-glass surface draws with — dock, chips, mini player,
 * Now Playing buttons, sheets. Glass elements differ in shape and tint, never in how
 * much they blur what is behind them, so two of them side by side read as one
 * material. Set here rather than per call site, which is how the dock and the
 * sheets drifted apart before.
 */
val OctaveGlassBlur = 16.dp

/**
 * Motion tokens (design spec §2.3 and §12). Durations in milliseconds; every
 * transform animates on a graphics layer, never a per-frame blur radius.
 */
object OctaveMotion {
    const val pressMs = 110
    const val quickMs = 200
    const val standardMs = 300
    const val emphasizedMs = 450
    const val colorCrossfadeMs = 500
    const val paletteCrossfadeMs = 300
    const val searchMorphMs = 400
    const val trackChangeMs = 300
    const val paletteDebounceMs = 250
    const val pressScale = 0.97f

    val enterEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val exitEasing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    val snappy: SpringSpec<Float> = spring(dampingRatio = 0.75f, stiffness = 500f)
    val smooth: SpringSpec<Float> = spring(dampingRatio = 0.85f, stiffness = 300f)
    val bouncy: SpringSpec<Float> = spring(dampingRatio = 0.65f, stiffness = 400f)
}
