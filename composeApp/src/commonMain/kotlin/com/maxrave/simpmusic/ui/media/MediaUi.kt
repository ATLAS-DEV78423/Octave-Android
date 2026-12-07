package com.maxrave.simpmusic.ui.media

/** What a media card represents, for labels and navigation at wire-up time. */
enum class MediaKind { ALBUM, PLAYLIST, ARTIST, SONG, PODCAST, EPISODE }

/** A square card: shelf item, search result, library grid tile. */
data class MediaCard(
    val id: String,
    val title: String,
    val kind: MediaKind,
    val subtitle: String? = null,
    val artworkUrl: String? = null,
)

/** A track row: detail page, search song, library song, queue entry. */
data class MediaTrack(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val artworkUrl: String? = null,
    val durationSeconds: Int? = null,
    val explicit: Boolean = false,
    val downloaded: Boolean = false,
) {
    val timeLabel: String get() = timeLabel(durationSeconds)
}

/** `m:ss` under an hour, `h:mm:ss` over it; blank when the length is unknown. */
fun timeLabel(seconds: Int?): String {
    if (seconds == null || seconds < 0) return ""
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val rest = seconds % 60
    return if (hours > 0) {
        "$hours:${minutes.pad2()}:${rest.pad2()}"
    } else {
        "$minutes:${rest.pad2()}"
    }
}

/** Total length of a list, or blank when none of its tracks knows its length. */
fun totalTimeLabel(tracks: List<MediaTrack>): String {
    val known = tracks.mapNotNull { it.durationSeconds?.takeIf { seconds -> seconds >= 0 } }
    if (known.isEmpty()) return ""
    return timeLabel(known.sum())
}

private fun Int.pad2(): String = toString().padStart(2, '0')
