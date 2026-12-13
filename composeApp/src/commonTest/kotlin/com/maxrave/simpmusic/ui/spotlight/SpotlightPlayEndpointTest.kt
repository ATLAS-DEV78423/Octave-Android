package com.maxrave.simpmusic.ui.spotlight

import com.maxrave.domain.data.model.streams.YouTubeWatchEndpoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SpotlightPlayEndpointTest {
    private fun item(
        kind: SpotlightKind = SpotlightKind.PLAYLIST,
        browseId: String? = null,
        playlistId: String? = null,
        playEndpoint: YouTubeWatchEndpoint? = null,
    ) = SpotlightItem(
        id = browseId ?: playlistId ?: "x",
        title = "T",
        subtitle = "",
        coverUrl = null,
        kind = kind,
        browseId = browseId,
        playlistId = playlistId,
        playEndpoint = playEndpoint,
    )

    @Test
    fun `a card's own play endpoint is used as-is for play`() {
        val endpoint = YouTubeWatchEndpoint(videoId = "v1", playlistId = "RDAMVMv1")
        val resolved = item(playEndpoint = endpoint, playlistId = "PL1").resolvePlayEndpoint(shuffle = false)

        assertEquals(endpoint, resolved)
    }

    @Test
    fun `shuffle rewrites the params for playlists and radios`() {
        val playlist = item(playEndpoint = YouTubeWatchEndpoint(playlistId = "PL1"))
        assertEquals("wAEB8gECKAE%3D", playlist.resolvePlayEndpoint(shuffle = true)?.params)
        assertEquals("PL1", playlist.resolvePlayEndpoint(shuffle = true)?.playlistId)

        val radio = item(playEndpoint = YouTubeWatchEndpoint(playlistId = "RDAMVMv1"))
        assertEquals("wAEB8gECGAE%3D", radio.resolvePlayEndpoint(shuffle = true)?.params)
    }

    @Test
    fun `without an endpoint the playlist id - or a pinned album's audio playlist - is used`() {
        assertEquals("PL9", item(playlistId = "PL9").resolvePlayEndpoint(shuffle = false)?.playlistId)
        assertEquals(
            "OLAK5uy_MPRE1",
            item(kind = SpotlightKind.ALBUM, browseId = "MPRE1", playlistId = "OLAK5uy_MPRE1")
                .resolvePlayEndpoint(shuffle = false)
                ?.playlistId,
        )
    }

    @Test
    fun `local playlists and cards with nothing playable resolve to null`() {
        assertNull(item(playlistId = "local:7").resolvePlayEndpoint(shuffle = false))
        assertNull(item(kind = SpotlightKind.ALBUM, browseId = "MPRE1").resolvePlayEndpoint(shuffle = false))
        assertNull(item().resolvePlayEndpoint(shuffle = true))
    }
}
