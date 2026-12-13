package com.maxrave.simpmusic.ui.octave

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * The Octave colours derived from one artwork palette (design spec §2.1).
 * Read them with `OctaveTheme.colors` rather than threading a palette down.
 */
@Immutable
data class OctaveColors(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val glassTint: Color,
    /** Solid tint for the flat glass tier (API < 31, battery saver, reduce transparency). */
    val glassFlat: Color,
    val accent: Color,
    val onAccent: Color,
    val onBackground: Color,
    val onBackgroundSecondary: Color,
    val scrim: Color,
    val rim: Color,
    val shadow: Color,
    val isNeutral: Boolean,
)

/** Builds readable Octave colours from a palette; every text pair clears 4.5:1. */
fun octaveColors(
    palette: OctavePalette,
    isDark: Boolean = true,
): OctaveColors {
    val text =
        ArtworkPalette.readableText(
            palette.backgroundTop,
            if (isDark) ArtworkPalette.NEAR_WHITE else Color(0xFF1C1C1E),
        )
    val onAccent =
        ArtworkPalette.readableText(
            palette.accent,
            if (isDark) Color.Black else ArtworkPalette.NEAR_WHITE,
        )
    return OctaveColors(
        backgroundTop = palette.backgroundTop,
        backgroundBottom = palette.backgroundBottom,
        glassTint = palette.glassTint,
        glassFlat = lerp(palette.backgroundBottom, palette.seed, 0.10f).copy(alpha = 0.92f),
        accent = palette.accent,
        onAccent = onAccent,
        onBackground = text,
        onBackgroundSecondary = text.copy(alpha = 0.70f),
        scrim = Color.Black.copy(alpha = 0.18f),
        rim = (if (isDark) Color.White else Color.Black).copy(alpha = if (isDark) 0.55f else 0.12f),
        shadow = Color.Black.copy(alpha = 0.18f),
        isNeutral = palette.isNeutral,
    )
}

val LocalOctaveColors = staticCompositionLocalOf { octaveColors(ArtworkPalette.neutral) }
