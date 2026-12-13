package com.maxrave.simpmusic.ui.octave

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp

/** One colour KMPalette gave us for a cover, with how much of the image it covers. */
data class PaletteSwatch(
    val color: Color,
    val population: Double = 1.0,
)

/** Everything the Octave UI needs from one cover's colours. */
data class OctavePalette(
    val seed: Color,
    val secondary: Color,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val glassTint: Color,
    val accent: Color,
    val isNeutral: Boolean = false,
)

/**
 * The colour pipeline from design spec §2.1, kept as plain functions so it can be
 * tested without Compose or a device: choose a seed, reject bad swatches, build the
 * dark background/tint/accent tones, and guarantee text contrast.
 */
object ArtworkPalette {
    const val MIN_CONTRAST = 4.5f

    /** Neutral brand seed used when a cover has nothing usable to tint from. */
    val NEUTRAL_SEED = Color(0xFF6E6E73)

    /** Primary text on the dark background. */
    val NEAR_WHITE = Color(0xFFF5F5F7)

    val neutral =
        OctavePalette(
            seed = NEUTRAL_SEED,
            secondary = NEUTRAL_SEED,
            backgroundTop = Color(0xFF141416),
            backgroundBottom = Color(0xFF0A0A0B),
            glassTint = Color(0xFF6E6E73).copy(alpha = 0.18f),
            accent = Color(0xFFD6D6DA),
            isNeutral = true,
        )

    /** The light-mode neutral: same seed, light grounds, an accent that reads on them. */
    val neutralLight =
        OctavePalette(
            seed = NEUTRAL_SEED,
            secondary = NEUTRAL_SEED,
            backgroundTop = NEAR_WHITE,
            backgroundBottom = Color(0xFFE8E8EB),
            glassTint = NEUTRAL_SEED.copy(alpha = 0.18f),
            accent = lerp(NEUTRAL_SEED, Color.Black, 0.35f),
            isNeutral = true,
        )

    fun neutralFor(isDark: Boolean): OctavePalette = if (isDark) neutral else neutralLight

    private const val MIN_CHROMA = 0.10f
    private const val VIVID_CHROMA = 0.28f
    private const val MUTED_CHROMA = 0.08f
    private const val DARK_VIBRANT_CHROMA = 0.22f
    private const val DARK_VIBRANT_LUMA = 0.35f

    /**
     * Picks the swatch that best represents the cover: vivid tones beat muted ones,
     * population breaks ties, and near-white/near-black/greyscale swatches never win.
     */
    fun pickSeed(
        swatches: List<PaletteSwatch>,
        fallback: Color? = NEUTRAL_SEED,
    ): Color {
        val usable = swatches.filter { isUsable(it.color) }
        val tier =
            usable.filter { chroma(it.color) >= VIVID_CHROMA }
                .ifEmpty { usable.filter { chroma(it.color) >= DARK_VIBRANT_CHROMA && it.color.luminance() < DARK_VIBRANT_LUMA } }
                .ifEmpty { usable.filter { chroma(it.color) >= MUTED_CHROMA } }
                .ifEmpty { return fallback ?: NEUTRAL_SEED }
        return tier.maxByOrNull(::score).let { it?.color ?: fallback ?: NEUTRAL_SEED }
    }

    /** Builds the whole palette for one cover. */
    fun build(
        swatches: List<PaletteSwatch>,
        fallback: Color = NEUTRAL_SEED,
        isDark: Boolean = true,
    ): OctavePalette {
        val seed = pickSeed(swatches, fallback)
        if (seed == NEUTRAL_SEED) {
            return neutralFor(isDark)
        }
        val secondary = pickSeed(swatches.filter { it.color != seed }, fallback = seed)
        return if (isDark) {
            OctavePalette(
                seed = seed,
                secondary = secondary,
                // Background gradient: seed at tone 8–14, softened with the second swatch.
                backgroundTop = lerp(seed, Color.Black, 0.88f),
                backgroundBottom = lerp(secondary, Color.Black, 0.93f),
                // Glass tint: seed at tone 30–40, at 14–22% alpha.
                glassTint = lerp(seed, Color.Black, 0.62f).copy(alpha = 0.18f),
                // Accent: tone 70–80, bright enough for a filled Play pill.
                accent = lerp(seed, Color.White, 0.55f),
                isNeutral = false,
            )
        } else {
            OctavePalette(
                seed = seed,
                secondary = secondary,
                // Light mirror of the dark tones: seed at tone 90+, accent darkened to read on it.
                backgroundTop = lerp(seed, Color.White, 0.88f),
                backgroundBottom = lerp(secondary, Color.White, 0.93f),
                glassTint = lerp(seed, Color.White, 0.62f).copy(alpha = 0.18f),
                accent = lerp(seed, Color.Black, 0.30f),
                isNeutral = false,
            )
        }
    }

