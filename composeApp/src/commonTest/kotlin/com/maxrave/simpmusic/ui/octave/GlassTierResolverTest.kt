package com.maxrave.simpmusic.ui.octave

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GlassTierResolverTest {
    @Test
    fun android13AndUpGetsFullGlass() {
        assertEquals(
            GlassTier.FULL,
            GlassTierResolver.resolve(sdkInt = 33, batterySaver = false, reduceTransparency = false),
        )
    }

    @Test
    fun midRangeGetsBlurGlass() {
        assertEquals(
            GlassTier.BLUR,
            GlassTierResolver.resolve(sdkInt = 31, batterySaver = false, reduceTransparency = false),
        )
    }

    @Test
    fun belowSdk31GetsFlatGlass() {
        assertEquals(
            GlassTier.FLAT,
            GlassTierResolver.resolve(sdkInt = 30, batterySaver = false, reduceTransparency = false),
        )
    }

    @Test
    fun batterySaverAlwaysGetsFlatGlass() {
        assertEquals(
            GlassTier.FLAT,
            GlassTierResolver.resolve(sdkInt = 34, batterySaver = true, reduceTransparency = false),
        )
    }

    @Test
    fun reduceTransparencyAlwaysGetsFlatGlass() {
        assertEquals(
            GlassTier.FLAT,
            GlassTierResolver.resolve(sdkInt = 34, batterySaver = false, reduceTransparency = true),
        )
    }

    @Test
    fun highQualitySkipsTheFrameProbeAndTakesTheBestTier() {
        assertEquals(
            GlassTier.FULL,
            GlassTierResolver.resolve(34, batterySaver = false, reduceTransparency = false, quality = GlassQuality.HIGH),
        )
        assertEquals(
            GlassTier.BLUR,
            GlassTierResolver.resolve(31, batterySaver = false, reduceTransparency = false, quality = GlassQuality.HIGH),
        )
    }

    @Test
    fun balancedDropsRefractionButKeepsBlur() {
        assertEquals(
            GlassTier.BLUR,
            GlassTierResolver.resolve(34, batterySaver = false, reduceTransparency = false, quality = GlassQuality.BALANCED),
        )
    }

    @Test
    fun reducedIsAlwaysFlat() {
        assertEquals(
            GlassTier.FLAT,
            GlassTierResolver.resolve(34, batterySaver = false, reduceTransparency = false, quality = GlassQuality.REDUCED),
        )
    }

    @Test
    fun downgradeStepsDownAndStopsAtFlat() {
        assertEquals(GlassTier.BLUR, GlassTierResolver.downgrade(GlassTier.FULL))
        assertEquals(GlassTier.FLAT, GlassTierResolver.downgrade(GlassTier.BLUR))
        assertEquals(GlassTier.FLAT, GlassTierResolver.downgrade(GlassTier.FLAT))
    }

    @Test
    fun fullGlassNeedsARefractionCapableDevice() {
        assertTrue(GlassTier.FULL.usesLens)
        assertTrue(GlassTier.BLUR.usesBlur)
        assertTrue(!GlassTier.FLAT.usesBlur)
    }
}
