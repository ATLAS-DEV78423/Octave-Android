package com.maxrave.simpmusic.ui.search

import com.maxrave.domain.data.model.browse.artist.ResultPlaylist
import com.maxrave.domain.data.model.home.chart.Artists
import com.maxrave.domain.data.model.home.chart.Chart
import com.maxrave.domain.data.model.home.chart.ChartItemPlaylist
import com.maxrave.domain.data.model.mood.Mood
import com.maxrave.domain.data.model.mood.MoodItem
import com.maxrave.domain.data.model.mood.MoodSection
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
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

    private fun resultPlaylist(id: String, title: String) = ResultPlaylist(
        id = id,
        author = "YouTube Music",
        thumbnails = listOf(
            Thumbnail(height = 100, url = "small.jpg", width = 100),
            Thumbnail(height = 400, url = "large.jpg", width = 400),
        ),
        title = title,
    )

    @Test
    fun chartCardsFlattenEveryShelfPlaylistOnce() {
        val chart = Chart(
            artists = Artists(itemArtists = arrayListOf(), playlist = ""),
            countries = null,
            listChartItem = listOf(
                ChartItemPlaylist(
                    title = "Top songs",
                    playlists = listOf(resultPlaylist("PL1", "Top 100"), resultPlaylist("PL2", "Viral 50")),
                ),
                ChartItemPlaylist(
                    title = "Trending",
                    playlists = listOf(resultPlaylist("PL2", "Viral 50"), resultPlaylist("PL3", "New")),
                ),
            ),
        )

        val cards = chart.toChartCards()

        assertEquals(listOf("PL1", "PL2", "PL3"), cards.map { it.id })
        assertTrue(cards.all { it.kind == MediaKind.PLAYLIST })
        assertEquals("large.jpg", cards.first().artworkUrl)
        assertEquals("YouTube Music", cards.first().subtitle)
    }

    @Test
    fun chartCardsAreEmptyWithoutAChart() {
        assertTrue((null as Chart?).toChartCards().isEmpty())
        assertTrue(
            Chart(artists = Artists(itemArtists = arrayListOf(), playlist = ""), countries = null, listChartItem = emptyList())
                .toChartCards()
                .isEmpty(),
        )
    }

    @Test
    fun genreCardsCarryTheirParamsPrefixedAndSectionTitle() {
        val mood = Mood(
            sections = listOf(
                MoodSection(
                    title = "Genres",
                    items = listOf(
                        MoodItem(title = "Rock", params = "ggRock", stripeColor = 0),
                        MoodItem(title = "Jazz", params = "ggJazz", stripeColor = 0),
                    ),
                ),
                MoodSection(
                    title = "Moods",
                    items = listOf(MoodItem(title = "Chill", params = "ggChill", stripeColor = 0)),
                ),
            ),
        )

        val cards = mood.toGenreCards(artworkByParams = mapOf("ggRock" to "rock.jpg"))

        assertEquals(listOf("genre:ggRock", "genre:ggJazz", "genre:ggChill"), cards.map { it.id })
        assertEquals(listOf("Rock", "Jazz", "Chill"), cards.map { it.title })
        assertEquals("Genres", cards.first().subtitle)
        assertEquals("rock.jpg", cards.first().artworkUrl)
        assertNull(cards[1].artworkUrl)
    }
}
