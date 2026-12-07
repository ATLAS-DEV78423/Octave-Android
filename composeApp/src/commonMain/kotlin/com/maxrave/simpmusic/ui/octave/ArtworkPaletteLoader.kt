package com.maxrave.simpmusic.ui.octave

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.kmpalette.palette.graphics.Palette
import com.kmpalette.rememberPaletteState
import com.maxrave.simpmusic.expect.ui.toImageBitmap
import com.maxrave.simpmusic.extension.getColorFromPalette
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Builds an immersive [OctavePalette] from [artworkUrl]. The cover's dominant tone
 * becomes the page background, so the liquid-glass controls sit on the artwork's
 * colour instead of a neutral grey. Null or unloadable artwork falls back to
 * [ArtworkPalette.neutral].
 */
@Composable
fun rememberArtworkPalette(artworkUrl: String?): OctavePalette {
    val url = artworkUrl?.takeIf { it.isNotBlank() }
    val paletteState = rememberPaletteState()
    var palette by remember { mutableStateOf(ArtworkPalette.neutral) }
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    var generatedFor by remember(url) { mutableStateOf<String?>(null) }

    AsyncImage(
        model =
            ImageRequest.Builder(LocalPlatformContext.current)
                .data(url)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build(),
        contentDescription = null,
        onSuccess = { bitmap = it.result.image.toImageBitmap() },
        modifier = Modifier.size(1.dp),
    )

    LaunchedEffect(bitmap, url) {
        val image = bitmap
        if (url == null) {
            palette = ArtworkPalette.neutral
            generatedFor = null
        } else if (image != null && generatedFor != url) {
            // Mark the target before generating so the palette collector accepts it.
            generatedFor = url
            paletteState.generate(image)
        }
    }

    LaunchedEffect(paletteState, url) {
        snapshotFlow { paletteState.palette }
            .distinctUntilChanged()
            .collectLatest { extracted ->
                palette =
                    when {
                        url == null -> ArtworkPalette.neutral
                        // Ignore the previous cover's palette while the new bitmap loads.
                        generatedFor != url -> ArtworkPalette.neutral
                        extracted == null -> ArtworkPalette.neutral
                        else -> ArtworkPalette.from(extracted)
                    }
            }
    }

    return palette
}

private fun ArtworkPalette.from(palette: Palette): OctavePalette {
    val vivid = palette.getColorFromPalette()
    val dominant = palette.getDominantColor(0).takeIf { it != 0 }?.let(::Color)
    val swatches =
        listOfNotNull(
            vivid.takeIf { it != Color.Black }?.let(::PaletteSwatch),
            dominant?.let(::PaletteSwatch),
        )
    return if (swatches.isEmpty()) neutral else buildImmersive(swatches, dominant)
}
