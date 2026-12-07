package com.maxrave.simpmusic.ui.search

import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.octave.SearchFilter

/** Everything a submitted search returned, grouped the way §8.3 draws it. */
data class SearchResults(
    val songs: List<MediaTrack> = emptyList(),
    val albums: List<MediaCard> = emptyList(),
    val artists: List<MediaCard> = emptyList(),
    val playlists: List<MediaCard> = emptyList(),
) {
    val isEmpty: Boolean get() = count == 0

    val count: Int get() = songs.size + albums.size + artists.size + playlists.size

    /** A filter chip narrows the page to its own group; All keeps everything. */
    fun filtered(filter: SearchFilter): SearchResults =
        when (filter) {
            SearchFilter.ALL -> this
            SearchFilter.SONGS -> SearchResults(songs = songs)
            SearchFilter.ALBUMS -> SearchResults(albums = albums)
            SearchFilter.ARTISTS -> SearchResults(artists = artists)
            SearchFilter.PLAYLISTS -> SearchResults(playlists = playlists)
        }

    /** The big top-result card: album, then artist, then playlist. */
    fun topResult(): MediaCard? = albums.firstOrNull() ?: artists.firstOrNull() ?: playlists.firstOrNull()
}
