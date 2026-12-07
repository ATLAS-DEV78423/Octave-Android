package com.maxrave.simpmusic.ui.octave

/** The three glass quality tiers from design spec §3.2. */
enum class GlassTier {
    /** Tier A: blur plus lens refraction (API 33+). */
    FULL,

    /** Tier B: blur, tint and rim, no refraction (API 31+). */
    BLUR,

    /** Tier C: flat translucent tint plus rim and shadow. */
    FLAT,
    ;

    val usesBlur: Boolean get() = this != FLAT

    val usesLens: Boolean get() = this == FULL
}

/** The Settings choice that overrides automatic tier selection. */
enum class GlassQuality {
    AUTO,
    HIGH,
    BALANCED,
    REDUCED,
}

/**
 * Chooses the glass tier at launch and downgrades it live when frames drop
 * (design spec §3.2).
 */
object GlassTierResolver {
    /** API 33 gained the runtime shaders Tier A needs. */
    const val LENS_MIN_SDK = 33

    /** API 31 gained `RenderEffect`, which backs Tier B's blur. */
    const val BLUR_MIN_SDK = 31

    fun resolve(
        sdkInt: Int,
        batterySaver: Boolean = false,
        reduceTransparency: Boolean = false,
        quality: GlassQuality = GlassQuality.AUTO,
    ): GlassTier {
        // Accessibility turns blur off whatever the device or setting says.
        if (reduceTransparency) return GlassTier.FLAT
        return when (quality) {
            GlassQuality.REDUCED -> GlassTier.FLAT
            GlassQuality.BALANCED -> if (sdkInt >= BLUR_MIN_SDK) GlassTier.BLUR else GlassTier.FLAT
            GlassQuality.HIGH ->
                when {
                    sdkInt >= LENS_MIN_SDK -> GlassTier.FULL
                    sdkInt >= BLUR_MIN_SDK -> GlassTier.BLUR
                    else -> GlassTier.FLAT
                }

            GlassQuality.AUTO ->
                when {
                    batterySaver -> GlassTier.FLAT
                    sdkInt >= LENS_MIN_SDK -> GlassTier.FULL
                    sdkInt >= BLUR_MIN_SDK -> GlassTier.BLUR
                    else -> GlassTier.FLAT
                }
        }
    }

    /** One step cheaper, used by the frame-time monitor. FLAT has nowhere to go. */
    fun downgrade(tier: GlassTier): GlassTier =
        when (tier) {
            GlassTier.FULL -> GlassTier.BLUR
            else -> GlassTier.FLAT
        }
}
