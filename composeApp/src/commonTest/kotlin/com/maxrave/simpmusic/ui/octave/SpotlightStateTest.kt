package com.maxrave.simpmusic.ui.octave

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpotlightStateTest {
    private fun state(count: Int = 5) = SpotlightStackState(segment = SpotlightSegment.FOR_YOU, index = 0, count = count)

    @Test
    fun startsOnTheFirstCard() {
        assertEquals(0, state().index)
        assertTrue(state().isAtStart)
    }

    @Test
    fun nextMovesOneCardAndStopsAtTheEnd() {
        val moved = state().next()
        assertEquals(1, moved.index)
        var tail = state(count = 2)
        tail = tail.next().next()
        assertEquals(1, tail.index)
        assertTrue(tail.isAtEnd)
    }

    @Test
    fun previousMovesBackAndStopsAtTheStart() {
        val back = state().next().previous()
        assertEquals(0, back.index)
        assertEquals(0, state().previous().index)
    }

    @Test
    fun switchingSegmentResetsToTheFirstCard() {
        val moved = state().next().next().select(SpotlightSegment.NEW_RELEASES)
        assertEquals(SpotlightSegment.NEW_RELEASES, moved.segment)
        assertEquals(0, moved.index)
    }

    @Test
    fun reselectingTheSameSegmentKeepsTheCard() {
        val moved = state().next().select(SpotlightSegment.FOR_YOU)
        assertEquals(1, moved.index)
    }

    @Test
    fun anEmptyFeedIsAtTheEndAndCannotAdvance() {
        val empty = state(count = 0)
        assertTrue(empty.isAtEnd)
        assertEquals(0, empty.next().index)
    }

    @Test
    fun countLabelReadsHumanFirst() {
        assertEquals("1 / 5", state(count = 5).label)
        assertEquals("2 / 5", state(count = 5).next().label)
        assertEquals("", state(count = 0).label)
    }
}
