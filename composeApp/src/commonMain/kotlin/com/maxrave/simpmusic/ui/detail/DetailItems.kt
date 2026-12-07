package com.maxrave.simpmusic.ui.detail

import com.maxrave.simpmusic.ui.media.MediaKind
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.media.totalTimeLabel

/** One album/playlist detail page's data (design spec §7). */
data class DetailUi(
    val id: String,
    val title: String,
    val subtitle: String?,
    val artworkUrl: String?,
    val kind: MediaKind,
    val year: Int? = null,
    val owner: String? = null,
    val tracks: List<MediaTrack> = emptyList(),
    val pinned: Boolean = false,
) {
    val headerSubtitle: String? get() = subtitle ?: owner

    /** Track count and total length only — kind, owner/year and explicit were noise next to the title. */
    val chips: List<String>
        get() =
            buildList {
                if (tracks.isNotEmpty()) {
                    add(if (tracks.size == 1) "1 song" else "${tracks.size} songs")
                }
                totalTimeLabel(tracks).takeIf { it.isNotEmpty() }?.let { add(it) }
            }
}
