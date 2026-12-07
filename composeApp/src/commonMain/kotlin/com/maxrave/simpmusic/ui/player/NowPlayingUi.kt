package com.maxrave.simpmusic.ui.player

import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.media.timeLabel

/** One line of lyrics and when it starts. */
data class LyricLine(
    val timeMs: Long,
    val text: String,
)

/** Now Playing's data (design spec §10). */
data class NowPlayingUi(
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val source: String? = null,
    val isPlaying: Boolean = false,
    val isLiked: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val lyrics: List<LyricLine> = emptyList(),
    val queue: QueueUi = QueueUi(),
) {
    val progress: Float get() = progressFraction(positionMs, durationMs)

    val elapsedLabel: String get() = timeLabel((positionMs / 1000).toInt())

    val durationLabel: String get() = if (durationMs > 0) timeLabel((durationMs / 1000).toInt()) else ""

    val remainingLabel: String
        get() {
            if (durationMs <= 0) return ""
            val left = ((durationMs - positionMs).coerceAtLeast(0) / 1000).toInt()
            return "-${timeLabel(left)}"
        }
}

/** Playing next, plus what is playing now. */
data class QueueUi(
    val current: MediaTrack? = null,
    val next: List<MediaTrack> = emptyList(),
) {
    val isEmpty: Boolean get() = current == null && next.isEmpty()

    fun without(id: String): QueueUi = copy(next = next.filter { it.id != id })
}

/** 0..1 through the track; 0 when the length is unknown or the position is bad. */
fun progressFraction(
    positionMs: Long,
    durationMs: Long,
): Float {
    if (durationMs <= 0) return 0f
    return (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
}

/** Index of the lyric line playing at [positionMs], or -1 before the first one. */
fun activeLyricIndex(
    lines: List<LyricLine>,
    positionMs: Long,
): Int {
    var active = -1
    lines.forEachIndexed { index, line ->
        if (line.timeMs <= positionMs) active = index
    }
    return active
}
