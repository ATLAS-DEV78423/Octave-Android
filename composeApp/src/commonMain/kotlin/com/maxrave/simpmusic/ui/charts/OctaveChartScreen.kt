package com.maxrave.simpmusic.ui.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.KeyboardDoubleArrowDown
import com.maxrave.simpmusic.ui.icon.KeyboardDoubleArrowUp
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.octave.OctaveArtwork
import com.maxrave.simpmusic.ui.octave.OctaveEmptyState
import com.maxrave.simpmusic.ui.octave.OctaveGlassIconButton
import com.maxrave.simpmusic.ui.octave.OctaveLargeTitle
import com.maxrave.simpmusic.ui.octave.OctavePlayButton
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme

/**
 * Chart page (design spec §8.1): ranked rows with big rank numerals and up/down/
 * new movement, plus Play all. Opened from Search's chart row.
 */
@Composable
fun OctaveChartScreen(
    chart: ChartUi,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onBack: () -> Unit,
    onPlayEntry: (MediaTrack) -> Unit,
    modifier: Modifier = Modifier,
    onPlayAll: (() -> Unit)? = null,
    bottomPadding: Dp = 0.dp,
) {
    val colors = OctaveTheme.colors
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = OctaveSpacing.xl + bottomPadding),
    ) {
        item {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = OctaveSpacing.xs, end = OctaveSpacing.screenMargin, top = OctaveSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OctaveGlassIconButton(
                    icon = SimpIcons.ArrowBackIosNew,
                    contentDescription = "Back",
                    backdrop = backdrop,
                    tier = tier,
                    onClick = onBack,
                    size = 40.dp,
                )
                Spacer(Modifier.width(OctaveSpacing.xs))
                OctaveLargeTitle(text = chart.title, subtitle = chart.subtitle, modifier = Modifier.weight(1f))
            }
        }

        if (onPlayAll != null && !chart.isEmpty) {
            item {
                Box(Modifier.padding(horizontal = OctaveSpacing.screenMargin, vertical = OctaveSpacing.md)) {
                    OctavePlayButton(text = "Play all", onClick = onPlayAll, icon = SimpIcons.PlayArrow)
                }
            }
        }

        when {
            chart.isEmpty ->
                item {
                    OctaveEmptyState(
                        title = "No chart data",
                        message = "Charts appear here when the feed loads.",
                    )
                }

            else ->
                items(chart.entries, key = { it.rank }) { entry ->
                    ChartRow(entry = entry, onClick = { onPlayEntry(entry.track) })
                }
        }
    }
}

@Composable
private fun ChartRow(
    entry: ChartEntry,
    onClick: () -> Unit,
) {
    val colors = OctaveTheme.colors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = OctaveSpacing.screenMargin),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = entry.rank.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = colors.onBackground,
            modifier = Modifier.width(36.dp),
        )
        MovementBadge(entry = entry, modifier = Modifier.width(28.dp))
        Spacer(Modifier.width(OctaveSpacing.xs))
        OctaveArtwork(
            model = entry.track.artworkUrl,
            contentDescription = entry.track.title,
            shape = RoundedCornerShape(OctaveSpacing.xs),
            modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.width(OctaveSpacing.sm))
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.track.title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            entry.track.subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onBackgroundSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (entry.track.timeLabel.isNotEmpty()) {
            Text(
                text = entry.track.timeLabel,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onBackgroundSecondary,
            )
        }
    }
}

@Composable
private fun MovementBadge(
    entry: ChartEntry,
    modifier: Modifier = Modifier,
) {
    val colors = OctaveTheme.colors
    Box(modifier, contentAlignment = Alignment.CenterStart) {
        when (entry.movement) {
            ChartMovement.UP ->
                Icon(
                    imageVector = SimpIcons.KeyboardDoubleArrowUp,
                    contentDescription = "Moved up",
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp),
                )

            ChartMovement.DOWN ->
                Icon(
                    imageVector = SimpIcons.KeyboardDoubleArrowDown,
                    contentDescription = "Moved down",
                    tint = colors.onBackgroundSecondary,
                    modifier = Modifier.size(18.dp),
                )

            ChartMovement.NEW ->
                Text(
                    text = "NEW",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.accent,
                    modifier =
                        Modifier
                            .clip(OctaveShapes.thumbnail)
                            .background(colors.accent.copy(alpha = 0.15f))
                            .padding(horizontal = 3.dp, vertical = 1.dp),
                )

            ChartMovement.STEADY ->
                Text(
                    text = "–",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onBackgroundSecondary,
                )
        }
    }
}
