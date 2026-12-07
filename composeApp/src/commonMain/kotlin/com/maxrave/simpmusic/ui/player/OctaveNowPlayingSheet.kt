package com.maxrave.simpmusic.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.octave.ArtworkPalette
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.octave.OctaveTheme
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import org.koin.compose.koinInject

/**
 * Now Playing on the phone, in the Octave design: the mini player and the dock
 * open this sheet, so the playing page matches the card that opened it. Lyrics
 * and Queue open as Octave sheets on top of it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OctaveNowPlayingSheet(
    sharedViewModel: SharedViewModel,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    mediaPlayerHandler: MediaPlayerHandler = koinInject(),
) {
    val screenData by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val controller by sharedViewModel.controllerState.collectAsStateWithLifecycle()
    val timeline by sharedViewModel.timeline.collectAsStateWithLifecycle()
    val queueData by sharedViewModel.getQueueDataState().collectAsStateWithLifecycle()
    val nowPlaying by sharedViewModel.nowPlayingState.collectAsStateWithLifecycle()

    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var showQueue by rememberSaveable { mutableStateOf(false) }

    val tracks = queueData?.data?.listTracks.orEmpty()
    val playingId = nowPlaying?.track?.videoId
    val currentTrack = remember(tracks, playingId) {
        tracks.firstOrNull { it.videoId == playingId }
    }
    val nextTracks = remember(tracks, currentTrack) {
        val index = currentTrack?.let { tracks.indexOf(it) } ?: -1
        if (index >= 0) tracks.drop(index + 1) else emptyList()
    }

    val state =
        NowPlayingUi(
            title = screenData.nowPlayingTitle,
            artist = screenData.artistName,
            artworkUrl = screenData.thumbnailURL,
            source = screenData.playlistName.takeIf { it.isNotBlank() },
            isPlaying = controller.isPlaying,
            isLiked = controller.isLiked,
            positionMs = timeline.current,
            durationMs = timeline.total,
            lyrics = screenData.lyricsData?.lyrics?.lines.orEmpty().map { line ->
                LyricLine(
                    timeMs = line.startTimeMs.toLongOrNull() ?: 0L,
                    text = line.words,
                )
            },
            queue =
                QueueUi(
                    current = currentTrack?.toMediaTrack(),
                    next = nextTracks.map { it.toMediaTrack() },
                ),
        )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        dragHandle = {},
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        shape = RectangleShape,
    ) {
        // The page paints its own gradient on the sheet's ground, so the theme is
        // supplied here, above the sheet's content.
        OctaveTheme(palette = ArtworkPalette.neutral, isDark = true) {
            Box(Modifier.fillMaxSize()) {
                OctaveNowPlayingScreen(
                    state = state,
                    backdrop = backdrop,
                    tier = tier,
                    onBack = onDismiss,
                    onTogglePlay = { sharedViewModel.onUIEvent(UIEvent.PlayPause) },
                    onNext = { sharedViewModel.onUIEvent(UIEvent.Next) },
                    onPrevious = { sharedViewModel.onUIEvent(UIEvent.Previous) },
                    onSeek = { fraction -> sharedViewModel.onUIEvent(UIEvent.UpdateProgress(fraction)) },
                    onToggleLike = { sharedViewModel.onUIEvent(UIEvent.ToggleLike) },
                    onOpenLyrics = { showLyrics = true },
                    onOpenQueue = { showQueue = true },
                    modifier = modifier,
                )

                if (showLyrics) {
                    LyricsSheet(
                        lines = state.lyrics,
                        positionMs = state.positionMs,
                        onSeekMs = { ms ->
                            if (state.durationMs > 0) {
                                sharedViewModel.onUIEvent(
                                    UIEvent.UpdateProgress((ms.toFloat() / state.durationMs).coerceIn(0f, 1f)),
                                )
                            }
                        },
                        onDismiss = { showLyrics = false },
                    )
                }
                if (showQueue) {
                    QueueSheet(
                        queue = state.queue,
                        onRemove = { id ->
                            val index = tracks.indexOfFirst { it.videoId == id }
                            if (index >= 0) mediaPlayerHandler.removeMediaItem(index)
                        },
                        onClear = { mediaPlayerHandler.clearMediaItems() },
                        onDismiss = { showQueue = false },
                    )
                }
            }
        }
    }
}

private fun Track.toMediaTrack(): MediaTrack =
    MediaTrack(
        id = videoId,
        title = title,
        subtitle = artists?.joinToString(", ") { it.name }?.takeIf { it.isNotBlank() },
        artworkUrl = thumbnails?.lastOrNull()?.url,
        durationSeconds = durationSeconds,
        explicit = isExplicit,
    )
