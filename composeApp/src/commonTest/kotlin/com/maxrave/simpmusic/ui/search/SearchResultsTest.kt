package com.maxrave.simpmusic.ui.search

import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaKind
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.octave.SearchFilter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchResultsTest {
    private fun card(id: String, kind: MediaKind) = MediaCard(id = id, title = id, kind = kind)

    private val results =
        SearchResults(
            songs = listOf(MediaTrack(id = "s", title = "Song")),
            albums = listOf(card("al", MediaKind.ALBUM)),
            artists = listOf(card("ar", MediaKind.ARTIST)),
            playlists = listOf(card("pl", MediaKind.PLAYLIST)),
        )

    @Test
    fun allKeepsEveryGroup() {
        assertEquals(results, results.filtered(SearchFilter.ALL))
    }

    @Test
    fun aSpecificFilterKeepsOnlyItsGroup() {
        val songs = results.filtered(SearchFilter.SONGS)
        assertEquals(1, songs.songs.size)
        assertTrue(songs.albums.isEmpty() && songs.artists.isEmpty() && songs.playlists.isEmpty())

        val albums = results.filtered(SearchFilter.ALBUMS)
        assertEquals(1, albums.albums.size)
        assertTrue(albums.songs.isEmpty())

        val artists = results.filtered(SearchFilter.ARTISTS)
        assertEquals(1, artists.artists.size)

        val playlists = results.filtered(SearchFilter.PLAYLISTS)
        assertEquals(1, playlists.playlists.size)
    }

    @Test
    fun countIsEveryResultInEveryGroup() {
        assertEquals(4, results.count)
        assertEquals(0, SearchResults().count)
    }

    @Test
    fun topResultPrefersAnAlbumThenAnArtistThenAPlaylist() {
        assertEquals("al", results.topResult()?.id)
        assertEquals("ar", results.copy(albums = emptyList()).topResult()?.id)
        assertEquals("pl", results.copy(albums = emptyList(), artists = emptyList()).topResult()?.id)
        assertNull(results.copy(albums = emptyList(), artists = emptyList(), playlists = emptyList()).topResult())
    }

    @Test
    fun emptinessIgnoresTheTopResultPreference() {
        assertTrue(SearchResults().isEmpty)
        assertTrue(!SearchResults(songs = results.songs).isEmpty)
    }
}
