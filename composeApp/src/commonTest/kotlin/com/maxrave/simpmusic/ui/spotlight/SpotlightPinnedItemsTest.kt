package com.maxrave.simpmusic.ui.spotlight

import com.maxrave.domain.data.entities.AlbumEntity
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpotlightPinnedItemsTest {
    @Test
    fun `liked album becomes an album card with its artist and cover`() {
        val items =
            listOf(
                album(id = "MPRE1", title = "Record", artist = "The Band", cover = "album.jpg"),
            ).toPinnedSpotlightItems()

        assertEquals(1, items.size)
        assertEquals(SpotlightKind.ALBUM, items.first().kind)
        assertEquals("MPRE1", items.first().browseId)
        assertEquals("OLAK5uy_MPRE1", items.first().playlistId)
        assertEquals("The Band", items.first().subtitle)
        assertEquals("album.jpg", items.first().coverUrl)
    }

    @Test
    fun `liked playlist and local playlist become playlist cards`() {
        val items =
            listOf(
                PlaylistEntity(id = "PL1", title = "Mix", author = "Author", thumbnails = "mix.jpg"),
                LocalPlaylistEntity(id = 7, title = "Local", thumbnail = "local.jpg"),
            ).toPinnedSpotlightItems()

        assertEquals(listOf("PL1", "local:7"), items.map { it.playlistId })
        assertTrue(items.all { it.kind == SpotlightKind.PLAYLIST })
        assertEquals("Author", items.first().subtitle)
        assertEquals("mix.jpg", items.first().coverUrl)
    }

    @Test
    fun `search-result playlist in the saved collections becomes a playlist card`() {
        val items =
            listOf(
                PlaylistsResult(
                    author = "Author",
                    browseId = "PL9",
                    category = "",
                    itemCount = "3",
                    resultType = "Playlist",
                    thumbnails = listOf(Thumbnail(height = 100, url = "small.jpg", width = 100), Thumbnail(height = 400, url = "large.jpg", width = 400)),
                    title = "Found",
                ),
            ).toPinnedSpotlightItems()

        assertEquals("PL9", items.first().playlistId)
        assertEquals("large.jpg", items.first().coverUrl)
    }

    @Test
    fun `blank ids are dropped and duplicates keep one card`() {
        val album = album(id = "MPRE1", title = "Record")
        val items =
            listOf(
                album,
                album,
                album(id = "", title = "No id"),
                PlaylistEntity(id = "", title = "No id"),
            ).toPinnedSpotlightItems()

        assertEquals(1, items.size)
        assertEquals("MPRE1", items.first().id)
    }

    @Test
    fun `the stack is capped at twenty cards`() {
        val items = (1..25).map { album(id = "A$it", title = "T$it") }.toPinnedSpotlightItems()

        assertEquals(MAX_CARDS, items.size)
    }

    private fun album(
        id: String,
        title: String,
        artist: String? = null,
        cover: String? = null,
    ) = AlbumEntity(
        browseId = id,
        artistName = artist?.let { listOf(it) },
        audioPlaylistId = "OLAK5uy_$id",
        description = "",
        duration = "30:00",
        durationSeconds = 1800,
        thumbnails = cover,
        title = title,
        trackCount = 10,
        type = "Album",
        year = "2026",
    )
}
