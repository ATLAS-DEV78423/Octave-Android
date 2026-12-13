package com.maxrave.simpmusic.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.repository.SongRepository
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.media.MediaKind
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.octave.OctaveEmptyState
import com.maxrave.simpmusic.ui.octave.OctaveGlassIconButton
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme
import com.maxrave.simpmusic.ui.octave.isDarkAppTheme
import com.maxrave.simpmusic.ui.octave.rememberArtworkPalette
import com.maxrave.simpmusic.viewModel.AlbumViewModel
import com.maxrave.simpmusic.viewModel.LocalPlaylistState
import com.maxrave.simpmusic.viewModel.PlaylistUIEvent
import com.maxrave.simpmusic.viewModel.PlaylistUIState
import com.maxrave.simpmusic.viewModel.PlaylistViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * Album detail on the Octave page: the Octave shell's Home shelves open this
 * instead of the old SimpMusic album screen, so the page a card leads to is the
 * same design as the card.
 */
@Composable
fun OctaveAlbumRoute(
    navController: NavController,
    browseId: String,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    modifier: Modifier = Modifier,
    viewModel: AlbumViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playingVideoId by viewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    val queueData by sharedViewModel.getQueueDataState().collectAsStateWithLifecycle()

    LaunchedEffect(browseId) { viewModel.updateBrowseId(browseId) }

    val loadState = uiState.loadState
    val isThisPlaying =
        playingVideoId.isNotEmpty() &&
            queueData?.data?.playlistId == browseId.removePrefix("VL")

    val detail =
        remember(uiState, loadState) {
            DetailUi(
                id = uiState.browseId.ifEmpty { browseId },
                title = uiState.title,
                subtitle = uiState.artist.name.takeIf { it.isNotBlank() },
                artworkUrl = uiState.thumbnail,
                kind = MediaKind.ALBUM,
                year = uiState.year.toIntOrNull(),
                tracks = uiState.listTrack.map { it.toMediaTrack() },
                pinned = uiState.liked,
            )
        }

    val albumSongRepository: SongRepository = koinInject()
    val albumTrackIds = remember(uiState.listTrack) { uiState.listTrack.map { it.videoId } }
    val albumStoredSongs by
        remember(albumTrackIds) { albumSongRepository.getSongsByListVideoId(albumTrackIds) }
            .collectAsState(initial = emptyList())

    DetailPage(
        loading = loadState == LocalPlaylistState.PlaylistLoadState.Loading,
        error = loadState == LocalPlaylistState.PlaylistLoadState.Error,
        artworkUrl = detail.artworkUrl,
        backdrop = backdrop,
        tier = tier,
        onBack = { navController.navigateUp() },
        modifier = modifier,
    ) {
        OctaveDetailScreen(
            detail = detail,
            backdrop = backdrop,
            tier = tier,
            onBack = { navController.navigateUp() },
            onPlay = {
                if (isThisPlaying) {
                    sharedViewModel.onUIEvent(UIEvent.PlayPause)
                } else {
                    uiState.listTrack.firstOrNull()?.let { viewModel.playTrack(it) }
                }
            },
            onShuffle = { viewModel.shuffle() },
            onTogglePin = { viewModel.setAlbumLike() },
            onPlayTrack = { track ->
                uiState.listTrack.firstOrNull { it.videoId == track.id }?.let { viewModel.playTrack(it) }
            },
            playingTrackId = playingVideoId.takeIf { it.isNotEmpty() },
            modifier = Modifier.fillMaxSize(),
            onDownload = { viewModel.downloadFullAlbum() },
            downloadState = uiState.downloadState,
            trackDownloadStates =
                remember(albumStoredSongs) {
                    albumStoredSongs.associate { it.videoId to it.downloadState }
                },
        )
    }
}

/**
 * Playlist detail on the same Octave page. [isYourYouTubePlaylist] is accepted
 * for route parity and left to the ViewModel: it reads the entity's state itself
 * and treats a saved playlist like any other.
 */
