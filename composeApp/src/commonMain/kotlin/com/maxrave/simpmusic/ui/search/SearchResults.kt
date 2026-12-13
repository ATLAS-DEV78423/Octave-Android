package com.maxrave.simpmusic.ui.search

import com.maxrave.domain.data.model.home.chart.Chart
import com.maxrave.domain.data.model.mood.Mood
import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaKind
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

/** Prefix marking a Search-idle genre tile's id as mood params, not a browse/playlist id. */
const val GENRE_ID_PREFIX = "genre:"

/**
 * The idle Charts row: every chart playlist across the country's chart shelves, de-duplicated.
 * Tapping one opens that playlist's page — the chart parser carries no previous-rank data, so
 * movement badges would be invented.
 */
fun Chart?.toChartCards(): List<MediaCard> =
    this?.listChartItem
        .orEmpty()
        .flatMap { it.playlists }
        .map { playlist ->
            MediaCard(
                id = playlist.id,
                title = playlist.title,
                kind = MediaKind.PLAYLIST,
                subtitle = playlist.author.takeIf { it.isNotBlank() },
                artworkUrl = playlist.thumbnails.maxByOrNull { it.width }?.url,
            )
        }.distinctBy { it.id }
        .filter { it.id.isNotBlank() }

/** The idle genre grid: every mood/genre item across sections, keyed by its mood params. */
fun Mood?.toGenreCards(artworkByParams: Map<String, String>): List<MediaCard> =
    this?.sections
        .orEmpty()
        .flatMap { section ->
            section.items.map { item ->
                MediaCard(
                    id = GENRE_ID_PREFIX + item.params,
                    title = item.title,
                    kind = MediaKind.PLAYLIST,
                    subtitle = section.title,
                    artworkUrl = artworkByParams[item.params],
                )
            }
        }.distinctBy { it.id }
