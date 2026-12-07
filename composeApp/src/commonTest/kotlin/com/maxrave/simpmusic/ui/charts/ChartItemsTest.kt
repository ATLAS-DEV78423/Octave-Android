package com.maxrave.simpmusic.ui.charts

import com.maxrave.simpmusic.ui.media.MediaTrack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChartItemsTest {
    private fun entry(rank: Int, previous: Int?) =
        ChartEntry(rank = rank, previousRank = previous, track = MediaTrack(id = "t$rank", title = "Track $rank"))

    @Test
    fun aTrackWithoutAPreviousRankIsNew() {
        assertEquals(ChartMovement.NEW, entry(1, null).movement)
    }

    @Test
    fun aSmallerRankThanBeforeMovedUp() {
        assertEquals(ChartMovement.UP, entry(3, 5).movement)
    }

    @Test
    fun aLargerRankThanBeforeMovedDown() {
        assertEquals(ChartMovement.DOWN, entry(5, 3).movement)
    }

    @Test
    fun theSameRankDidNotMove() {
        assertEquals(ChartMovement.STEADY, entry(4, 4).movement)
    }

    @Test
    fun aChartWithNoEntriesIsEmpty() {
        assertTrue(ChartUi(title = "Top Songs").isEmpty)
        val one = ChartUi(title = "Top Songs", entries = listOf(entry(1, null)))
        assertTrue(!one.isEmpty)
        assertEquals(1, one.entries.size)
    }
}