@Composable
fun OctavePlaylistRoute(
    navController: NavController,
    playlistId: String,
    isYourYouTubePlaylist: Boolean,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    modifier: Modifier = Modifier,
    viewModel: PlaylistViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    // Home shelves navigate with the browse id, "VL" + the playlist id, while every
    // watch endpoint and prefix check wants the bare id.
    val id = remember(playlistId) { playlistId.removePrefix("VL") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val liked by viewModel.liked.collectAsStateWithLifecycle()
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val playingVideoId by viewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    val queueData by sharedViewModel.getQueueDataState().collectAsStateWithLifecycle()

    LaunchedEffect(id) { viewModel.getData(id) }

    val isThisPlaying =
        playingVideoId.isNotEmpty() && queueData?.data?.playlistId?.removePrefix("VL") == id

    val data = uiState.data
    // The cached row renders the header instantly while the network page is in flight;
    // gating on Loading showed a bare spinner for the whole round-trip and read as lag.
    val cached by viewModel.playlistEntity.collectAsStateWithLifecycle()
    val detail =
        remember(uiState, liked, tracks, data, cached) {
            val entity = cached
            DetailUi(
                id = data?.id ?: entity?.id ?: id,
                title = data?.title ?: entity?.title.orEmpty(),
                subtitle =
                    data?.author?.name?.takeIf { it.isNotBlank() }
                        ?: entity?.author?.takeIf { it.isNotBlank() },
                artworkUrl = data?.thumbnail ?: entity?.thumbnails?.takeIf { it.isNotBlank() },
                kind = MediaKind.PLAYLIST,
                year = data?.year?.toIntOrNull(),
                owner =
                    data?.author?.name?.takeIf { it.isNotBlank() }
                        ?: entity?.author?.takeIf { it.isNotBlank() },
                tracks = tracks.map { it.toMediaTrack() },
                pinned = liked || (entity?.liked == true),
            )
        }

    val playlistSongRepository: SongRepository = koinInject()
    val playlistTrackIds = remember(tracks) { tracks.map { it.videoId } }
    val playlistStoredSongs by
        remember(playlistTrackIds) { playlistSongRepository.getSongsByListVideoId(playlistTrackIds) }
            .collectAsState(initial = emptyList())
    val playlistDownloadState by viewModel.downloadState.collectAsStateWithLifecycle()

    DetailPage(
        loading = uiState is PlaylistUIState.Loading && cached == null && data == null,
        error = uiState is PlaylistUIState.Error && cached == null && data == null,
        artworkUrl = detail.artworkUrl,
        backdrop = backdrop,
        tier = tier,
        onBack = { navController.navigateUp() },
        modifier = modifier,
    ) {
        OctaveDetailScreen(
            detail = detail,
            backdrop = backdrop,
            tier = tier,
            onBack = { navController.navigateUp() },
            onPlay = {
                if (isThisPlaying) {
                    sharedViewModel.onUIEvent(UIEvent.PlayPause)
                } else {
                    viewModel.onUIEvent(PlaylistUIEvent.PlayAll)
                }
            },
            onShuffle = { viewModel.onUIEvent(PlaylistUIEvent.Shuffle) },
            onTogglePin = { viewModel.onUIEvent(PlaylistUIEvent.Favorite) },
            onPlayTrack = { track -> viewModel.onUIEvent(PlaylistUIEvent.ItemClick(track.id)) },
            playingTrackId = playingVideoId.takeIf { it.isNotEmpty() },
            modifier = Modifier.fillMaxSize(),
            onDownload = { viewModel.onUIEvent(PlaylistUIEvent.Download) },
            downloadState = playlistDownloadState,
            trackDownloadStates =
                remember(playlistStoredSongs) {
                    playlistStoredSongs.associate { it.videoId to it.downloadState }
                },
        )
    }
}

/**
 * The page frame both details share: the Octave theme and ground, a back button
 * while the data is still on its way, and the empty state when YouTube has none.
 */
@Composable
private fun DetailPage(
    loading: Boolean,
    error: Boolean,
    artworkUrl: String?,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val isDark = isDarkAppTheme()
    val palette = rememberArtworkPalette(artworkUrl, isDark)
    OctaveTheme(palette = palette, isDark = isDark) {
        val colors = OctaveTheme.colors
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(colors.backgroundTop, colors.backgroundBottom)),
                    ).windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            if (loading || error) {
                OctaveGlassIconButton(
                    icon = SimpIcons.ArrowBackIosNew,
                    contentDescription = "Back",
                    backdrop = backdrop,
                    tier = tier,
                    onClick = onBack,
                    size = 40.dp,
                    modifier = Modifier.padding(OctaveSpacing.xs),
                )
                if (error) {
                    OctaveEmptyState(
                        title = "Nothing to show",
                        message = "This page could not be loaded. Go back and try again.",
                        modifier = Modifier.align(Alignment.Center).wrapContentSize(),
                    )
                } else {
                    CircularProgressIndicator(
                        color = colors.accent,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            } else {
                content()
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
