package com.maxrave.simpmusic.ui.library

import com.maxrave.domain.data.entities.AlbumEntity
import com.maxrave.domain.data.entities.ArtistEntity
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
import com.maxrave.simpmusic.ui.media.MediaKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LibraryMappingTest {
    @Test
    fun `playlists from every source are de-duplicated by id`() {
        val youtube = playlistsResult(id = "PL1", title = "Mix")
        val saved = PlaylistEntity(id = "PL1", title = "Mix")
        val local = LocalPlaylistEntity(id = 7, title = "Local")

        val data =
            libraryDataOf(
                youTubePlaylists = listOf(youtube),
                localPlaylists = listOf(local),
                savedCollections = listOf(saved),
                recentlyAdded = listOf(saved),
            )

        assertEquals(2, data.playlists.size)
        assertEquals(listOf("PL1", "local:7"), data.playlists.map { it.id })
    }

    @Test
    fun `albums are kept out of the playlist filter even when saved as a collection`() {
        val album = album(id = "MPRE1", title = "Record")

        val data =
            libraryDataOf(
                youTubePlaylists = emptyList(),
                localPlaylists = emptyList(),
                savedCollections = listOf(album),
                recentlyAdded = listOf(album),
            )

        assertTrue(data.playlists.isEmpty())
        assertEquals(1, data.albums.size)
        assertEquals(MediaKind.ALBUM, data.albums.first().kind)
        assertEquals("Record", data.albums.first().title)
    }

    @Test
    fun `artists and songs only come from the recently added feed`() {
        val artist = ArtistEntity(channelId = "UC1", name = "The Band", thumbnails = "a.jpg")
        val song = song(id = "v1", title = "Track", downloaded = true)

        val data =
            libraryDataOf(
                youTubePlaylists = emptyList(),
                localPlaylists = emptyList(),
                savedCollections = emptyList(),
                recentlyAdded = listOf(artist, song),
            )

        assertEquals(1, data.artists.size)
        assertEquals(MediaKind.ARTIST, data.artists.first().kind)
        assertEquals(1, data.songs.size)
        assertEquals("v1", data.songs.first().id)
        assertEquals(185, data.songs.first().durationSeconds)
        assertEquals("3:05", data.songs.first().timeLabel)
        assertTrue(data.songs.first().downloaded)
        assertTrue(data.songs.first().explicit)
    }

    @Test
    fun `songs merge the all-songs source with recently added without duplicates`() {
        val recentSong = song(id = "v1", title = "Recent", downloaded = false)
        val olderSong = song(id = "v2", title = "Older", downloaded = true)

        val data =
            libraryDataOf(
                youTubePlaylists = emptyList(),
                localPlaylists = emptyList(),
                savedCollections = emptyList(),
                recentlyAdded = listOf(recentSong),
                allSongs = listOf(olderSong, recentSong),
            )

        assertEquals(listOf("v2", "v1"), data.songs.map { it.id })
        assertEquals("Older", data.songs.first().title)
        assertTrue(data.songs.first().downloaded)
    }

    @Test
    fun `artists merge followed artists with recently added without duplicates`() {
        val followed = ArtistEntity(channelId = "UC1", name = "Followed Band", thumbnails = "f.jpg")
        val recent = ArtistEntity(channelId = "UC2", name = "Recent Act", thumbnails = "r.jpg")

        val data =
            libraryDataOf(
                youTubePlaylists = emptyList(),
                localPlaylists = emptyList(),
                savedCollections = emptyList(),
                recentlyAdded = listOf(recent, followed),
                followedArtists = listOf(followed),
            )

        assertEquals(listOf("UC1", "UC2"), data.artists.map { it.id })
        assertEquals(MediaKind.ARTIST, data.artists.first().kind)
    }

    @Test
    fun `offline merges downloaded songs with local tracks without duplicating`() {
        val downloadedSong = song(id = "v1", title = "Saved", downloaded = true)
        val streamingSong = song(id = "v2", title = "Streaming", downloaded = false)
        val localTrack =
            com.maxrave.simpmusic.ui.media.MediaTrack(
                id = "content://media/external/audio/media/42",
                title = "Local File",
                downloaded = true,
            )

        val data =
            libraryDataOf(
                youTubePlaylists = emptyList(),
                localPlaylists = emptyList(),
                savedCollections = emptyList(),
                recentlyAdded = listOf(downloadedSong, streamingSong, downloadedSong),
                localSongs = listOf(localTrack, localTrack),
            )

        assertEquals(listOf("v1", "content://media/external/audio/media/42"), data.offline.map { it.id })
        assertEquals(listOf("v1", "v2"), data.songs.map { it.id })
    }

    private fun playlistsResult(
        id: String,
        title: String,
    ) = PlaylistsResult(
        author = "Author",
        browseId = id,
        category = "",
        itemCount = "10",
        resultType = "Playlist",
        thumbnails = listOf(Thumbnail(height = 100, url = "small.jpg", width = 100), Thumbnail(height = 400, url = "large.jpg", width = 400)),
        title = title,
    )

    private fun album(
        id: String,
        title: String,
    ) = AlbumEntity(
        browseId = id,
        audioPlaylistId = "OLAK5uy_$id",
        description = "",
        duration = "30:00",
        durationSeconds = 1800,
        thumbnails = "album.jpg",
        title = title,
        trackCount = 10,
        type = "Album",
        year = "2026",
    )

    private fun song(
        id: String,
        title: String,
        downloaded: Boolean,
    ) = SongEntity(
        videoId = id,
        duration = "3:05",
        durationSeconds = 185,
        isAvailable = true,
        isExplicit = true,
        likeStatus = "LIKE",
        title = title,
        videoType = "MUSIC_VIDEO_TYPE_ATV",
        category = null,
        resultType = "song",
        downloadState = if (downloaded) DownloadState.STATE_DOWNLOADED else DownloadState.STATE_NOT_DOWNLOADED,
    )
}
