package com.maxrave.simpmusic.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.octave.OctaveEmptyState
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme

/**
 * Lyrics sheet (design spec §10.1): synced lines, the active one at full opacity
 * in the accent colour, auto-scrolled to stay visible; tapping a line seeks to it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyricsSheet(
    lines: List<LyricLine>,
    positionMs: Long,
    onSeekMs: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = OctaveTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val listState = rememberLazyListState()
    val active = activeLyricIndex(lines, positionMs)

    LaunchedEffect(active) {
        if (active >= 0) listState.animateScrollToItem(active)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassFlat,
        shape = OctaveShapes.sheet,
    ) {
        if (lines.isEmpty()) {
            OctaveEmptyState(
                title = "No lyrics",
                message = "Nothing for this track yet.",
            )
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = OctaveSpacing.xl),
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(lines) { index, line ->
                    Text(
                        text = line.text,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (index == active) colors.accent else colors.onBackgroundSecondary,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onSeekMs(line.timeMs) }
                                .padding(horizontal = OctaveSpacing.lg, vertical = OctaveSpacing.sm),
                    )
                }
            }
        }
        androidx.compose.foundation.layout.Spacer(Modifier.padding(bottom = 24.dp))
    }
}
