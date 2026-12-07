package com.maxrave.simpmusic.ui.octave

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.icon.PauseCircle
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext

/**
 * The docked glass mini player (design spec §4.2): artwork, two lines, play/pause,
 * next and a hairline progress along the bottom edge. Tapping it opens Now Playing.
 *
 * Swipe-to-skip and the expand shared element wait for the shell wiring; the buttons
 * do the same job until then.
 */
@Composable
fun OctaveMiniPlayer(
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    title: String,
    artist: String,
    artworkUrl: String?,
    isPlaying: Boolean,
    progress: Float,
    onExpand: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OctaveTheme.colors
    OctaveGlass(
        backdrop = backdrop,
        tier = tier,
        modifier =
            modifier
                .fillMaxWidth()
                .height(OctaveSize.miniPlayerHeight),
        shape = OctaveShapes.pill,
    ) {
        Box(Modifier.fillMaxWidth().fillMaxHeight().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onExpand)) {
            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(start = 8.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OctaveArtwork(
                    model = artworkUrl,
                    contentDescription = title,
                    shape = OctaveShapes.row,
                    modifier = Modifier.size(OctaveSize.miniPlayerArtwork),
                )
                Spacer(Modifier.width(OctaveSpacing.sm))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onBackgroundSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = if (isPlaying) SimpIcons.PauseCircle else SimpIcons.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = colors.onBackground,
                    modifier =
                        Modifier
                            .clip(OctaveShapes.circle)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onTogglePlay)
                            .padding(10.dp)
                            .size(26.dp),
                )
                Icon(
                    imageVector = SimpIcons.SkipNext,
                    contentDescription = "Next",
                    tint = colors.onBackground,
                    modifier =
                        Modifier
                            .clip(OctaveShapes.circle)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onNext)
                            .padding(10.dp)
                            .size(26.dp),
                )
            }

        }
    }
}
