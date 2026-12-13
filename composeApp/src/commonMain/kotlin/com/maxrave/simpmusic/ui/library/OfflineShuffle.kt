package com.maxrave.simpmusic.ui.library

import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.ui.local.LocalTrack
import com.maxrave.simpmusic.ui.local.toQueueTrack
import kotlin.random.Random

/**
 * The Offline shuffle queue: downloaded songs and the user's local files as one list,
 * shuffled as a whole so the sources interleave instead of playing in blocks. Downloaded
 * songs play offline from the download cache by media id; local tracks carry their file
 * URI as the id. Duplicates (the same track from both sources) keep one entry.
 */
fun offlineShuffleQueue(
    downloaded: List<SongEntity>,
    local: List<LocalTrack>,
    random: Random = Random.Default,
): List<Track> =
    (
        downloaded
            .filter { it.downloadState == DownloadState.STATE_DOWNLOADED }
            .map { it.toTrack() } +
            local.map { it.toQueueTrack() }
    ).distinctBy { it.videoId }
        .shuffled(random)
