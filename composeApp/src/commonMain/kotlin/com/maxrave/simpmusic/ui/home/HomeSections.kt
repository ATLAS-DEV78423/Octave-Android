package com.maxrave.simpmusic.ui.home

import com.maxrave.domain.data.model.home.HomeItem

/** What a Home card opens or plays. */
enum class HomeCardKind { ALBUM, PLAYLIST, SONG, ARTIST, UNKNOWN }

/** One card in a Home shelf. */
data class HomeCard(
    val id: String,
    val title: String,
    val subtitle: String?,
    val coverUrl: String?,
    val kind: HomeCardKind,
    val browseId: String? = null,
    val playlistId: String? = null,
    val videoId: String? = null,
)

/** One shelf row on Home. */
data class HomeSection(
    val title: String,
    val subtitle: String?,
    val cards: List<HomeCard>,
    val moreBrowseId: String? = null,
)

/** How many cards one shelf renders before "More". */
const val HOME_SHELF_CARDS = 12

/** The greeting Home opens with (design spec §5). */
fun greetingFor(hour: Int): String =
    when (hour) {
        in 6..12 -> "Good morning"
        in 13..17 -> "Good afternoon"
        in 18..23 -> "Good evening"
        else -> "Good night"
    }

/**
 * Turns the backend's Home shelves into rows this page can draw: null and
 * unopenable cards dropped, each card's id and kind resolved, the largest cover
 * chosen, repeats removed and long shelves capped. A shelf with nothing left is
 * dropped rather than drawn as an empty row.
 */
fun List<HomeItem>.toHomeSections(maxCards: Int = HOME_SHELF_CARDS): List<HomeSection> =
    mapNotNull { shelf ->
        val cards =
            shelf.contents
                .orEmpty()
                .mapNotNull { it?.toHomeCard() }
                .distinctBy { it.id }
                .take(maxCards)
        if (cards.isEmpty()) {
            null
        } else {
            HomeSection(
                title = shelf.title,
                subtitle = shelf.subtitle?.takeIf { it.isNotBlank() },
                cards = cards,
                moreBrowseId = shelf.moreEndpoint?.browseId,
            )
        }
    }

private fun com.maxrave.domain.data.model.home.Content.toHomeCard(): HomeCard? {
    val browseId = browseId?.takeIf { it.isNotBlank() }
    val playlist = playlistId?.takeIf { it.isNotBlank() }
    val video = videoId?.takeIf { it.isNotBlank() }
    val id = browseId ?: playlist ?: video ?: return null
    val kind =
        when {
            album != null -> HomeCardKind.ALBUM
            playlist != null -> HomeCardKind.PLAYLIST
            video != null -> HomeCardKind.SONG
            !artists.isNullOrEmpty() -> HomeCardKind.ARTIST
            else -> HomeCardKind.UNKNOWN
        }
    return HomeCard(
        id = id,
        title = title,
        subtitle =
            artists
                ?.mapNotNull { it.name.takeIf { name -> name.isNotBlank() } }
                ?.joinToString(", ")
                ?.takeIf { it.isNotBlank() }
                ?: description?.takeIf { it.isNotBlank() },
        coverUrl = thumbnails.maxByOrNull { it.width }?.url?.takeIf { it.isNotBlank() },
        kind = kind,
        browseId = browseId,
        playlistId = playlist,
        videoId = video,
    )
}
