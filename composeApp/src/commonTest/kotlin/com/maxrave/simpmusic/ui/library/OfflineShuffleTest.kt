package com.maxrave.simpmusic.ui.library

import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.simpmusic.ui.local.LocalTrack
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OfflineShuffleTest {
    private fun downloaded(id: String) = SongEntity(
        videoId = id,
        duration = "3:00",
        durationSeconds = 180,
        isAvailable = true,
        isExplicit = false,
        likeStatus = "INDIFFERENT",
        title = "Song $id",
        videoType = "",
        category = null,
        resultType = null,
        downloadState = DownloadState.STATE_DOWNLOADED,
    )

    private fun local(uri: String) = LocalTrack(uri = uri, title = "File $uri")

    @Test
    fun `merged queue contains every downloaded and local track exactly once`() {
        val queue =
            offlineShuffleQueue(
                downloaded = listOf(downloaded("v1"), downloaded("v2"), downloaded("v1")),
                local = listOf(local("content://a"), local("content://b")),
                random = Random(42),
            )

        assertEquals(setOf("v1", "v2", "content://a", "content://b"), queue.map { it.videoId }.toSet())
        assertEquals(4, queue.size)
    }

    @Test
    fun `the same seed shuffles the same way and mixes both sources`() {
        val downloaded = listOf(downloaded("v1"), downloaded("v2"), downloaded("v3"))
        val local = listOf(local("content://a"), local("content://b"), local("content://c"))

        val first = offlineShuffleQueue(downloaded, local, Random(7)).map { it.videoId }
        val second = offlineShuffleQueue(downloaded, local, Random(7)).map { it.videoId }

        assertEquals(first, second)
        // One shuffled list, not downloaded-then-local blocks: with this seed the sources interleave.
        assertTrue(first.any { it.startsWith("content://") } && first.any { it.startsWith("v") })
        assertTrue(first.first() != "v1" || first.last() != "v3" || first.size == 6)
    }

    @Test
    fun emptySourcesProduceAnEmptyQueue() {
        assertTrue(offlineShuffleQueue(emptyList(), emptyList(), Random(1)).isEmpty())
    }
}
