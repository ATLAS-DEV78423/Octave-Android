package com.maxrave.simpmusic.ui.local

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.assertContains

class LocalMusicUiTest {
    @Test
    fun `unchanged files keep their cached tags and artwork`() {
        val old =
            LocalTrack(
                uri = "content://music/a.mp3",
                title = "Cached title",
                artist = "Cached artist",
                artworkUri = "file:///covers/a.jpg",
                sizeBytes = 10,
                modifiedAt = 100,
            )
        val fresh = old.copy(title = "Display name", artist = null, album = "Fresh album")

        val merged = mergeScanned(previous = listOf(old), scanned = listOf(fresh))

        assertEquals(1, merged.size)
        assertEquals("Cached title", merged.first().title)
        assertEquals("Cached artist", merged.first().artist)
        assertEquals("Fresh album", merged.first().album)
        assertEquals("file:///covers/a.jpg", merged.first().artworkUri)
    }

    @Test
    fun `a changed file is re-tagged and a removed file is dropped`() {
        val old =
            LocalTrack(
                uri = "content://music/a.mp3",
                title = "Old",
                sizeBytes = 10,
                modifiedAt = 100,
            )
        val changed = old.copy(title = "New", sizeBytes = 11, modifiedAt = 200)
        val gone = old.copy(uri = "content://music/gone.mp3")

        val merged = mergeScanned(previous = listOf(old, gone), scanned = listOf(changed))

        assertEquals(listOf("New"), merged.map { it.title })
    }

    @Test
    fun `playback order is album then track number then title`() {
        val a = track("b.mp3", "B-side", album = "Record", number = 2)
        val b = track("a.mp3", "Opening", album = "Record", number = 1)
        val c = track("c.mp3", "Another record", album = "AAA", number = 9)
        val d = track("d.mp3", "No album")

        val sorted = sortedForPlayback(listOf(a, b, c, d))

        assertEquals(listOf("Another record", "Opening", "B-side", "No album"), sorted.map { it.title })
    }

    @Test
    fun `a row and its queue item carry the file URI and artwork`() {
        val file =
            LocalTrack(
                uri = "content://music/a.mp3",
                title = "Song",
                artist = "Artist",
                album = "Album",
                durationSeconds = 65,
                artworkUri = "file:///covers/a.jpg",
                sizeBytes = 1,
                modifiedAt = 1,
            )

        val row = file.toMediaTrack()
        assertEquals("content://music/a.mp3", row.id)
        assertEquals("1:05", row.timeLabel)
        assertEquals("Artist · Album", row.subtitle)
        assertTrue(row.downloaded)

        val queue = file.toQueueTrack()
        assertEquals("content://music/a.mp3", queue.videoId)
        assertEquals(listOf("file:///covers/a.jpg"), queue.thumbnails?.map { it.url })
        assertEquals("Album", queue.album?.name)
        assertEquals("Artist", queue.artists?.first()?.name)
        assertEquals(65, queue.durationSeconds)
    }

    @Test
    fun `a file without a tag falls back to Unknown artist and no album`() {
        val queue = track("c.mp3", "Untitled").toQueueTrack()

        assertEquals("Unknown artist", queue.artists?.first()?.name)
        assertNull(queue.album)
        assertContains(queue.videoId, "content://music/c.mp3")
    }

    @Test
    fun `total duration is blank when nothing knows its length`() {
        assertEquals("", totalDurationLabel(listOf(track("a.mp3", "A", duration = null))))
        assertEquals("3:05", totalDurationLabel(listOf(track("a.mp3", "A", duration = 185))))
    }

    private fun track(
        file: String,
        title: String,
        album: String? = null,
        number: Int? = null,
        duration: Int? = null,
    ) = LocalTrack(
        uri = "content://music/$file",
        title = title,
        album = album,
        trackNumber = number,
        durationSeconds = duration,
        sizeBytes = 1,
        modifiedAt = 1,
    )
}
