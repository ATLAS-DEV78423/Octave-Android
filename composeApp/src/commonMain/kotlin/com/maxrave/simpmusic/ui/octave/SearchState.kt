package com.maxrave.simpmusic.ui.octave

/** Result filters on the Search page (design spec §8.3). */
enum class SearchFilter {
    ALL,
    SONGS,
    ALBUMS,
    ARTISTS,
    PLAYLISTS,
}

/**
 * Search page state (§8): suggestions while typing, results only after the user
 * submits, and the query is saved to recents on submit rather than per keystroke.
 */
data class SearchUiState(
    val query: String = "",
    val submitted: Boolean = false,
    val filter: SearchFilter = SearchFilter.ALL,
    val recents: List<String> = emptyList(),
) {
    val showSuggestions: Boolean get() = query.isNotBlank() && !submitted

    fun typing(value: String): SearchUiState = copy(query = value, submitted = false)

    fun submit(): SearchUiState {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return this
        return copy(
            query = trimmed,
            submitted = true,
            recents = (listOf(trimmed) + recents.filter { it != trimmed }).take(MAX_RECENTS),
        )
    }

    fun clear(): SearchUiState = copy(query = "", submitted = false)

    fun withFilter(value: SearchFilter): SearchUiState = copy(filter = value)

    fun forget(value: String): SearchUiState = copy(recents = recents.filter { it != value })

    companion object {
        const val MAX_RECENTS = 10
    }
}
