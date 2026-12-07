package com.maxrave.simpmusic.ui.octave

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SpotlightStackMathTest {
    @Test
    fun frontCardSitsFlatAndOpaque() {
        val front = SpotlightStackMath.layer(0)
        assertEquals(1f, front.scale)
        assertEquals(0f, front.offsetAbove.value)
        assertEquals(1f, front.alpha)
        assertEquals(0f, front.tiltDegrees)
        assertEquals(0f, front.scrim)
    }

    @Test
    fun eachCardBehindShrinksFadesAndLifts() {
        val layers = (0 until SpotlightStackMath.COMPOSED_CARDS).map(SpotlightStackMath::layer)
        layers.zipWithNext { front, back ->
            assertTrue(back.scale < front.scale, "scale must shrink going back")
            assertTrue(back.alpha < front.alpha, "alpha must drop going back")
            assertTrue(back.offsetAbove > front.offsetAbove, "cards behind sit higher")
            assertTrue(back.tiltDegrees > front.tiltDegrees, "cards behind tilt further")
            assertTrue(back.scrim > front.scrim, "cards behind darken more")
        }
    }

    @Test
    fun thirdLayerMatchesTheSpecNumbers() {
        val layer = SpotlightStackMath.layer(2)
        assertEquals(0.86f, layer.scale, 0.001f)
        assertEquals(32.dp, layer.offsetAbove)
        assertEquals(0.56f, layer.alpha, 0.001f)
        assertEquals(8f, layer.tiltDegrees, 0.001f)
        assertEquals(0.30f, layer.scrim, 0.001f)
    }

    @Test
    fun onlyFourCardsAreComposed() {
        val overComposed = SpotlightStackMath.layer(SpotlightStackMath.COMPOSED_CARDS)
        assertEquals(0f, overComposed.alpha)
        assertEquals(0f, overComposed.scale)
    }

    @Test
    fun dragProgressIsMeasuredAgainstNinetyPercentOfTheCard() {
        assertEquals(0f, SpotlightStackMath.dragProgress(0f, cardHeightPx = 1000f))
        assertEquals(1f, SpotlightStackMath.dragProgress(900f, cardHeightPx = 1000f))
        assertEquals(1f, SpotlightStackMath.dragProgress(2000f, cardHeightPx = 1000f))
        assertEquals(0.5f, SpotlightStackMath.dragProgress(450f, cardHeightPx = 1000f), 0.001f)
    }

    @Test
    fun aShortDragBelowTheThresholdCancels() {
        assertFalse(SpotlightStackMath.shouldCommit(progress = 0.2f, velocityPxPerSecond = 200f))
    }

    @Test
    fun aLongDragCommits() {
        assertTrue(SpotlightStackMath.shouldCommit(progress = 0.31f, velocityPxPerSecond = 0f))
    }

    @Test
    fun aFastFlingCommitsEvenWithLittleProgress() {
        assertTrue(SpotlightStackMath.shouldCommit(progress = 0.1f, velocityPxPerSecond = 901f))
    }
}
