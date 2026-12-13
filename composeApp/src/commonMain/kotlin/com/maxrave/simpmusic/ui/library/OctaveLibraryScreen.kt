package com.maxrave.simpmusic.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.icon.Add
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Sort
import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.octave.OctaveArtwork
import com.maxrave.simpmusic.ui.octave.OctaveAccentPill
import com.maxrave.simpmusic.ui.octave.OctaveEmptyState
import com.maxrave.simpmusic.ui.octave.OctaveFilterPill
import com.maxrave.simpmusic.ui.octave.OctaveGlassIconButton
import com.maxrave.simpmusic.ui.octave.OctaveLargeTitle
import com.maxrave.simpmusic.ui.octave.OctavePlayButton
import com.maxrave.simpmusic.ui.octave.OctaveRow
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme

/**
 * Library (design spec §9): large title, create/sort, filter chips, and the
 * filtered content as a 2-column card grid or track rows. Every filter has its
 * own empty state; sorting is A–Z / Z–A.
 */
@Composable
fun OctaveLibraryScreen(
    data: LibraryData,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onOpenCard: (MediaCard) -> Unit,
    onPlayTrack: (MediaTrack) -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    error: Boolean = false,
    onRetry: (() -> Unit)? = null,
    onCreatePlaylist: (() -> Unit)? = null,
    onShuffleOffline: (() -> Unit)? = null,
    bottomPadding: Dp = 0.dp,
) {
    val colors = OctaveTheme.colors
    var filterName by rememberSaveable { mutableStateOf(LibraryFilter.PLAYLISTS.name) }
    var descending by rememberSaveable { mutableStateOf(false) }
    val filter = LibraryFilter.valueOf(filterName)
    val content = data.content(filter).sortedAlphabetically(descending)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = OctaveSpacing.xl + bottomPadding),
    ) {
        item {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            start = OctaveSpacing.screenMargin,
                            end = OctaveSpacing.screenMargin,
                            top = OctaveSpacing.md,
                        ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OctaveLargeTitle(text = "Library", modifier = Modifier.weight(1f))
                if (onCreatePlaylist != null) {
                    OctaveGlassIconButton(
                        icon = SimpIcons.Add,
                        contentDescription = "New playlist",
                        backdrop = backdrop,
                        tier = tier,
                        onClick = onCreatePlaylist,
                        size = 44.dp,
                    )
                    Spacer(Modifier.width(OctaveSpacing.xs))
                }
                OctaveGlassIconButton(
                    icon = SimpIcons.Sort,
                    contentDescription = if (descending) "Sort Z to A" else "Sort A to Z",
                    backdrop = backdrop,
                    tier = tier,
                    onClick = { descending = !descending },
                    size = 44.dp,
                )
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = OctaveSpacing.screenMargin, vertical = OctaveSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.xs),
            ) {
                items(LibraryFilter.entries) { entry ->
                    OctaveFilterPill(
                        text = entry.label,
                        selected = entry == filter,
                        onClick = { filterName = entry.name },
                    )
                }
            }
        }

        // Offline's one primary action: shuffle everything available without a network
        // (downloads and local files together) into a single truly random queue.
        if (filter == LibraryFilter.OFFLINE && !content.isEmpty && onShuffleOffline != null) {
            item {
                Box(Modifier.padding(horizontal = OctaveSpacing.screenMargin, vertical = OctaveSpacing.xs)) {
                    OctavePlayButton(
                        text = "Shuffle",
                        onClick = onShuffleOffline,
                        icon = SimpIcons.Shuffle,
                    )
                }
            }
        }

        when {
            error ->
                item {
                    OctaveEmptyState(
                        title = "Couldn't load your library",
                        message = "Try again in a moment.",
                        action = onRetry?.let { retry -> { OctaveAccentPill(text = "Try again", onClick = retry) } },
                    )
                }

            loading && content.isEmpty ->
                item {
                    Box(
                        Modifier
                            .padding(OctaveSpacing.screenMargin)
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(OctaveShapes.card)
                            .background(colors.onBackground.copy(alpha = 0.06f)),
                    )
                }

            content.isEmpty ->
                item {
                    OctaveEmptyState(
                        title = "No ${filter.label.lowercase()} yet",
                        message =
                            when (filter) {
                                LibraryFilter.DOWNLOADED -> "Download a song and it shows up here."
                                LibraryFilter.OFFLINE -> "Download a song or add a local folder and it shows up here."
                                LibraryFilter.SONGS -> "Songs you save appear here."
                                else -> "Anything you save appears here."
                            },
                    )
                }

            content is LibraryContent.Cards ->
                itemsIndexed(content.items.chunked(2)) { _, pair ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = OctaveSpacing.screenMargin,
                                    vertical = OctaveSpacing.xs,
                                ),
                        horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.md),
                    ) {
                        pair.forEach { card ->
                            CardTile(
                                card = card,
                                onClick = { onOpenCard(card) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

            content is LibraryContent.Tracks ->
                items(content.items, key = { it.id }) { track ->
                    OctaveRow(
                        title = track.title,
                        subtitle =
                            when {
                                track.explicit -> "${track.subtitle.orEmpty()}  E".trim()
                                else -> track.subtitle
                            },
                        coverUrl = track.artworkUrl,
                        onClick = { onPlayTrack(track) },
                        modifier = Modifier.padding(horizontal = OctaveSpacing.screenMargin),
                        trailing = {
                            if (track.timeLabel.isNotEmpty()) {
                                Text(
                                    text = track.timeLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onBackgroundSecondary,
                                    modifier = Modifier.padding(end = OctaveSpacing.xs),
                                )
                            }
                        },
                    )
                }
        }
    }
}

@Composable
private fun CardTile(
    card: MediaCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OctaveTheme.colors
    Column(modifier = modifier.clickable(onClick = onClick)) {
        OctaveArtwork(
            model = card.artworkUrl,
            contentDescription = card.title,
            shape = RoundedCornerShape(OctaveSpacing.sm),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )
        Spacer(Modifier.height(OctaveSpacing.xs))
        Text(
            text = card.title,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (card.subtitle != null) {
            Text(
                text = card.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onBackgroundSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
