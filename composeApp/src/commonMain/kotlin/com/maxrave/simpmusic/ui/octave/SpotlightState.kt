package com.maxrave.simpmusic.ui.octave

/** The Spotlight segmented control (design spec §6.1). */
enum class SpotlightSegment {
    FOR_YOU,
    NEW_RELEASES,
    PINNED,
}

/**
 * Which segment is showing and which card is on top. Switching segments starts
 * again from the first card; the ends of the stack resist further swipes.
 */
data class SpotlightStackState(
    val segment: SpotlightSegment = SpotlightSegment.FOR_YOU,
    val index: Int = 0,
    val count: Int = 0,
) {
    val isAtStart: Boolean get() = index <= 0

    val isAtEnd: Boolean get() = count <= 0 || index >= count - 1

    /** "3 / 20" counter pill, empty when the feed has nothing to count. */
    val label: String get() = if (count <= 0) "" else "${index + 1} / $count"

    fun next(): SpotlightStackState = if (index < count - 1) copy(index = index + 1) else this

    fun previous(): SpotlightStackState = if (index > 0) copy(index = index - 1) else this

    fun select(segment: SpotlightSegment): SpotlightStackState =
        if (segment == this.segment) this else copy(segment = segment, index = 0)
}
