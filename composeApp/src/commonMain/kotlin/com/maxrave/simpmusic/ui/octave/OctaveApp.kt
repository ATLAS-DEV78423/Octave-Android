package com.maxrave.simpmusic.ui.octave

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.maxrave.common.Config
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.utils.LocalResource
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.expect.ui.folderPickerResult
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.home.HomeCard
import com.maxrave.simpmusic.ui.home.HomeCardKind
import com.maxrave.simpmusic.ui.library.libraryDataOf
import com.maxrave.simpmusic.ui.library.offlineShuffleQueue
import com.maxrave.simpmusic.ui.local.rememberLocalMusicController
import com.maxrave.simpmusic.ui.local.sortedForPlayback
import com.maxrave.simpmusic.ui.local.toMediaTrack
import com.maxrave.simpmusic.ui.local.toQueueTrack
import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.timeLabel
import com.maxrave.simpmusic.ui.media.MediaKind
import com.maxrave.simpmusic.ui.navigation.destination.home.ProfileDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.search.SearchDestination
import com.maxrave.simpmusic.ui.spotlight.SpotlightItem
import com.maxrave.simpmusic.ui.spotlight.SpotlightKind
import com.maxrave.simpmusic.ui.spotlight.resolvePlayEndpoint
import com.maxrave.simpmusic.ui.spotlight.toPinnedSpotlightItems
import com.maxrave.simpmusic.viewModel.HomeViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import com.maxrave.simpmusic.viewModel.ListState
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.LibraryViewModel
import org.koin.compose.viewmodel.koinViewModel

/**
 * The phone app: the Octave shell fed with the app's real Home, Spotlight and
 * Library data. Owns the mapping from backend models to the pages' plain models so
 * the pages stay previewable and testable on their own.
 *
 * Playback stays on the app's one [SharedViewModel]; tapping a library track hands
 * the real song to it instead of starting a second player.
 */
