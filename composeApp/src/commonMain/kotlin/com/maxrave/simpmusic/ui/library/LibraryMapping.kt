package com.maxrave.simpmusic.ui.library

import com.maxrave.domain.data.entities.AlbumEntity
import com.maxrave.domain.data.entities.ArtistEntity
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.type.PlaylistType
import com.maxrave.domain.data.type.RecentlyType
import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaKind
import com.maxrave.simpmusic.ui.media.MediaTrack

/**
 * Maps the backend's library states into the plain models the Octave Library page
 * draws. The page itself knows nothing about Room entities; every id and label is
 * resolved here so the screen stays a pure function of [LibraryData].
 *
 * Sources overlap (a favourite playlist is also a recently added one), so cards are
 * de-duplicated by id. Songs and artists merge their dedicated sources (every song row,
 * followed artists) with the recently-added feed, which alone used to leave both filters
 * empty until the user had history.
 */
fun libraryDataOf(
    youTubePlaylists: List<PlaylistsResult>,
    localPlaylists: List<LocalPlaylistEntity>,
    savedCollections: List<PlaylistType>,
    recentlyAdded: List<RecentlyType>,
    allSongs: List<SongEntity> = emptyList(),
    followedArtists: List<ArtistEntity> = emptyList(),
    localSongs: List<MediaTrack> = emptyList(),
): LibraryData {
    val playlists =
        (
            youTubePlaylists.map { it.toMediaCard() } +
                localPlaylists.map { it.toMediaCard() } +
                savedCollections
                    .filter { it.playlistType() != PlaylistType.Type.ALBUM }
                    .mapNotNull { it.toMediaCardOrNull() } +
                recentlyAdded.filterIsInstance<PlaylistEntity>().map { it.toMediaCard() }
        ).distinctBy { it.id }

    val albums =
        (
            savedCollections
                .filter { it.playlistType() == PlaylistType.Type.ALBUM }
                .mapNotNull { it.toMediaCardOrNull() } +
                recentlyAdded.filterIsInstance<AlbumEntity>().map { it.toMediaCard() }
        ).distinctBy { it.id }

    val artists =
        (followedArtists + recentlyAdded.filterIsInstance<ArtistEntity>())
            .map { it.toMediaCard() }
            .distinctBy { it.id }

    val songs =
        (allSongs + recentlyAdded.filterIsInstance<SongEntity>())
            .map { it.toMediaTrack() }
            .distinctBy { it.id }

    // Offline is everything playable without a network: the downloaded songs plus the
    // user's own files, de-duplicated (a local track can also arrive via the feed).
    val offline = (songs.filter { it.downloaded } + localSongs).distinctBy { it.id }

    return LibraryData(
        playlists = playlists,
        albums = albums,
        artists = artists,
        songs = songs,
        offline = offline,
    )
}

private fun PlaylistsResult.toMediaCard(): MediaCard =
    MediaCard(
        id = browseId,
        title = title,
        kind = MediaKind.PLAYLIST,
        subtitle = author.takeIf { it.isNotBlank() },
        artworkUrl = thumbnails.maxByOrNull { it.width }?.url,
    )

private fun LocalPlaylistEntity.toMediaCard(): MediaCard =
    MediaCard(
        id = "local:$id",
        title = title,
        kind = MediaKind.PLAYLIST,
        subtitle = "Playlist",
        artworkUrl = thumbnail,
    )

private fun PlaylistType.toMediaCardOrNull(): MediaCard? =
    when (this) {
        is AlbumEntity ->
            MediaCard(
                id = browseId,
                title = title,
                kind = MediaKind.ALBUM,
                subtitle = artistName?.joinToString(", ")?.takeIf { it.isNotBlank() },
                artworkUrl = thumbnails,
            )

        is PlaylistEntity -> toMediaCard()

        is LocalPlaylistEntity -> toMediaCard()

        is PlaylistsResult -> toMediaCard()

        else -> null
    }

private fun PlaylistEntity.toMediaCard(): MediaCard =
    MediaCard(
        id = id,
        title = title,
        kind = MediaKind.PLAYLIST,
        subtitle = author?.takeIf { it.isNotBlank() },
        artworkUrl = thumbnails.takeIf { it.isNotBlank() },
    )

private fun AlbumEntity.toMediaCard(): MediaCard =
    MediaCard(
        id = browseId,
        title = title,
        kind = MediaKind.ALBUM,
        subtitle = artistName?.joinToString(", ")?.takeIf { it.isNotBlank() },
        artworkUrl = thumbnails,
    )

private fun ArtistEntity.toMediaCard(): MediaCard =
    MediaCard(
        id = channelId,
        title = name,
        kind = MediaKind.ARTIST,
        artworkUrl = thumbnails,
    )

private fun SongEntity.toMediaTrack(): MediaTrack =
    MediaTrack(
        id = videoId,
        title = title,
        subtitle = artistName?.joinToString(", ")?.takeIf { it.isNotBlank() },
        artworkUrl = thumbnails,
        durationSeconds = durationSeconds,
        explicit = isExplicit,
        downloaded = downloadState == DownloadState.STATE_DOWNLOADED,
    )

/**
 * The RecentlyType variants that the Library page's filters use. Kept here rather
 * than in each screen so the mapping has one testable home.
 */
fun List<RecentlyType>.songsOnly(): List<SongEntity> = filterIsInstance<SongEntity>()
