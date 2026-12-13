package com.maxrave.simpmusic.ui.genre

import com.maxrave.domain.data.model.mood.moodmoments.MoodsMomentObject
import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaKind

/** One shelf on a genre page, titled as YouTube localised it. */
data class GenreSection(
    val title: String,
    val cards: List<MediaCard>,
)

/**
 * A mood/genre browse result as genre-page shelves. Song-shelf entries (which YouTube sends as
 * list rows with a video id and no browse id) become playable song cards; everything else is a
 * playlist card opened by its browse id. Entries with neither are dropped, as are empty shelves.
 */
fun MoodsMomentObject?.toGenreSections(): List<GenreSection> =
    this?.items
        .orEmpty()
        .mapNotNull { shelf ->
            val cards =
                shelf.contents.mapNotNull { content ->
                    val artwork = content.thumbnails?.maxByOrNull { it.width }?.url
                    val videoId = content.videoId
                    when {
                        videoId != null ->
                            MediaCard(
                                id = videoId,
                                title = content.title,
                                kind = MediaKind.SONG,
                                subtitle = content.subtitle.takeIf { it.isNotBlank() },
                                artworkUrl = artwork,
                            )

                        content.playlistBrowseId.isNotBlank() ->
                            MediaCard(
                                id = content.playlistBrowseId,
                                title = content.title,
                                kind = MediaKind.PLAYLIST,
                                subtitle = content.subtitle.takeIf { it.isNotBlank() },
                                artworkUrl = artwork,
                            )

                        else -> null
                    }
                }
            cards.takeIf { it.isNotEmpty() }?.let { GenreSection(title = shelf.header, cards = it) }
        }
