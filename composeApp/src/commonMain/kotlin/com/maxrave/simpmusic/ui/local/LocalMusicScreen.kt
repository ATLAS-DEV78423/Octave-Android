package com.maxrave.simpmusic.ui.local

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.octave.OctaveAccentPill
import com.maxrave.simpmusic.ui.octave.OctaveEmptyState
import com.maxrave.simpmusic.ui.octave.OctaveFilterPill
import com.maxrave.simpmusic.ui.octave.OctaveLargeTitle
import com.maxrave.simpmusic.ui.octave.OctaveRow
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme

/**
 * Local (design brief: the files the user already owns). One folder, scanned through
 * SAF; rows play the folder as a queue, ordered like the records it came from.
 *
 * Every state is drawn: no folder yet, scanning, an empty folder, lost permission and
 * the list itself.
 */
@Composable
fun LocalMusicScreen(
    library: LocalLibrary,
    scanning: Boolean,
    error: String?,
    onChooseFolder: () -> Unit,
    onRescan: () -> Unit,
    onPlayTrack: (LocalTrack) -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 0.dp,
    audioAccessGranted: Boolean = false,
    onRequestAudioAccess: () -> Unit = {},
) {
    val colors = OctaveTheme.colors
    val tracks = library.tracks
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = OctaveSpacing.xl + bottomPadding),
    ) {
        item {
            OctaveLargeTitle(
                text = "Local",
                subtitle = library.folderName?.let { "On this device · $it" } ?: "Music on this device",
                modifier =
                    Modifier.padding(
                        start = OctaveSpacing.screenMargin,
                        end = OctaveSpacing.screenMargin,
                        top = OctaveSpacing.md,
                        bottom = OctaveSpacing.md,
                    ),
            )
        }

        if (tracks.isNotEmpty()) {
            item {
                Column(Modifier.padding(horizontal = OctaveSpacing.screenMargin)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OctaveAccentPill(
                            text = "Play",
                            onClick = { onPlayTrack(tracks.first()) },
                        )
                        Spacer(Modifier.width(OctaveSpacing.xs))
                        OctaveFilterPill(
                            text = "Shuffle",
                            selected = false,
                            onClick = onShuffle,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = summary(tracks),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onBackgroundSecondary,
                        )
                    }
                    Spacer(Modifier.height(OctaveSpacing.xs))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Change folder",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accent,
                            modifier =
                                Modifier
                                    .clickable(enabled = !scanning, onClick = onChooseFolder)
                                    .padding(vertical = OctaveSpacing.xs),
                        )
                        Spacer(Modifier.width(OctaveSpacing.md))
                        Text(
                            text = if (scanning) "Scanning…" else "Rescan",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (scanning) colors.onBackgroundSecondary else colors.accent,
                            modifier =
                                Modifier
                                    .clickable(enabled = !scanning, onClick = onRescan)
                                    .padding(vertical = OctaveSpacing.xs),
                        )
                    }
                }
            }
        }

        when {
            error != null ->
                item {
                    OctaveEmptyState(
                        title = "Couldn't read that folder",
                        message = error,
                        action = {
                            OctaveAccentPill(text = "Choose folder", onClick = onChooseFolder)
                        },
                    )
                }

            library.folderUri == null && !audioAccessGranted && tracks.isEmpty() ->
                item {
                    OctaveEmptyState(
                        title = "No music found yet",
                        message = "Let Octave scan the music already on this device, or pick the folder that holds your MP3s. Either way it reads in place and never moves or edits your files.",
                        action = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                OctaveAccentPill(text = "Scan this device", onClick = onRequestAudioAccess)
                                Spacer(Modifier.height(OctaveSpacing.xs))
                                OctaveFilterPill(text = "Choose folder", selected = false, onClick = onChooseFolder)
                            }
                        },
                    )
                }

            scanning && tracks.isEmpty() ->
                item {
                    OctaveEmptyState(
                        title = "Scanning your folder",
                        message = "Reading tags and covers. This only happens for new or changed files.",
                    )
                }

            tracks.isEmpty() ->
                item {
                    OctaveEmptyState(
                        title = "No audio files here",
                        message = "That folder has no MP3, M4A, FLAC, OGG or WAV files. Pick another one.",
                        action = {
                            OctaveAccentPill(text = "Choose folder", onClick = onChooseFolder)
                        },
                    )
                }

            else ->
                items(tracks, key = { it.uri }) { track ->
                    OctaveRow(
                        title = track.title,
                        subtitle =
                            listOfNotNull(
                                track.artist,
                                track.album,
                            ).distinct().joinToString(" · ").ifBlank { null },
                        coverUrl = track.artworkUri,
                        onClick = { onPlayTrack(track) },
                        modifier = Modifier.padding(horizontal = OctaveSpacing.screenMargin),
                        trailing = {
                            if (track.durationLabel.isNotEmpty()) {
                                Text(
                                    text = track.durationLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onBackgroundSecondary,
                                    modifier = Modifier.padding(end = OctaveSpacing.xs),
                                )
                            }
                        },
                    )
                }
        }
    }
}

/** "24 tracks · 1:12:03" without inventing a length when none is known. */
private fun summary(tracks: List<LocalTrack>): String {
    val count = "${tracks.size} track" + if (tracks.size == 1) "" else "s"
    val total = totalDurationLabel(tracks)
    return if (total.isBlank()) count else "$count · $total"
}
