package com.maxrave.simpmusic.ui.media

import kotlin.test.Test
import kotlin.test.assertEquals

class MediaUiTest {
    private fun track(seconds: Int?) = MediaTrack(id = "t", title = "T", durationSeconds = seconds)

    @Test
    fun anUnknownDurationHasNoLabel() {
        assertEquals("", timeLabel(null))
        assertEquals("", timeLabel(-1))
    }

    @Test
    fun lengthsUseMinutesAndSeconds() {
        assertEquals("0:00", timeLabel(0))
        assertEquals("0:45", timeLabel(45))
        assertEquals("3:45", timeLabel(225))
        assertEquals("59:59", timeLabel(3599))
    }

    @Test
    fun lengthsOverAnHourReadAsHours() {
        assertEquals("1:00:00", timeLabel(3600))
        assertEquals("1:02:05", timeLabel(3725))
    }

    @Test
    fun aTrackWithoutDurationShowsNoTime() {
        val track = MediaTrack(id = "t", title = "T")
        assertEquals("", track.timeLabel)
    }

    @Test
    fun aTrackKeepsItsExplicitAndDownloadedFlags() {
        val track = MediaTrack(id = "t", title = "T", explicit = true, downloaded = true)
        assertEquals(true, track.explicit)
        assertEquals(true, track.downloaded)
    }

    @Test
    fun totalTimeAddsKnownDurationsAndIgnoresUnknownOnes() {
        assertEquals("", totalTimeLabel(emptyList()))
        assertEquals("", totalTimeLabel(listOf(track(null), track(null))))
        assertEquals("6:00", totalTimeLabel(listOf(track(225), track(135), track(null))))
        assertEquals("1:00:00", totalTimeLabel(listOf(track(3600))))
    }
}
