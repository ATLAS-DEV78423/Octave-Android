package com.maxrave.simpmusic.ui.octave

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop

/**
 * One glass surface (design spec §3.1), rendered at whichever tier the device
 * earned: blur plus refraction, blur only, or a flat translucent tint.
 *
 * Kept deliberately to one surface and one composition: at most two glass layers
 * are ever stacked, and the dock and mini player share the app's single backdrop.
 */
@Composable
fun OctaveGlass(
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    modifier: Modifier = Modifier,
    shape: Shape = OctaveShapes.largeCard,
    tint: Color = OctaveTheme.colors.glassTint,
    pressed: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = OctaveTheme.colors
    val scale by animateFloatAsState(
        targetValue = if (pressed) OctaveMotion.pressScale else 1f,
        animationSpec = OctaveMotion.snappy,
        label = "octaveGlassPress",
    )
    val surface =
        when (tier) {
            GlassTier.FULL, GlassTier.BLUR ->
                modifier.drawBackdrop(
                    backdrop = backdrop,
                    effects = {
                        vibrancy()
                        colorControls(brightness = 0.05f, contrast = 1f, saturation = 1.5f)
                        // One radius on every surface: the tier only decides
                        // whether the lens is drawn, never how soft the glass is.
                        blur(OctaveGlassBlur.toPx())
                        if (tier.usesLens) {
                            lens(24f.dp.toPx(), size.minDimension / 2f, true)
                        }
                    },
                    shape = { shape },
                    onDrawSurface = { drawRect(tint) },
                )

            GlassTier.FLAT ->
                modifier
                    .background(colors.glassFlat, shape)
                    .border(1f.dp, colors.rim.copy(alpha = 0.18f), shape)
        }
    Box(
        modifier = surface.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        content = content,
    )
}

/** Square cover thumbnail at the Octave radius, with the shadow every cover carries. */
val OctaveCoverShape = RoundedCornerShape(OctaveRadius.thumbnail)
