package com.maxrave.simpmusic.ui.octave

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** Covers the colour pipeline in the design spec §2.1: seed choice, rejection, contrast. */
class ArtworkPaletteTest {
    private val white = Color.White
    private val black = Color.Black
    private val gray = Color(0xFF8A8A8A)
    private val vivid = Color(0xFF1E88E5)
    private val anotherVivid = Color(0xFFE53935)

    @Test
    fun picksTheVividSwatchOverAWhiteSwatch() {
        val seed =
            ArtworkPalette.pickSeed(
                listOf(
                    PaletteSwatch(white, population = 0.9),
                    PaletteSwatch(vivid, population = 0.1),
                ),
            )
        assertEquals(vivid, seed)
    }

    @Test
    fun picksTheVividSwatchOverABlackSwatch() {
        val seed =
            ArtworkPalette.pickSeed(
                listOf(
                    PaletteSwatch(black, population = 0.95),
                    PaletteSwatch(vivid, population = 0.05),
                ),
            )
        assertEquals(vivid, seed)
    }

    @Test
    fun prefersChromaOverRawPopulation() {
        val dull = Color(0xFF6D6A63)
        val seed =
            ArtworkPalette.pickSeed(
                listOf(
                    PaletteSwatch(dull, population = 0.8),
                    PaletteSwatch(anotherVivid, population = 0.2),
                ),
            )
        assertEquals(anotherVivid, seed)
    }

    @Test
    fun fallsBackWhenEverySwatchIsGrayscale() {
        val seed = ArtworkPalette.pickSeed(listOf(PaletteSwatch(gray), PaletteSwatch(white)), fallback = null)
        assertEquals(ArtworkPalette.NEUTRAL_SEED, seed)
    }

    @Test
    fun fallsBackWhenThereAreNoSwatches() {
        assertEquals(ArtworkPalette.NEUTRAL_SEED, ArtworkPalette.pickSeed(emptyList()))
    }

    @Test
    fun emptySwatchesProduceTheNeutralPalette() {
        assertTrue(ArtworkPalette.build(emptyList()).isNeutral)
    }

    @Test
    fun buildsAGradientFromTheSeed() {
        val palette = ArtworkPalette.build(listOf(PaletteSwatch(vivid)))
        assertEquals(vivid, palette.seed)
        assertTrue(!palette.isNeutral)
        assertTrue(palette.backgroundTop.luminance() < 0.25f, "background must stay dark")
        assertTrue(palette.backgroundBottom.luminance() < 0.25f)
        assertTrue(palette.accent.luminance() > 0.35f, "accent must read as a bright tone")
        assertTrue(palette.glassTint.alpha in 0.14f..0.22f, "glass tint alpha is 14–22%")
    }

    @Test
    fun textAlwaysClearsFourAndAHalfToOne() {
        val backgrounds =
            listOf(
                white,
                black,
                gray,
                Color(0xFF1A1A1A),
                Color(0xFFFFFFF0),
                Color(0xFF3355AA),
                Color(0xFFCC3333),
                Color(0xFF33CC66),
            )
        backgrounds.forEach { background ->
            val text = ArtworkPalette.readableText(background, ArtworkPalette.NEAR_WHITE)
            val ratio = ArtworkPalette.contrastRatio(text, background)
            assertTrue(ratio >= 4.5f, "text on $background had contrast $ratio")
        }
    }

    @Test
    fun readableTextKeepsAnAlreadyGoodColour() {
        // Near-white on a near-black background is already far above the floor.
        assertEquals(ArtworkPalette.NEAR_WHITE, ArtworkPalette.readableText(Color(0xFF101010), ArtworkPalette.NEAR_WHITE))
    }

    @Test
    fun readableTextTurnsBlackOnAWhiteBackground() {
        val text = ArtworkPalette.readableText(white, ArtworkPalette.NEAR_WHITE)
        assertTrue(text.luminance() < 0.2f, "text should darken on a light background")
    }

    @Test
    fun contrastRatioMatchesTheStandardFormula() {
        val ratio = ArtworkPalette.contrastRatio(white, black)
        assertTrue(abs(ratio - 21f) < 0.01f, "white on black is 21:1, was $ratio")
        assertEquals(1f, ArtworkPalette.contrastRatio(gray, gray), 0.001f)
    }

    @Test
    fun distinctSeedsProduceDistinctGradients() {
        val blue = ArtworkPalette.build(listOf(PaletteSwatch(vivid)))
        val red = ArtworkPalette.build(listOf(PaletteSwatch(anotherVivid)))
        assertNotEquals(blue.backgroundTop, red.backgroundTop)
    }

    @Test
    fun lightBuildStaysLightWithADarkEnoughAccent() {
        val palette = ArtworkPalette.build(listOf(PaletteSwatch(vivid)), isDark = false)
        assertTrue(palette.backgroundTop.luminance() > 0.7f, "light backgroundTop must stay light, was ${palette.backgroundTop.luminance()}")
        assertTrue(palette.backgroundBottom.luminance() > 0.7f, "light backgroundBottom must stay light")
        assertTrue(palette.accent.luminance() < 0.45f, "accent must read on a light background")
        assertTrue(palette.glassTint.alpha in 0.14f..0.22f, "glass tint alpha is 14–22%")
    }

    @Test
    fun lightImmersiveLightensTheDominantInsteadOfDarkeningIt() {
        val palette = ArtworkPalette.buildImmersive(listOf(PaletteSwatch(vivid)), dominant = vivid, isDark = false)
        assertTrue(palette.backgroundTop.luminance() > vivid.luminance(), "immersive light background must be lighter than the cover")
    }

    @Test
    fun lightNeutralIsLightAndNeutralForFollowsTheMode() {
        assertTrue(ArtworkPalette.neutralLight.backgroundTop.luminance() > 0.7f)
        assertTrue(ArtworkPalette.neutralLight.isNeutral)
        assertEquals(ArtworkPalette.neutral, ArtworkPalette.neutralFor(isDark = true))
        assertEquals(ArtworkPalette.neutralLight, ArtworkPalette.neutralFor(isDark = false))
        assertTrue(ArtworkPalette.build(emptyList(), isDark = false).isNeutral)
        assertTrue(ArtworkPalette.build(emptyList(), isDark = false).backgroundTop.luminance() > 0.7f)
    }

    @Test
    fun lightOctaveTextClearsContrastOnLightBackgrounds() {
        val palette = ArtworkPalette.build(listOf(PaletteSwatch(vivid)), isDark = false)
        val colors = octaveColors(palette, isDark = false)
        assertTrue(ArtworkPalette.contrastRatio(colors.onBackground, palette.backgroundTop) >= 4.5f, "text on backgroundTop")
        assertTrue(ArtworkPalette.contrastRatio(colors.onBackground, palette.backgroundBottom) >= 4.5f, "text on backgroundBottom")
        assertTrue(ArtworkPalette.contrastRatio(colors.onAccent, palette.accent) >= 4.5f, "text on accent")

        val neutralColors = octaveColors(ArtworkPalette.neutralLight, isDark = false)
        assertTrue(ArtworkPalette.contrastRatio(neutralColors.onBackground, ArtworkPalette.neutralLight.backgroundTop) >= 4.5f)
        assertTrue(ArtworkPalette.contrastRatio(neutralColors.onAccent, ArtworkPalette.neutralLight.accent) >= 4.5f)
    }
}
