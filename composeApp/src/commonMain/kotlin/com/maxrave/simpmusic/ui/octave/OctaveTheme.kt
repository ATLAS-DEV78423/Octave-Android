package com.maxrave.simpmusic.ui.octave

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.luminance
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme
import com.maxrave.simpmusic.ui.theme.fontFamily

/**
 * Octave's theme: the Material scheme generated from the current artwork's seed,
 * plus the Octave colours, type ramp and shapes.
 *
 * Everything inside reads surfaces from `MaterialTheme.colorScheme` and the extra
 * tokens from `OctaveTheme.colors`. Dark first, per design spec §1.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OctaveTheme(
    palette: OctavePalette = ArtworkPalette.neutral,
    isDark: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        rememberDynamicColorScheme(
            seedColor = palette.seed,
            isDark = isDark,
            style = PaletteStyle.TonalSpot,
        )
    val colors = remember(palette, isDark) { octaveColors(palette, isDark) }
    val typography = octaveTypography(fontFamily())
    CompositionLocalProvider(LocalOctaveColors provides colors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}

/**
 * Whether the surrounding app theme resolved dark, read from its background the same way
 * `App.kt` picks the desktop window colour. Call this before entering [OctaveTheme]: inside
 * it, MaterialTheme is Octave's own scheme, not the app's.
 */
@Composable
fun isDarkAppTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Accessors so call sites never reach for the composition locals by name. */
object OctaveTheme {
    val colors: OctaveColors
        @Composable
        get() = LocalOctaveColors.current
}
