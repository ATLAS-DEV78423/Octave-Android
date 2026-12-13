package com.maxrave.simpmusic.ui.genre

import com.maxrave.domain.data.model.mood.moodmoments.Content
import com.maxrave.domain.data.model.mood.moodmoments.Item
import com.maxrave.domain.data.model.mood.moodmoments.MoodsMomentObject
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
import com.maxrave.simpmusic.ui.media.MediaKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GenreItemsTest {
    private fun thumbs() = listOf(
        Thumbnail(height = 100, url = "small.jpg", width = 100),
        Thumbnail(height = 400, url = "large.jpg", width = 400),
    )

    @Test
    fun `playlist entries become playlist cards in their shelf`() {
        val sections = MoodsMomentObject(
            endpoint = "",
            header = "Rock",
            params = "",
            items = listOf(
                Item(
                    header = "Playlists",
                    contents = listOf(
                        Content(playlistBrowseId = "PL1", subtitle = "Author", thumbnails = thumbs(), title = "Mix"),
                    ),
                ),
            ),
        ).toGenreSections()

        assertEquals(1, sections.size)
        assertEquals("Playlists", sections.first().title)
        val card = sections.first().cards.first()
        assertEquals(MediaKind.PLAYLIST, card.kind)
        assertEquals("PL1", card.id)
        assertEquals("large.jpg", card.artworkUrl)
    }

    @Test
    fun `song entries become song cards keyed by video id`() {
        val sections = MoodsMomentObject(
            endpoint = "",
            header = "Rock",
            params = "",
            items = listOf(
                Item(
                    header = "Songs",
                    contents = listOf(
                        Content(
                            playlistBrowseId = "",
                            subtitle = "The Band",
                            thumbnails = thumbs(),
                            title = "Anthem",
                            videoId = "v1",
                        ),
                    ),
                ),
            ),
        ).toGenreSections()

        val card = sections.first().cards.first()
        assertEquals(MediaKind.SONG, card.kind)
        assertEquals("v1", card.id)
        assertEquals("The Band", card.subtitle)
    }

    @Test
    fun `entries with neither id and empty shelves are dropped`() {
        val sections = MoodsMomentObject(
            endpoint = "",
            header = "Rock",
            params = "",
            items = listOf(
                Item(
                    header = "Empty",
                    contents = listOf(
                        Content(playlistBrowseId = "", subtitle = "", thumbnails = null, title = "Nowhere"),
                    ),
                ),
                Item(
                    header = "Playlists",
                    contents = listOf(
                        Content(playlistBrowseId = "PL1", subtitle = "", thumbnails = null, title = "Mix"),
                    ),
                ),
            ),
        ).toGenreSections()

        assertEquals(listOf("Playlists"), sections.map { it.title })
        assertTrue(sections.first().cards.single().subtitle == null)
    }
}
