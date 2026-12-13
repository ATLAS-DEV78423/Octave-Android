package com.maxrave.simpmusic.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.component.DownloadedTick
import com.maxrave.simpmusic.ui.component.DownloadingIndicator
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.DownloadForOffline
import com.maxrave.simpmusic.ui.icon.GraphicEq
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.PushPin
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.octave.OctaveArtwork
import com.maxrave.simpmusic.ui.octave.OctaveChip
import com.maxrave.simpmusic.ui.octave.OctaveGlass
import com.maxrave.simpmusic.ui.octave.OctaveGlassIconButton
import com.maxrave.simpmusic.ui.octave.OctavePlayButton
import com.maxrave.simpmusic.ui.octave.OctaveSize
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme

/**
 * Album/playlist detail (design spec §7): back button, parallax cover, palette
 * tint, chips, Play / Shuffle / Pin / More, and 64dp track rows with an equalizer
 * on the playing row. The glass top bar fades in over the first 120dp.
 */
@Composable
fun OctaveDetailScreen(
    detail: DetailUi,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onTogglePin: () -> Unit,
    onPlayTrack: (MediaTrack) -> Unit,
    modifier: Modifier = Modifier,
    playingTrackId: String? = null,
    onMore: (() -> Unit)? = null,
    bottomPadding: Dp = 0.dp,
    onDownload: (() -> Unit)? = null,
    downloadState: Int = DownloadState.STATE_NOT_DOWNLOADED,
    trackDownloadStates: Map<String, Int> = emptyMap(),
) {
    val colors = OctaveTheme.colors
    val scrollState = rememberLazyListState()
    val heroOffset by remember { derivedStateOf { if (scrollState.firstVisibleItemIndex == 0) scrollState.firstVisibleItemScrollOffset else 0 } }
    val barVisible by remember { derivedStateOf { heroOffset > 120 } }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = scrollState,
            contentPadding = PaddingValues(bottom = OctaveSpacing.xl + bottomPadding),
        ) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationY = -heroOffset * 0.5f }
                        .padding(top = OctaveSpacing.xl, bottom = OctaveSpacing.md),
                    contentAlignment = Alignment.Center,
                ) {
                    OctaveArtwork(
                        model = detail.artworkUrl,
                        contentDescription = detail.title,
                        shape = RoundedCornerShape(OctaveSpacing.sm),
                        modifier = Modifier.size(280.dp),
                    )
                }
            }

            item {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = OctaveSpacing.screenMargin),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = detail.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    detail.headerSubtitle?.let { subtitle ->
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onBackgroundSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(OctaveSpacing.sm))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.xs, Alignment.CenterHorizontally),
                    ) {
                        items(detail.chips) { chip ->
                            OctaveChip(text = chip, backdrop = backdrop, tier = tier)
                        }
                    }
                    Spacer(Modifier.height(OctaveSpacing.lg))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OctavePlayButton(text = "Play", onClick = onPlay, icon = SimpIcons.PlayArrow)
                        if (onDownload != null) {
                            OctaveGlass(
                                backdrop = backdrop,
                                tier = tier,
                                modifier = Modifier.size(OctaveSize.playButton),
                                shape = androidx.compose.foundation.shape.CircleShape,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .clickable(onClick = onDownload),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    when (downloadState) {
                                        DownloadState.STATE_DOWNLOADED ->
                                            DownloadedTick(size = 24.dp)

                                        DownloadState.STATE_DOWNLOADING,
                                        DownloadState.STATE_PREPARING,
                                        ->
                                            DownloadingIndicator(
                                                modifier = Modifier.size(28.dp),
                                                color = colors.onBackground,
                                            )

                                        else ->
                                            Icon(
                                                imageVector = SimpIcons.DownloadForOffline,
                                                contentDescription = "Download",
                                                tint = colors.onBackground,
                                                modifier = Modifier.size(24.dp),
                                            )
                                    }
                                }
                            }
                        }
                        OctaveGlassIconButton(
                            icon = SimpIcons.Shuffle,
                            contentDescription = "Shuffle",
                            backdrop = backdrop,
                            tier = tier,
                            onClick = onShuffle,
                        )
                        OctaveGlassIconButton(
                            icon = SimpIcons.PushPin,
                            contentDescription = if (detail.pinned) "Unpin" else "Pin",
                            backdrop = backdrop,
                            tier = tier,
                            onClick = onTogglePin,
                        )
                        if (onMore != null) {
                            OctaveGlassIconButton(
                                icon = SimpIcons.MoreVert,
                                contentDescription = "More",
                                backdrop = backdrop,
                                tier = tier,
                                onClick = onMore,
                            )
                        }
                    }
                    Spacer(Modifier.height(OctaveSpacing.lg))
                }
            }

            // A playlist may repeat a track, so the row's own id is not a safe key.
            itemsIndexed(detail.tracks) { index, track ->
                TrackRow(
                    index = index + 1,
                    track = track,
                    isPlaying = track.id == playingTrackId,
                    onClick = { onPlayTrack(track) },
                    downloadState =
                        trackDownloadStates[track.id] ?: DownloadState.STATE_NOT_DOWNLOADED,
                )
            }
        }

        // Glass bar appears only once the cover has scrolled away.
        if (barVisible) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(colors.glassFlat)
                        .padding(horizontal = OctaveSpacing.xs, vertical = OctaveSpacing.xxs),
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
                Text(
                    text = detail.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = OctaveSpacing.xs),
                )
            }
        } else {
            OctaveGlassIconButton(
                icon = SimpIcons.ArrowBackIosNew,
                contentDescription = "Back",
                backdrop = backdrop,
                tier = tier,
                onClick = onBack,
                size = 40.dp,
                modifier = Modifier.padding(OctaveSpacing.xs),
            )
        }
    }
}

@Composable
private fun TrackRow(
    index: Int,
    track: MediaTrack,
    isPlaying: Boolean,
    onClick: () -> Unit,
    downloadState: Int = DownloadState.STATE_NOT_DOWNLOADED,
) {
    val colors = OctaveTheme.colors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(OctaveSize.trackRow)
                .clickable(onClick = onClick)
                .padding(horizontal = OctaveSpacing.screenMargin),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(32.dp), contentAlignment = Alignment.CenterStart) {
            if (isPlaying) {
                Icon(
                    imageVector = SimpIcons.GraphicEq,
                    contentDescription = "Now playing",
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                Text(
                    text = index.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onBackgroundSecondary,
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isPlaying) colors.accent else colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (track.explicit) {
                    Spacer(Modifier.width(OctaveSpacing.xs))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(colors.onBackgroundSecondary.copy(alpha = 0.25f))
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = "E",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onBackground,
                        )
                    }
                }
            }
            track.subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onBackgroundSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        when {
            track.downloaded || downloadState == DownloadState.STATE_DOWNLOADED -> {
                DownloadedTick()
            }

            downloadState == DownloadState.STATE_DOWNLOADING ||
                downloadState == DownloadState.STATE_PREPARING -> {
                DownloadingIndicator(
                    modifier = Modifier.size(18.dp),
                    color = colors.onBackgroundSecondary,
                )
            }
        }
        // One gap before the duration in every case: without it, a long title's ellipsis
        // runs straight into the time on rows that are not downloaded.
        Spacer(Modifier.width(OctaveSpacing.sm))
        if (track.timeLabel.isNotEmpty()) {
            Text(
                text = track.timeLabel,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onBackgroundSecondary,
            )
        }
    }
}
