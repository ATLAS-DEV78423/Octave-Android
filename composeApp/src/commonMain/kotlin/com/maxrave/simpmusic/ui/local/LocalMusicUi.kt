package com.maxrave.simpmusic.ui.local

import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.searchResult.songs.Album
import com.maxrave.domain.data.model.searchResult.songs.Artist
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.media.timeLabel
import kotlinx.serialization.Serializable

/**
 * One audio file the user already owns. Kept serializable so the scanned index
 * survives a restart without a database: the tags are re-read only when the file
 * changes.
 */
@Serializable
data class LocalTrack(
    val uri: String,
    val title: String,
    val artist: String? = null,
    val album: String? = null,
    val durationSeconds: Int? = null,
    val trackNumber: Int? = null,
    val artworkUri: String? = null,
    val mimeType: String? = null,
    val sizeBytes: Long = 0,
    val modifiedAt: Long = 0,
) {
    val durationLabel: String get() = timeLabel(durationSeconds)
}

/** The persisted scan: which folder, and what was found in it. */
@Serializable
data class LocalLibrary(
    val folderUri: String? = null,
    val folderName: String? = null,
    val tracks: List<LocalTrack> = emptyList(),
) {
    val isEmpty: Boolean get() = tracks.isEmpty()
}

/** A file is unchanged when its identity, size and modified time all match the cache. */
fun LocalTrack.isSameFile(other: LocalTrack): Boolean =
    uri == other.uri && sizeBytes == other.sizeBytes && modifiedAt == other.modifiedAt

/**
 * Reuses the tags already extracted for files that have not changed since the last
 * scan (same URI, size and modified time), and takes the freshly read tags for the
 * rest. Files that disappeared are gone because the result only walks [scanned].
 */
fun mergeScanned(
    previous: List<LocalTrack>,
    scanned: List<LocalTrack>,
): List<LocalTrack> {
    val cached = previous.associateBy { it.uri }
    return scanned.map { fresh ->
        val old = cached[fresh.uri]
        if (old != null && old.isSameFile(fresh)) {
            old.copy(
                // Keep the cached tags and art, but let a tag that was missing last time
                // (a failed read, or a metadata edit that kept the same size) fill in.
                title = old.title.ifBlank { fresh.title },
                artist = old.artist ?: fresh.artist,
                album = old.album ?: fresh.album,
                durationSeconds = old.durationSeconds ?: fresh.durationSeconds,
                trackNumber = old.trackNumber ?: fresh.trackNumber,
                artworkUri = old.artworkUri ?: fresh.artworkUri,
                mimeType = fresh.mimeType ?: old.mimeType,
            )
        } else {
            fresh
        }
    }
}

/** Album order, then track number, then title — so "Play all" follows the record. */
fun sortedForPlayback(tracks: List<LocalTrack>): List<LocalTrack> =
    tracks.sortedWith(
        // Files without an album tag come last, rather than ahead of every named album.
        compareBy<LocalTrack> { it.album.isNullOrBlank() }
            .thenBy { it.album.orEmpty().lowercase() }
            .thenBy { it.trackNumber ?: Int.MAX_VALUE }
            .thenBy { it.title.lowercase() },
    )

fun LocalTrack.toMediaTrack(): MediaTrack =
    MediaTrack(
        id = uri,
        title = title,
        subtitle = listOfNotNull(artist, album).distinct().joinToString(" · ").ifBlank { null },
        artworkUrl = artworkUri,
        durationSeconds = durationSeconds,
        downloaded = true,
    )

/**
 * The queue item Media3 knows how to play. `videoId` is the document URI itself:
 * the data-source factory routes `content:`/`file:` to the plain local source, so
 * nothing tries to resolve a stream for it.
 */
fun LocalTrack.toQueueTrack(): Track {
    val artwork = artworkUri?.takeIf { it.isNotBlank() }
    return Track(
        album = album?.takeIf { it.isNotBlank() }?.let { Album(id = "", name = it) },
        artists = listOf(Artist(id = null, name = artist?.takeIf { it.isNotBlank() } ?: "Unknown artist")),
        duration = durationLabel.takeIf { it.isNotEmpty() },
        durationSeconds = durationSeconds,
        isAvailable = true,
        isExplicit = false,
        likeStatus = null,
        thumbnails = artwork?.let { listOf(Thumbnail(height = 0, url = it, width = 0)) },
        title = title,
        videoId = uri,
        videoType = null,
        category = "LOCAL",
        feedbackTokens = null,
        resultType = null,
    )
}

/** Total listening time for the Local header, or blank when no length is known. */
fun totalDurationLabel(tracks: List<LocalTrack>): String {
    val known = tracks.mapNotNull { it.durationSeconds?.takeIf { seconds -> seconds >= 0 } }
    return if (known.isEmpty()) "" else timeLabel(known.sum())
}
