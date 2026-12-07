package com.maxrave.simpmusic.ui.octave

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** One card's depth values in the Spotlight stack (design spec §6.3). */
data class StackLayer(
    val scale: Float,
    val offsetAbove: Dp,
    val alpha: Float,
    val tiltDegrees: Float,
    val scrim: Float,
)

/**
 * Spotlight's card-stack geometry and gesture thresholds (§6.3, §6.4), as plain
 * numbers so the depth effect can be tested without a device.
 */
object SpotlightStackMath {
    /** Only four cards are composed; the rest of the feed is recycled. */
    const val COMPOSED_CARDS = 4

    /** Drag distance that counts as a full card: 90% of the card height. */
    const val DRAG_FRACTION = 0.9f

    /** Commit when the card is dragged past 25%. */
    const val COMMIT_PROGRESS = 0.25f

    /** Or when it is flung faster than this. */
    const val COMMIT_VELOCITY_PX_PER_S = 900f

    private const val scaleStep = 0.07f
    private const val offsetStep = 16f
    private const val alphaStep = 0.22f
    private const val tiltStep = 4f
    private const val scrimStep = 0.15f

    /** Depth values for layer [index]; 0 is the front card. */
    fun layer(index: Int): StackLayer {
        if (index < 0 || index >= COMPOSED_CARDS) {
            return StackLayer(scale = 0f, offsetAbove = 0.dp, alpha = 0f, tiltDegrees = 0f, scrim = 0f)
        }
        return StackLayer(
            scale = 1f - scaleStep * index,
            offsetAbove = (offsetStep * index).dp,
            alpha = 1f - alphaStep * index,
            tiltDegrees = tiltStep * index,
            scrim = scrimStep * index,
        )
    }

    /** 0 while the card sits still, 1 once it has travelled a full drag. */
    fun dragProgress(
        dragDistancePx: Float,
        cardHeightPx: Float,
    ): Float {
        if (cardHeightPx <= 0f) return 0f
        return (dragDistancePx / (cardHeightPx * DRAG_FRACTION)).coerceIn(0f, 1f)
    }

    /** True when the drag has gone far enough, or fast enough, to advance the stack. */
    fun shouldCommit(
        progress: Float,
        velocityPxPerSecond: Float,
    ): Boolean = progress > COMMIT_PROGRESS || velocityPxPerSecond > COMMIT_VELOCITY_PX_PER_S
}
