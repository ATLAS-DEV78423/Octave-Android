package com.maxrave.simpmusic.ui.octave

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class SearchStateTest {
    @Test
    fun startsIdle() {
        val state = SearchUiState()
        assertFalse(state.submitted)
        assertTrue(state.showSuggestions.not())
        assertEquals(SearchFilter.ALL, state.filter)
    }

    @Test
    fun typingDoesNotSubmit() {
        val state = SearchUiState().typing("daft")
        assertEquals("daft", state.query)
        assertFalse(state.submitted)
        assertTrue(state.showSuggestions)
    }

    @Test
    fun submitStoresTheQueryOnceAndShowsResults() {
        val state = SearchUiState().typing("daft punk").submit()
        assertTrue(state.submitted)
        assertEquals(listOf("daft punk"), state.recents)
    }

    @Test
    fun blankSubmitChangesNothing() {
        val state = SearchUiState().typing("   ")
        assertSame(state, state.submit())
    }

    @Test
    fun recentsAreDedupedAndMostRecentFirst() {
        var state = SearchUiState()
        state = state.typing("a").submit().clear().typing("b").submit().clear().typing("a").submit()
        assertEquals(listOf("a", "b"), state.recents)
    }

    @Test
    fun recentsAreCappedAtTen() {
        var state = SearchUiState()
        (1..12).forEach { index ->
            state = state.clear().typing("query-$index").submit()
        }
        assertEquals(10, state.recents.size)
        assertEquals("query-12", state.recents.first())
    }

    @Test
    fun clearingGoesBackToIdleButKeepsRecents() {
        val submitted = SearchUiState().typing("kanye").submit()
        val cleared = submitted.clear()
        assertFalse(cleared.submitted)
        assertEquals("", cleared.query)
        assertEquals(listOf("kanye"), cleared.recents)
    }

    @Test
    fun switchingFilterKeepsTheQueryAndResults() {
        val filtered = SearchUiState().typing("kanye").submit().withFilter(SearchFilter.ALBUMS)
        assertTrue(filtered.submitted)
        assertEquals("kanye", filtered.query)
        assertEquals(SearchFilter.ALBUMS, filtered.filter)
    }

    @Test
    fun forgettingARecentRemovesOnlyThatOne() {
        var state = SearchUiState()
        state = state.typing("a").submit().clear().typing("b").submit()
        assertEquals(listOf("b", "a"), state.recents)
        assertEquals(listOf("a"), state.forget("b").recents)
        assertEquals(listOf("b", "a"), state.forget("unknown").recents)
    }
}
