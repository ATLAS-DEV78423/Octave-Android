package com.maxrave.simpmusic.ui.genre

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.octave.OctaveArtwork
import com.maxrave.simpmusic.ui.octave.OctaveCardShelf
import com.maxrave.simpmusic.ui.octave.OctaveEmptyState
import com.maxrave.simpmusic.ui.octave.OctaveGlassIconButton
import com.maxrave.simpmusic.ui.octave.OctaveLargeTitle
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme

/**
 * Genre page (design spec §8.1): hero, then the shelves YouTube returned for this
 * mood/genre, titled as localised there. Opened from the genre grid on Search.
 */
@Composable
fun OctaveGenreScreen(
    title: String,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onBack: () -> Unit,
    onOpenCard: (MediaCard) -> Unit,
    modifier: Modifier = Modifier,
    artworkUrl: String? = null,
    description: String? = null,
    sections: List<GenreSection> = emptyList(),
    loading: Boolean = false,
    bottomPadding: Dp = 0.dp,
) {
    val colors = OctaveTheme.colors
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = OctaveSpacing.xl + bottomPadding),
    ) {
        item {
            Box(Modifier.fillMaxWidth().height(220.dp)) {
                if (artworkUrl != null) {
                    OctaveArtwork(
                        model = artworkUrl,
                        contentDescription = title,
                        shape = OctaveShapes.flat,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(Modifier.fillMaxSize().background(colors.glassTint))
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, colors.backgroundBottom.copy(alpha = 0.9f)),
                            ),
                        ),
                )
                Row(
                    modifier = Modifier.align(Alignment.TopStart).padding(OctaveSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OctaveGlassIconButton(
                        icon = SimpIcons.ArrowBackIosNew,
                        contentDescription = "Back",
                        backdrop = backdrop,
                        tier = tier,
                        onClick = onBack,
                        size = 40.dp,
                    )
                }
                androidx.compose.foundation.layout.Column(
                    Modifier.align(Alignment.BottomStart).padding(OctaveSpacing.screenMargin),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                    )
                    if (description != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 2,
                        )
                    }
                }
            }
        }

        if (sections.isEmpty()) {
            item {
                OctaveEmptyState(
                    title = if (loading) "Loading $title" else "Nothing in $title yet",
                    message = if (loading) "Fetching this genre." else "This genre fills in when the feed loads.",
                )
            }
        }
        sections.forEach { section ->
            item { OctaveCardShelf(title = section.title, cards = section.cards, onOpen = onOpenCard) }
        }
    }
}
