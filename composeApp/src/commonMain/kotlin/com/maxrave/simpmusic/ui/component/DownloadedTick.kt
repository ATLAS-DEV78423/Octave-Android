package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.domain.repository.SongRepository
import com.maxrave.simpmusic.ui.icon.CheckCircle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import org.koin.compose.koinInject

/** The downloaded blue — the same tint the classic downloaded badge uses. */
val DownloadedBlue = Color(0xFF00A0CB)

/** Blue verified-style tick shown wherever a song already lives on the device. */
@Composable
fun DownloadedTick(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
) {
    Icon(
        imageVector = SimpIcons.CheckCircle,
        contentDescription = "Downloaded",
        tint = DownloadedBlue,
        modifier = modifier.size(size),
    )
}

/** The stored download state for [videoId], or not-downloaded when the song is unknown. */
@Composable
fun rememberSongDownloadState(videoId: String?): Int {
    val songRepository: SongRepository = koinInject()
    val stored by songRepository.getSongAsFlow(videoId.orEmpty()).collectAsState(initial = null)
    return stored?.downloadState ?: DownloadState.STATE_NOT_DOWNLOADED
}