@Composable
fun OctaveApp(
    navController: NavHostController,
    sharedViewModel: SharedViewModel,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    showMiniPlayer: Boolean,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = koinViewModel(),
    libraryViewModel: LibraryViewModel = koinViewModel(),
) {
    val homeShelves by homeViewModel.homeItemList.collectAsStateWithLifecycle()
    val homeContinuation by homeViewModel.continuation.collectAsStateWithLifecycle()
    val newReleases by homeViewModel.newRelease.collectAsStateWithLifecycle()
    val homeLoading by homeViewModel.loading.collectAsStateWithLifecycle()
    val homeState by homeViewModel.homeListState.collectAsStateWithLifecycle()

    val localController = rememberLocalMusicController()
    val folderPicker = folderPickerResult { uri -> if (uri != null) localController.importFolder(uri) }
    val localLibrary by localController.library.collectAsStateWithLifecycle()
    val localScanning by localController.scanning.collectAsStateWithLifecycle()
    val localError by localController.error.collectAsStateWithLifecycle()
    val audioAccessGranted by localController.audioAccessGranted.collectAsStateWithLifecycle()

    val youTubePlaylists by libraryViewModel.youTubePlaylist.collectAsStateWithLifecycle()
    val localPlaylists by libraryViewModel.yourLocalPlaylist.collectAsStateWithLifecycle()
    val savedCollections by libraryViewModel.favoritePlaylist.collectAsStateWithLifecycle()
    val recentlyAdded by libraryViewModel.recentlyAdded.collectAsStateWithLifecycle()
    val allSongs by libraryViewModel.allSongs.collectAsStateWithLifecycle()
    val followedArtists by libraryViewModel.followedArtists.collectAsStateWithLifecycle()

    val localSongs = remember(localLibrary) { localLibrary.tracks.map { it.toMediaTrack() } }

    val library =
        remember(
            youTubePlaylists.data,
            localPlaylists.data,
            savedCollections.data,
            recentlyAdded.data,
            allSongs.data,
            followedArtists.data,
            localSongs,
        ) {
            libraryDataOf(
                youTubePlaylists = youTubePlaylists.data.orEmpty(),
                localPlaylists = localPlaylists.data.orEmpty(),
                savedCollections = savedCollections.data.orEmpty(),
                recentlyAdded = recentlyAdded.data.orEmpty(),
                allSongs = allSongs.data.orEmpty(),
                followedArtists = followedArtists.data.orEmpty(),
                localSongs = localSongs,
            )
        }
    val songsById =
        remember(recentlyAdded.data, allSongs.data) {
            (allSongs.data.orEmpty() + recentlyAdded.data.orEmpty().filterIsInstance<SongEntity>())
                .associateBy { it.videoId }
        }
    val libraryLoading =
        youTubePlaylists is LocalResource.Loading && library.playlists.isEmpty()
    val libraryError = youTubePlaylists is LocalResource.Error && library.playlists.isEmpty()

    // LibraryViewModel starts in Loading and the old Library screen was the only caller that
    // kicked a load off. The Octave shell must ask for it itself, or the skeleton never resolves.
    LaunchedEffect(Unit) {
        if (youTubePlaylists is LocalResource.Loading) libraryViewModel.getYouTubePlaylist()
        libraryViewModel.getLocalPlaylist()
        libraryViewModel.getPlaylistFavorite()
        libraryViewModel.getAllSongs()
        libraryViewModel.getFollowedArtists()
    }

    // The Octave mini player, not the old SimpMusic card: the dock above it is
    // Octave glass, and the two sit in one column, so a card of another design
    // reads as two different apps stacked. The shell only reserves its space
    // while a song is loaded; the bar itself draws nothing otherwise.
    val nowPlaying by sharedViewModel.nowPlayingState.collectAsStateWithLifecycle()
    val song = nowPlaying?.songEntity

    // The shell's immersive tint follows the page you are looking at. Spotlight
    // reports its front card; detail pages theme themselves from their own cover.
    // Home, Library and Local stay neutral until they have a single hero artwork.
    var pageArtworkUrl by remember { mutableStateOf<String?>(null) }
    val isDark = isDarkAppTheme()
    val octavePalette = rememberArtworkPalette(pageArtworkUrl, isDark)

    val miniPlayer: (@Composable () -> Unit)? =
        if (showMiniPlayer && song != null) {
            {
                OctaveMiniPlayerBar(
                    sharedViewModel = sharedViewModel,
                    backdrop = backdrop,
                    tier = tier,
                    onOpenNowPlaying = onOpenNowPlaying,
                )
            }
        } else {
            null
        }

    OctaveTheme(palette = octavePalette, isDark = isDark) {
        OctaveShell(
            backdrop = backdrop,
            tier = tier,
            onSpotlightArtworkChange = { pageArtworkUrl = it },
            forYou = homeShelves,
            newReleases = newReleases,
            pinnedItems =
                remember(savedCollections.data) {
                    savedCollections.data.orEmpty().toPinnedSpotlightItems()
                },
            // Play/Shuffle start the card itself through the endpoint its own play button
            // carried; a card with none (a local playlist) opens its page instead.
            onPlay = { item ->
                item.resolvePlayEndpoint(shuffle = false)?.let { endpoint ->
                    sharedViewModel.playFromEndpoint(endpoint, item.title)
                } ?: item.open(navController)
            },
            onShuffle = { item ->
                item.resolvePlayEndpoint(shuffle = true)?.let { endpoint ->
                    sharedViewModel.playFromEndpoint(endpoint, item.title)
                } ?: item.open(navController)
            },
            onOpenAlbum = { navController.navigate(AlbumDestination(it)) },
            onOpenPlaylist = { navController.navigate(PlaylistDestination(it)) },
            modifier = modifier,
            homeShelves = remember(homeShelves, newReleases) { (homeShelves + newReleases).distinctBy { it.title } },
            homeLoading = homeLoading,
            homeError = homeState == ListState.ERROR,
            onOpenHomeCard = { card -> card.open(navController) },
            onRetryHome = { homeViewModel.getHomeItemList() },
            // The avatar is the person using the app, so it opens Profile; Settings
            // is one of the rows on that page.
            onOpenSettings = { navController.navigate(ProfileDestination) },
            library = library,
            libraryLoading = libraryLoading,
            libraryError = libraryError,
            onOpenLibraryCard = { card -> card.open(navController) },
            onPlayLibraryTrack = { track ->
                if (track.id.startsWith("content://") || track.id.startsWith("file://")) {
                    // A local file from the Offline list: play it in the local queue at its
                    // album-ordered position, like the Local tab does.
                    val ordered = sortedForPlayback(localLibrary.tracks)
                    if (ordered.isNotEmpty()) {
                        val index = ordered.indexOfFirst { it.uri == track.id }.coerceAtLeast(0)
                        sharedViewModel.playLocalTracks(ordered.map { it.toQueueTrack() }, index)
                    }
                } else {
                    songsById[track.id]?.let { song ->
                        sharedViewModel.loadMediaItem(song, Config.SONG_CLICK)
                    }
                }
            },
            onShuffleOffline = {
                val merged = offlineShuffleQueue(allSongs.data.orEmpty(), localLibrary.tracks)
                if (merged.isNotEmpty()) {
                    sharedViewModel.playLocalTracks(merged, 0, queueName = "Offline")
                }
            },
            onRetryLibrary = {
                libraryViewModel.getYouTubePlaylist()
                libraryViewModel.getLocalPlaylist()
                libraryViewModel.getPlaylistFavorite()
                libraryViewModel.getAllSongs()
                libraryViewModel.getFollowedArtists()
            },
            onSearch = { query ->
                if (query.isNotBlank()) {
                    navController.navigate(SearchDestination(query))
                } else {
                    navController.navigate(SearchDestination())
                }
            },
            miniPlayer = miniPlayer,
            local = localLibrary,
            localScanning = localScanning,
            localError = localError,
            showLocal = getPlatform() == Platform.Android,
            onChooseLocalFolder = { folderPicker.launch() },
            onRescanLocal = { localController.rescan() },
            onPlayLocalTrack = { track ->
                val ordered = sortedForPlayback(localLibrary.tracks)
                if (ordered.isNotEmpty()) {
                    val index = ordered.indexOfFirst { it.uri == track.uri }.coerceAtLeast(0)
                    sharedViewModel.playLocalTracks(ordered.map { it.toQueueTrack() }, index)
                }
            },
            onShuffleLocal = {
                val shuffled = localLibrary.tracks.shuffled()
                if (shuffled.isNotEmpty()) {
                    sharedViewModel.playLocalTracks(shuffled.map { it.toQueueTrack() }, 0)
                }
            },
            audioAccessGranted = audioAccessGranted,
            onRequestAudioAccess = { localController.requestAudioAccess() },
            onLoadMoreHome = { homeViewModel.getContinueHomeItem(homeContinuation) },
            onPlayHomeSong = { card ->
                card.videoId?.let { videoId ->
                    sharedViewModel.loadMediaItem(
                        SongEntity(
                            videoId = videoId,
                            artistName =
                                card.subtitle
                                    ?.split(", ")
                                    ?.map { it.trim() }
                                    ?.filter { it.isNotEmpty() },
                            duration = card.durationSeconds?.let { timeLabel(it) } ?: "",
                            durationSeconds = card.durationSeconds ?: 0,
                            isAvailable = true,
                            isExplicit = false,
                            likeStatus = "INDIFFERENT",
                            thumbnails = card.coverUrl,
                            title = card.title,
                            videoType = "",
                            category = null,
                            resultType = null,
                        ),
                        Config.SONG_CLICK,
                    )
                }
            },
        )
    }
}

