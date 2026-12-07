package com.maxrave.simpmusic.ui.home

import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.searchResult.songs.Album
import com.maxrave.domain.data.model.searchResult.songs.Artist
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HomeSectionsTest {
    private fun card(
        title: String = "Card",
        browseId: String? = null,
        playlistId: String? = null,
        videoId: String? = null,
        album: Album? = null,
        artists: List<Artist>? = null,
        description: String? = null,
        thumbnails: List<Thumbnail> = emptyList(),
    ) = Content(
        album = album,
        artists = artists,
        description = description,
        isExplicit = null,
        playlistId = playlistId,
        browseId = browseId,
        thumbnails = thumbnails,
        title = title,
        videoId = videoId,
        views = null,
    )

    private fun shelf(
        title: String = "Shelf",
        subtitle: String? = null,
        contents: List<Content?> = emptyList(),
        more: HomeItem.MoreEndpoint? = null,
    ) = HomeItem(contents = contents, title = title, subtitle = subtitle, moreEndpoint = more)

    @Test
    fun greetingFollowsTheTimeOfDay() {
        assertEquals("Good night", greetingFor(0))
        assertEquals("Good night", greetingFor(5))
        assertEquals("Good morning", greetingFor(6))
        assertEquals("Good morning", greetingFor(12))
        assertEquals("Good afternoon", greetingFor(13))
        assertEquals("Good afternoon", greetingFor(17))
        assertEquals("Good evening", greetingFor(18))
        assertEquals("Good evening", greetingFor(23))
        assertEquals("Good night", greetingFor(24))
    }

    @Test
    fun anAlbumCardKeepsItsBrowseIdKindCoverAndArtist() {
        val section =
            listOf(
                shelf(
                    contents =
                        listOf(
                            card(
                                title = "OK Computer",
                                browseId = "MPREb_album",
                                album = Album(id = "MPREb_album", name = "OK Computer"),
                                artists = listOf(Artist(id = "a1", name = "Radiohead")),
                                thumbnails =
                                    listOf(
                                        Thumbnail(height = 60, url = "small", width = 60),
                                        Thumbnail(height = 600, url = "large", width = 600),
                                    ),
                            ),
                        ),
                ),
            ).toHomeSections()

        val album = section.single().cards.single()
        assertEquals("MPREb_album", album.id)
        assertEquals(HomeCardKind.ALBUM, album.kind)
        assertEquals("large", album.coverUrl)
        assertEquals("Radiohead", album.subtitle)
        assertEquals("MPREb_album", album.browseId)
    }

    @Test
    fun aPlaylistCardUsesThePlaylistId() {
        val playlist =
            listOf(shelf(contents = listOf(card(title = "Mix", playlistId = "PL123"))))
                .toHomeSections()
                .single()
                .cards
                .single()

        assertEquals("PL123", playlist.id)
        assertEquals(HomeCardKind.PLAYLIST, playlist.kind)
        assertEquals("PL123", playlist.playlistId)
    }

    @Test
    fun aSongCardFallsBackToTheVideoId() {
        val song =
            listOf(shelf(contents = listOf(card(title = "Weird Fishes", videoId = "vid1"))))
                .toHomeSections()
                .single()
                .cards
                .single()

        assertEquals("vid1", song.id)
        assertEquals(HomeCardKind.SONG, song.kind)
    }

    @Test
    fun anArtistCardHasNoPlayableIdButKeepsItsBrowseId() {
        val artist =
            listOf(
                shelf(
                    contents =
                        listOf(
                            card(
                                title = "Radiohead",
                                browseId = "UC_artist",
                                artists = listOf(Artist(id = null, name = "Radiohead")),
                            ),
                        ),
                ),
            ).toHomeSections()
                .single()
                .cards
                .single()

        assertEquals(HomeCardKind.ARTIST, artist.kind)
        assertEquals("UC_artist", artist.browseId)
        assertNull(artist.playlistId)
    }

    @Test
    fun descriptionBecomesTheSubtitleWhenThereIsNoArtist() {
        val section =
            listOf(
                shelf(
                    contents = listOf(card(title = "Playlist", playlistId = "PL1", description = "For late nights")),
                ),
            ).toHomeSections()

        assertEquals("For late nights", section.single().cards.single().subtitle)
    }

    @Test
    fun aBlankSubtitleIsDropped() {
        val section =
            listOf(
                shelf(contents = listOf(card(title = "Playlist", playlistId = "PL1", description = "  "))),
            ).toHomeSections()

        assertNull(section.single().cards.single().subtitle)
    }

    @Test
    fun cardsWithNoUsableIdAndNullContentsAreDropped() {
        val section =
            listOf(
                shelf(
                    contents =
                        listOf(
                            null,
                            card(title = "Nothing to open"),
                            card(title = "Real", playlistId = "PL1"),
                        ),
                ),
            ).toHomeSections()

        assertEquals(listOf("Real"), section.single().cards.map { it.title })
    }

    @Test
    fun aShelfWithNoUsableCardsIsDropped() {
        val sections =
            listOf(
                shelf(title = "Empty", contents = listOf(null, card(title = "No id"))),
                shelf(title = "Real", contents = listOf(card(title = "Song", videoId = "v1"))),
            ).toHomeSections()

        assertEquals(listOf("Real"), sections.map { it.title })
    }

    @Test
    fun duplicateCardsInsideAShelfAreKeptOnce() {
        val section =
            listOf(
                shelf(
                    contents =
                        listOf(
                            card(title = "One", playlistId = "PL1"),
                            card(title = "One again", playlistId = "PL1"),
                        ),
                ),
            ).toHomeSections()

        assertEquals(1, section.single().cards.size)
        assertEquals("One", section.single().cards.single().title)
    }

    @Test
    fun aShelfIsCappedAtTheCardLimit() {
        val section =
            listOf(
                shelf(contents = (1..20).map { card(title = "Song $it", videoId = "v$it") }),
            ).toHomeSections(maxCards = 5)

        assertEquals(5, section.single().cards.size)
        assertEquals("Song 5", section.single().cards.last().title)
    }

    @Test
    fun theMoreEndpointSurvivesAsABrowseId() {
        val section =
            listOf(
                shelf(
                    contents = listOf(card(title = "Song", videoId = "v1")),
                    more = HomeItem.MoreEndpoint(browseId = "FEmusic_more"),
                ),
            ).toHomeSections()

        assertEquals("FEmusic_more", section.single().moreBrowseId)
    }

    @Test
    fun shelfTitleAndSubtitleAreKept() {
        val section =
            listOf(
                shelf(
                    title = "Made for you",
                    subtitle = "Picked for your taste",
                    contents = listOf(card(title = "Song", videoId = "v1")),
                ),
            ).toHomeSections()

        assertEquals("Made for you", section.single().title)
        assertEquals("Picked for your taste", section.single().subtitle)
    }

    @Test
    fun anEmptyFeedProducesNoSections() {
        assertTrue(emptyList<HomeItem>().toHomeSections().isEmpty())
    }
}
