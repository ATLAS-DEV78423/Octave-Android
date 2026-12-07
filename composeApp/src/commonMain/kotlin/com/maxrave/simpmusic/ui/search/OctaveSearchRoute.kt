package com.maxrave.simpmusic.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.maxrave.common.Config
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaKind
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.octave.ArtworkPalette
import com.maxrave.simpmusic.ui.octave.OctaveTheme
import com.maxrave.simpmusic.ui.octave.SearchFilter
import com.maxrave.simpmusic.ui.octave.SearchUiState
import com.maxrave.simpmusic.viewModel.SearchScreenState
import com.maxrave.simpmusic.viewModel.SearchScreenUIState
import com.maxrave.simpmusic.viewModel.SearchViewModel
import org.koin.compose.koinInject

/**
 * The dock's search field, carried through to the page: the query typed in the
 * dock is already submitted here, and [SearchViewModel] holds the results even
 * before this page composes, so the page opens on the results instead of on an
 * empty field that asks for the same text again.
 */
@Composable
fun OctaveSearchRoute(
    navController: NavController,
    initialQuery: String,
    searchViewModel: SearchViewModel = koinInject(),
) {
    val screenState by searchViewModel.searchScreenState.collectAsStateWithLifecycle()
    val uiState by searchViewModel.searchScreenUIState.collectAsStateWithLifecycle()
    val history by searchViewModel.searchHistory.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var submitted by rememberSaveable { mutableStateOf(initialQuery.isNotBlank()) }
    var filterName by rememberSaveable { mutableStateOf(SearchFilter.ALL.name) }

    val results = remember(screenState) { screenState.toResults() }
    val songsByVideoId = remember(screenState) { screenState.searchSongsResult.associateBy { it.videoId } }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            searchViewModel.insertSearchHistory(initialQuery)
            searchViewModel.searchAll(initialQuery)
        }
    }

    // Suggestions are a per-keystroke request, and only while the user is still typing.
    // Once a query is submitted the page is showing results, so they are pure traffic.
    LaunchedEffect(query, submitted) {
        if (!submitted && query.isNotBlank()) {
            searchViewModel.suggestQuery(query)
        }
    }

    val state =
        SearchUiState(
            query = query,
            submitted = submitted,
            filter = SearchFilter.valueOf(filterName),
            recents = history,
        )

    OctaveTheme(palette = ArtworkPalette.neutral, isDark = true) {
        val colors = OctaveTheme.colors
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(colors.backgroundTop, colors.backgroundBottom)),
                    ).windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            OctaveSearchScreen(
                state = state,
                results = results,
                onQueryChange = { value ->
                    query = value
                    submitted = false
                },
                onSubmit = {
                    val trimmed = query.trim()
                    if (trimmed.isNotEmpty()) {
                        query = trimmed
                        submitted = true
                        searchViewModel.insertSearchHistory(trimmed)
                        searchViewModel.searchAll(trimmed)
                    }
                },
                onClear = {
                    query = ""
                    submitted = false
                },
                onFilterChange = { filter -> filterName = filter.name },
                onForgetRecent = { searchViewModel.deleteSearchHistory() },
                onOpenCard = { card ->
                    when (card.kind) {
                        MediaKind.ALBUM -> navController.navigate(AlbumDestination(card.id))
                        MediaKind.ARTIST -> navController.navigate(ArtistDestination(card.id))
                        MediaKind.PLAYLIST -> navController.navigate(PlaylistDestination(card.id))
                        else -> Unit
                    }
                },
                onPlayTrack = { track ->
                    songsByVideoId[track.id]?.let { song ->
                        val firstTrack = song.toTrack()
                        searchViewModel.setQueueData(
                            QueueData.Data(
                                listTracks = arrayListOf(firstTrack),
                                firstPlayedTrack = firstTrack,
                                playlistId = "RDAMVM${firstTrack.videoId}",
                                playlistName = "\"$query\"",
                                playlistType = PlaylistType.RADIO,
                                continuation = null,
                            ),
                        )
                        searchViewModel.loadMediaItem(firstTrack, Config.SONG_CLICK)
                    }
                },
                onBack = { navController.popBackStack() },
                modifier = Modifier.fillMaxSize(),
                suggestions = screenState.suggestQueries,
                loading = submitted && uiState is SearchScreenUIState.Loading,
                error = submitted && uiState is SearchScreenUIState.Error,
                onRetry = { if (query.isNotBlank()) searchViewModel.searchAll(query) },
            )
        }
    }
}

/** Group the ViewModel's per-type result lists the way the page draws them (§8.3). */
private fun SearchScreenState.toResults(): SearchResults =
    SearchResults(
        songs = searchSongsResult.map { it.toMediaTrack() },
        albums = searchAlbumsResult.map { it.toMediaCard(MediaKind.ALBUM) },
        artists = searchArtistsResult.map { it.toMediaCard(MediaKind.ARTIST) },
        playlists = searchPlaylistsResult.map { it.toMediaCard(MediaKind.PLAYLIST) },
    )

private fun SongsResult.toMediaTrack(): MediaTrack =
    MediaTrack(
        id = videoId,
        title = title.orEmpty(),
        subtitle = artists.orEmpty().joinToString(", ") { it.name },
        artworkUrl = thumbnails?.lastOrNull()?.url,
        durationSeconds = durationSeconds,
        explicit = isExplicit == true,
    )

private fun AlbumsResult.toMediaCard(kind: MediaKind): MediaCard =
    MediaCard(
        id = browseId,
        title = title,
        kind = kind,
        subtitle = artists.joinToString(", ") { it.name }.takeIf { it.isNotBlank() },
        artworkUrl = thumbnails.lastOrNull()?.url,
    )

private fun ArtistsResult.toMediaCard(kind: MediaKind): MediaCard =
    MediaCard(
        id = browseId,
        title = artist,
        kind = kind,
        artworkUrl = thumbnails.lastOrNull()?.url,
    )

private fun PlaylistsResult.toMediaCard(kind: MediaKind): MediaCard =
    MediaCard(
        id = browseId,
        title = title,
        kind = kind,
        subtitle = author.takeIf { it.isNotBlank() },
        artworkUrl = thumbnails.lastOrNull()?.url,
    )