    /**
     * Apple-Music-style immersive background: the cover's dominant tone, darkened
     * only enough to keep white text readable. Much more visible than the subtle
     * [build] gradient, for pages whose glass should refract the artwork colour.
     */
    fun buildImmersive(
        swatches: List<PaletteSwatch>,
        dominant: Color? = null,
        isDark: Boolean = true,
    ): OctavePalette {
        val seed = pickSeed(swatches)
        if (seed == NEUTRAL_SEED) return neutralFor(isDark)
        val base = dominant?.takeIf { isUsable(it) } ?: seed
        val secondary = pickSeed(swatches.filter { it.color != seed }, fallback = seed)
        val luminance = 0.299f * base.red + 0.587f * base.green + 0.114f * base.blue
        // Darkened only this much: the previous 0.35 + 0.45*luma gradient read as plain
        // black-green on colourful covers, so the page looked unthemed. readableText()
        // re-picks the text colour against whatever this produces, so contrast holds.
        // Light mode mirrors it towards white instead of black.
        val shift = 0.22f + 0.38f * luminance
        val towards = if (isDark) Color.Black else Color.White
        return OctavePalette(
            seed = seed,
            secondary = secondary,
            backgroundTop = lerp(base, towards, shift),
            backgroundBottom = lerp(secondary, towards, (shift + 0.18f).coerceAtMost(0.92f)),
            glassTint = lerp(base, towards, 0.45f).copy(alpha = 0.28f),
            accent = if (isDark) lerp(seed, Color.White, 0.35f) else lerp(seed, Color.Black, 0.25f),
            isNeutral = false,
        )
    }

    /** WCAG contrast ratio, 1:1 (same colour) to 21:1 (black on white). */
    fun contrastRatio(
        first: Color,
        second: Color,
    ): Float {
        val a = first.luminance()
        val b = second.luminance()
        val lighter = maxOf(a, b)
        val darker = minOf(a, b)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    /**
     * Returns [preferred] if it already reads on [background]; otherwise moves it
     * towards white (dark backgrounds) or black (light ones) until it clears the floor.
     */
    fun readableText(
        background: Color,
        preferred: Color,
        minRatio: Float = MIN_CONTRAST,
    ): Color {
        if (contrastRatio(preferred, background) >= minRatio) {
            return preferred
        }
        // Mid-tone backgrounds can clear the floor with either extreme; pick the one that can.
        val target =
            if (contrastRatio(Color.White, background) >= contrastRatio(Color.Black, background)) {
                Color.White
            } else {
                Color.Black
            }
        var step = 0.08f
        while (step <= 1f) {
            val candidate = lerp(preferred, target, step)
            if (contrastRatio(candidate, background) >= minRatio) {
                return candidate
            }
            step += 0.08f
        }
        return target
    }

    private fun score(swatch: PaletteSwatch): Double = swatch.population * (0.35 + chroma(swatch.color) * 0.65)

    private fun chroma(color: Color): Float {
        val max = maxOf(color.red, color.green, color.blue)
        val min = minOf(color.red, color.green, color.blue)
        return max - min
    }

    private fun isUsable(color: Color): Boolean {
        val luma = color.luminance()
        return chroma(color) >= MIN_CHROMA && luma > 0.03f && luma < 0.97f
    }
}