/**
 * The Octave mini-player bar over the app's one [SharedViewModel]. Draws nothing when no song
 * is loaded. The shell shows it above its dock; `App.kt` shows the same bar over the pushed
 * destinations (search results, detail, profile), which have no chrome of their own — without
 * it, a song started there plays with nothing on screen saying so.
 */
@Composable
internal fun OctaveMiniPlayerBar(
    sharedViewModel: SharedViewModel,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nowPlaying by sharedViewModel.nowPlayingState.collectAsStateWithLifecycle()
    val controller by sharedViewModel.controllerState.collectAsStateWithLifecycle()
    val timeline by sharedViewModel.timeline.collectAsStateWithLifecycle()
    val song = nowPlaying?.songEntity ?: return

    Box(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        OctaveMiniPlayer(
            backdrop = backdrop,
            tier = tier,
            title = song.title,
            artist = song.artistName.orEmpty().joinToString(", "),
            artworkUrl = song.thumbnails,
            isPlaying = controller.isPlaying,
            progress =
                if (timeline.total > 0L && timeline.current >= 0L) {
                    timeline.current.toFloat() / timeline.total
                } else {
                    0f
                },
            onExpand = onOpenNowPlaying,
            onTogglePlay = { sharedViewModel.onUIEvent(UIEvent.PlayPause) },
            onNext = { sharedViewModel.onUIEvent(UIEvent.Next) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun SpotlightItem.open(navController: NavHostController) {
    when (kind) {
        SpotlightKind.ALBUM -> browseId?.let { navController.navigate(AlbumDestination(it)) }
        SpotlightKind.PLAYLIST -> playlistId?.let { navController.navigate(PlaylistDestination(it)) }
    }
}

private fun HomeCard.open(navController: NavHostController) {
    when (kind) {
        HomeCardKind.ALBUM -> browseId?.let { navController.navigate(AlbumDestination(it)) }
        HomeCardKind.PLAYLIST -> playlistId?.let { navController.navigate(PlaylistDestination(it)) }
        HomeCardKind.ARTIST -> browseId?.let { navController.navigate(ArtistDestination(it)) }
        HomeCardKind.SONG, HomeCardKind.UNKNOWN -> Unit
    }
}

private fun MediaCard.open(navController: NavHostController) {
    when (kind) {
        MediaKind.ALBUM -> navController.navigate(AlbumDestination(id))
        MediaKind.PLAYLIST -> navController.navigate(PlaylistDestination(id))
        MediaKind.ARTIST -> navController.navigate(ArtistDestination(id))
        MediaKind.SONG, MediaKind.PODCAST, MediaKind.EPISODE -> Unit
    }
}
