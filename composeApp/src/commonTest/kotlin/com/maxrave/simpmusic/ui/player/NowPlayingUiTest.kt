package com.maxrave.simpmusic.ui.player

import com.maxrave.simpmusic.ui.media.MediaTrack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NowPlayingUiTest {
    private fun state(
        positionMs: Long = 0,
        durationMs: Long = 0,
        lyrics: List<LyricLine> = emptyList(),
    ) = NowPlayingUi(
        title = "Weird Fishes",
        artist = "Radiohead",
        artworkUrl = null,
        positionMs = positionMs,
        durationMs = durationMs,
        lyrics = lyrics,
    )

    @Test
    fun progressIsAClampedFractionOfTheTrack() {
        assertEquals(0f, progressFraction(0, 0))
        assertEquals(0f, progressFraction(1_000, 0))
        assertEquals(0.25f, progressFraction(30_000, 120_000))
        assertEquals(1f, progressFraction(200_000, 120_000))
        assertEquals(0f, progressFraction(-5_000, 120_000))
    }

    @Test
    fun labelsReadLikeATimeLine() {
        val playing = state(positionMs = 30_000, durationMs = 120_000)
        assertEquals("0:30", playing.elapsedLabel)
        assertEquals("2:00", playing.durationLabel)
        assertEquals("-1:30", playing.remainingLabel)
    }

    @Test
    fun anUnknownLengthHasNoLabels() {
        val unknown = state(positionMs = 10_000)
        assertEquals("", unknown.durationLabel)
        assertEquals("", unknown.remainingLabel)
    }

    @Test
    fun theActiveLyricIsTheLastLineThatHasStarted() {
        val lines =
            listOf(
                LyricLine(2_000, "first"),
                LyricLine(10_000, "second"),
                LyricLine(20_000, "third"),
            )
        assertEquals(-1, activeLyricIndex(lines, 1_000))
        assertEquals(0, activeLyricIndex(lines, 2_000))
        assertEquals(0, activeLyricIndex(lines, 9_999))
        assertEquals(1, activeLyricIndex(lines, 10_000))
        assertEquals(2, activeLyricIndex(lines, 60_000))
        assertEquals(-1, activeLyricIndex(emptyList(), 5_000))
    }

    @Test
    fun theQueueShowsWhatPlaysNextAndCanDropEntries() {
        val queue =
            QueueUi(
                current = MediaTrack(id = "now", title = "Now"),
                next = listOf(MediaTrack(id = "n1", title = "One"), MediaTrack(id = "n2", title = "Two")),
            )
        assertEquals(listOf("n1", "n2"), queue.next.map { it.id })
        assertEquals(listOf("n2"), queue.without("n1").next.map { it.id })
        assertTrue(queue.without("n1").without("n2").next.isEmpty())
        assertFalse(queue.isEmpty)
    }

    @Test
    fun thePlayStateIsExplicit() {
        assertFalse(state().isPlaying)
        assertTrue(state().copy(isPlaying = true).isPlaying)
    }
}
