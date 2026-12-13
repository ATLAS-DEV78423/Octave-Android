package com.maxrave.simpmusic.ui.spotlight

import com.maxrave.domain.data.entities.AlbumEntity
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.streams.YouTubeWatchEndpoint
import com.maxrave.domain.data.type.PlaylistType

/** What a Spotlight card opens. */
enum class SpotlightKind { ALBUM, PLAYLIST }

/** One card in the Spotlight stack. */
data class SpotlightItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val coverUrl: String?,
    val kind: SpotlightKind,
    val browseId: String? = null,
    val playlistId: String? = null,
    val playEndpoint: YouTubeWatchEndpoint? = null,
)

/**
 * Flattens real Home shelves (New Releases, mixed-for-you, Home) into Spotlight
 * cards: albums open by browseId, playlists by playlist id, duplicates dropped and
 * the feed capped at 20 as the design spec asks.
 */
fun List<HomeItem>.toSpotlightItems(limit: Int = MAX_CARDS): List<SpotlightItem> {
    val cards =
        flatMap { shelf -> shelf.contents.orEmpty() }
            .mapNotNull { content ->
                val card = content ?: return@mapNotNull null
                val album = card.browseId?.takeIf { card.playlistId == null }
                val playlist = card.playlistId
                val id = album ?: playlist ?: return@mapNotNull null
                SpotlightItem(
                    id = id,
                    title = card.title,
                    subtitle = card.artists?.firstOrNull()?.name.orEmpty(),
                    coverUrl = card.thumbnails.maxByOrNull { it.width }?.url,
                    kind = if (album != null) SpotlightKind.ALBUM else SpotlightKind.PLAYLIST,
                    browseId = album,
                    playlistId = playlist,
                    playEndpoint = card.playEndpoint,
                )
            }
    return cards.distinctBy { it.id }.take(limit)
}

/** Design spec §6.2: each segment holds up to 20 items. */
const val MAX_CARDS = 20

/**
 * The Pinned segment: the collections the user has liked (the detail page's Pin button is the
 * like toggle), mapped the way the Library page maps the same rows. Local playlists keep the
 * `local:<id>` playlist id the rest of the app opens them by.
 */
fun List<PlaylistType>.toPinnedSpotlightItems(limit: Int = MAX_CARDS): List<SpotlightItem> {
    val cards =
        mapNotNull { item ->
            when (item) {
                is AlbumEntity ->
                    item.browseId.takeIf { it.isNotBlank() }?.let { id ->
                        SpotlightItem(
                            id = id,
                            title = item.title,
                            subtitle = item.artistName.orEmpty().joinToString(", "),
                            coverUrl = item.thumbnails,
                            kind = SpotlightKind.ALBUM,
                            browseId = id,
                            // The album's audio playlist is what a play endpoint needs; the
                            // browse id only opens the page. Opening still prefers browseId.
                            playlistId = item.audioPlaylistId.takeIf { it.isNotBlank() },
                        )
                    }

                is PlaylistEntity ->
                    item.id.takeIf { it.isNotBlank() }?.let { id ->
                        SpotlightItem(
                            id = id,
                            title = item.title,
                            subtitle = item.author.orEmpty(),
                            coverUrl = item.thumbnails.takeIf { it.isNotBlank() },
                            kind = SpotlightKind.PLAYLIST,
                            playlistId = id,
                        )
                    }

                is LocalPlaylistEntity ->
                    SpotlightItem(
                        id = "local:${item.id}",
                        title = item.title,
                        subtitle = "",
                        coverUrl = item.thumbnail,
                        kind = SpotlightKind.PLAYLIST,
                        playlistId = "local:${item.id}",
                    )

                is PlaylistsResult ->
                    item.browseId.takeIf { it.isNotBlank() }?.let { id ->
                        SpotlightItem(
                            id = id,
                            title = item.title,
                            subtitle = item.author,
                            coverUrl = item.thumbnails.maxByOrNull { it.width }?.url,
                            kind = SpotlightKind.PLAYLIST,
                            playlistId = id,
                        )
                    }

                else -> null
            }
        }
    return cards.distinctBy { it.id }.take(limit)
}

// The params YouTube puts on a Shuffle button, the same values PlaylistViewModel builds its
// shuffle endpoint with: playlists/albums carry SHUFFLE_PARAMS, radios the radio variant.
private const val SHUFFLE_PARAMS = "wAEB8gECKAE%3D"
private const val RADIO_SHUFFLE_PARAMS = "wAEB8gECGAE%3D"

/**
 * The endpoint this card's Play (or Shuffle) starts. Play uses the card's own play endpoint
 * when it has one, else its playlist id (a pinned album's audio playlist). Shuffle rewrites
 * the params the way YouTube's own Shuffle button does. Local playlists have no YouTube
 * endpoint and resolve to null — the caller opens the page instead of pretending to play.
 */
fun SpotlightItem.resolvePlayEndpoint(shuffle: Boolean): YouTubeWatchEndpoint? {
    val own = playEndpoint
    val playlistId =
        own?.playlistId
            ?: playlistId?.takeIf { !it.startsWith("local:") }
    if (!shuffle) {
        return own ?: playlistId?.let { YouTubeWatchEndpoint(playlistId = it) }
    }
    val id = playlistId ?: return null
    return YouTubeWatchEndpoint(
        videoId = own?.videoId,
        playlistId = id,
        params = if (id.startsWith("RD")) RADIO_SHUFFLE_PARAMS else SHUFFLE_PARAMS,
    )
}
