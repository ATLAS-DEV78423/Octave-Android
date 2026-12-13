package com.maxrave.simpmusic.ui.library

import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaTrack

/** Library filter chips (design spec §9), plus Offline: downloads and local files together. */
enum class LibraryFilter { PLAYLISTS, ALBUMS, ARTISTS, SONGS, DOWNLOADED, OFFLINE }

val LibraryFilter.label: String
    get() =
        when (this) {
            LibraryFilter.PLAYLISTS -> "Playlists"
            LibraryFilter.ALBUMS -> "Albums"
            LibraryFilter.ARTISTS -> "Artists"
            LibraryFilter.SONGS -> "Songs"
            LibraryFilter.DOWNLOADED -> "Downloaded"
            LibraryFilter.OFFLINE -> "Offline"
        }

/** Everything the Library page can show, already split by kind. */
data class LibraryData(
    val playlists: List<MediaCard> = emptyList(),
    val albums: List<MediaCard> = emptyList(),
    val artists: List<MediaCard> = emptyList(),
    val songs: List<MediaTrack> = emptyList(),
    val offline: List<MediaTrack> = emptyList(),
)

/** A filter shows either square cards or track rows. */
sealed interface LibraryContent {
    data class Cards(val items: List<MediaCard>) : LibraryContent

    data class Tracks(val items: List<MediaTrack>) : LibraryContent

    val isEmpty: Boolean
        get() =
            when (this) {
                is Cards -> items.isEmpty()
                is Tracks -> items.isEmpty()
            }
}

/** Downloaded means the songs the user saved offline, not every song. Offline merges those with local files. */
fun LibraryData.content(filter: LibraryFilter): LibraryContent =
    when (filter) {
        LibraryFilter.PLAYLISTS -> LibraryContent.Cards(playlists)
        LibraryFilter.ALBUMS -> LibraryContent.Cards(albums)
        LibraryFilter.ARTISTS -> LibraryContent.Cards(artists)
        LibraryFilter.SONGS -> LibraryContent.Tracks(songs)
        LibraryFilter.DOWNLOADED -> LibraryContent.Tracks(songs.filter { it.downloaded })
        LibraryFilter.OFFLINE -> LibraryContent.Tracks(offline)
    }

/** A–Z by title ignoring case; the sort menu's descending option flips it. */
fun LibraryContent.sortedAlphabetically(descending: Boolean = false): LibraryContent {
    val byTitle = compareBy<MediaCard> { it.title.lowercase() }
    return when (this) {
        is LibraryContent.Cards ->
            LibraryContent.Cards(
                if (descending) items.sortedWith(byTitle).reversed() else items.sortedWith(byTitle),
            )

        is LibraryContent.Tracks -> {
            val tracks = compareBy<MediaTrack> { it.title.lowercase() }
            LibraryContent.Tracks(
                if (descending) items.sortedWith(tracks).reversed() else items.sortedWith(tracks),
            )
        }
    }
}
