package com.maxrave.simpmusic.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.octave.OctaveEmptyState
import com.maxrave.simpmusic.ui.octave.OctaveRow
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme

/**
 * Queue sheet (design spec §10.2): what plays now, then what plays next, with a
 * Clear action and a remove control per row.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueSheet(
    queue: QueueUi,
    onRemove: (String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = OctaveTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassFlat,
        shape = OctaveShapes.sheet,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = OctaveSpacing.screenMargin, vertical = OctaveSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Queue",
                style = MaterialTheme.typography.titleLarge,
                color = colors.onBackground,
                modifier = Modifier.weight(1f),
            )
            if (queue.next.isNotEmpty()) {
                Text(
                    text = "Clear",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accent,
                    modifier =
                        Modifier
                            .clickable(onClick = onClear)
                            .padding(OctaveSpacing.xs),
                )
            }
        }

        if (queue.current == null && queue.next.isEmpty()) {
            OctaveEmptyState(
                title = "Nothing queued",
                message = "Play an album or playlist and it shows up here.",
            )
        } else {
            LazyColumn(Modifier.fillMaxWidth().padding(bottom = OctaveSpacing.xl)) {
                queue.current?.let { current ->
                    item {
                        Text(
                            text = "Now playing",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onBackgroundSecondary,
                            modifier = Modifier.padding(horizontal = OctaveSpacing.screenMargin),
                        )
                    }
                    item {
                        OctaveRow(
                            title = current.title,
                            subtitle = current.subtitle,
                            coverUrl = current.artworkUrl,
                            onClick = {},
                            modifier = Modifier.padding(horizontal = OctaveSpacing.xs),
                        )
                    }
                }
                if (queue.next.isNotEmpty()) {
                    item {
                        Text(
                            text = "Playing next",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onBackgroundSecondary,
                            modifier =
                                Modifier.padding(
                                    start = OctaveSpacing.screenMargin,
                                    top = OctaveSpacing.md,
                                ),
                        )
                    }
                    items(queue.next) { track ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OctaveRow(
                                title = track.title,
                                subtitle = track.subtitle,
                                coverUrl = track.artworkUrl,
                                onClick = {},
                                modifier = Modifier.weight(1f).padding(start = OctaveSpacing.xs),
                            )
                            Icon(
                                imageVector = SimpIcons.Close,
                                contentDescription = "Remove ${track.title}",
                                tint = colors.onBackgroundSecondary,
                                modifier =
                                    Modifier
                                        .clickable { onRemove(track.id) }
                                        .padding(OctaveSpacing.sm)
                                        .size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
