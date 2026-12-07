package com.maxrave.simpmusic.ui.charts

import com.maxrave.simpmusic.ui.media.MediaTrack

/** How a chart entry moved since the last chart (design spec §8.1). */
enum class ChartMovement { UP, DOWN, NEW, STEADY }

/** One ranked row. [previousRank] is null for a track that was not charting before. */
data class ChartEntry(
    val rank: Int,
    val previousRank: Int?,
    val track: MediaTrack,
) {
    val movement: ChartMovement get() = movementOf(rank, previousRank)
}

/** A chart page: title, optional subtitle, ranked entries. */
data class ChartUi(
    val title: String,
    val subtitle: String? = null,
    val entries: List<ChartEntry> = emptyList(),
) {
    val isEmpty: Boolean get() = entries.isEmpty()
}

/** Lower rank is better: 3 from 5 moved up, 5 from 3 moved down. */
fun movementOf(
    rank: Int,
    previousRank: Int?,
): ChartMovement =
    when {
        previousRank == null -> ChartMovement.NEW
        rank < previousRank -> ChartMovement.UP
        rank > previousRank -> ChartMovement.DOWN
        else -> ChartMovement.STEADY
    }
