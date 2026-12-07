package com.maxrave.simpmusic.ui.spotlight

import com.maxrave.domain.data.model.home.HomeItem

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
                )
            }
    return cards.distinctBy { it.id }.take(limit)
}

/** Design spec §6.2: each segment holds up to 20 items. */
const val MAX_CARDS = 20
