package com.maxrave.simpmusic.ui.library

import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaKind
import com.maxrave.simpmusic.ui.media.MediaTrack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class LibrarySectionsTest {
    private fun card(id: String, title: String) = MediaCard(id = id, title = title, kind = MediaKind.PLAYLIST)

    private fun track(id: String, title: String, downloaded: Boolean = false) =
        MediaTrack(id = id, title = title, downloaded = downloaded)

    private val data =
        LibraryData(
            playlists = listOf(card("p1", "zzz"), card("p2", "Alpha")),
            albums = listOf(card("a1", "Kid A")),
            artists = listOf(card("r1", "Radiohead")),
            songs =
                listOf(
                    track("s1", "Weird Fishes"),
                    track("s2", "Everything In Its Right Place", downloaded = true),
                ),
        )

    @Test
    fun eachFilterReadsItsOwnList() {
        assertEquals(listOf("zzz", "Alpha"), data.content(LibraryFilter.PLAYLISTS).cardTitles())
        assertEquals(listOf("Kid A"), data.content(LibraryFilter.ALBUMS).cardTitles())
        assertEquals(listOf("Radiohead"), data.content(LibraryFilter.ARTISTS).cardTitles())
        assertEquals(2, assertIs<LibraryContent.Tracks>(data.content(LibraryFilter.SONGS)).items.size)
    }

    @Test
    fun downloadedIsSongsTheUserSavedOffline() {
        val downloaded = assertIs<LibraryContent.Tracks>(data.content(LibraryFilter.DOWNLOADED))
        assertEquals(listOf("s2"), downloaded.items.map { it.id })
    }

    @Test
    fun offlineReadsItsOwnMergedList() {
        val merged =
            LibraryData(
                songs = listOf(track("s1", "Streaming"), track("s2", "Saved", downloaded = true)),
                offline =
                    listOf(
                        track("s2", "Saved", downloaded = true),
                        track("content://music/x.mp3", "Local File", downloaded = true),
                    ),
            )

        val offline = assertIs<LibraryContent.Tracks>(merged.content(LibraryFilter.OFFLINE))
        assertEquals(listOf("s2", "content://music/x.mp3"), offline.items.map { it.id })
        assertEquals("Offline", LibraryFilter.OFFLINE.label)
    }

    @Test
    fun filtersHaveAppleStyleLabels() {
        assertEquals("Playlists", LibraryFilter.PLAYLISTS.label)
        assertEquals("Albums", LibraryFilter.ALBUMS.label)
        assertEquals("Artists", LibraryFilter.ARTISTS.label)
        assertEquals("Songs", LibraryFilter.SONGS.label)
        assertEquals("Downloaded", LibraryFilter.DOWNLOADED.label)
    }

    @Test
    fun cardsAlphabetiseIgnoringCase() {
        val sorted = data.content(LibraryFilter.PLAYLISTS).sortedAlphabetically()
        assertEquals(listOf("Alpha", "zzz"), sorted.cardTitles())
        val reversed = data.content(LibraryFilter.PLAYLISTS).sortedAlphabetically(descending = true)
        assertEquals(listOf("zzz", "Alpha"), reversed.cardTitles())
    }

    @Test
    fun tracksAlphabetiseToo() {
        val sorted = data.content(LibraryFilter.SONGS).sortedAlphabetically()
        assertEquals(
            listOf("Everything In Its Right Place", "Weird Fishes"),
            assertIs<LibraryContent.Tracks>(sorted).items.map { it.title },
        )
    }

    @Test
    fun anEmptyLibraryHasEmptyContentForEveryFilter() {
        LibraryFilter.entries.forEach {
            val content = LibraryData().content(it)
            assertTrue(content.isEmpty)
        }
    }
}

private fun LibraryContent.cardTitles(): List<String> = assertIs<LibraryContent.Cards>(this).items.map { it.title }
