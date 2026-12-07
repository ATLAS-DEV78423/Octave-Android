package com.maxrave.simpmusic.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.KeyboardArrowDown
import com.maxrave.simpmusic.ui.icon.Lyrics
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.PauseCircle
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.icon.SkipPrevious
import com.maxrave.simpmusic.ui.icon.Speaker
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.octave.OctaveArtwork
import com.maxrave.simpmusic.ui.octave.OctaveGlass
import com.maxrave.simpmusic.ui.octave.OctaveGlassIconButton
import com.maxrave.simpmusic.ui.octave.OctaveMotion
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSize
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme

/**
 * Now Playing (design spec §10): palette gradient, large cover that breathes on
 * play/pause, title/artist with Like, scrubber with time labels, transport row and
 * the Lyrics / Output / Queue row.
 */
@Composable
fun OctaveNowPlayingScreen(
    state: NowPlayingUi,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleLike: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenOutput: (() -> Unit)? = null,
    onMore: (() -> Unit)? = null,
) {
    val colors = OctaveTheme.colors
    val coverScale by
        animateFloatAsState(
            targetValue = if (state.isPlaying) 1f else 0.92f,
            animationSpec = OctaveMotion.bouncy,
            label = "nowPlayingCover",
        )

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.backgroundTop,
                            colors.accent.copy(alpha = 0.35f),
                            colors.backgroundBottom,
                        ),
                    ),
                )
                .padding(horizontal = OctaveSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(OctaveSpacing.sm))
        Box(
            Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(OctaveShapes.pill)
                .background(colors.onBackground.copy(alpha = 0.3f)),
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = OctaveSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = SimpIcons.KeyboardArrowDown,
                contentDescription = "Close",
                tint = colors.onBackground,
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .padding(OctaveSpacing.xs)
                        .size(26.dp),
            )
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Playing from",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onBackgroundSecondary,
                )
                state.source?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (onMore != null) {
                Icon(
                    imageVector = SimpIcons.MoreVert,
                    contentDescription = "More",
                    tint = colors.onBackground,
                    modifier =
                        Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onMore)
                            .padding(OctaveSpacing.xs)
                            .size(26.dp),
                )
            } else {
                Spacer(Modifier.size(26.dp))
            }
        }

        Spacer(Modifier.weight(1f))
        OctaveArtwork(
            model = state.artworkUrl,
            contentDescription = state.title,
            shape = OctaveShapes.largeCard,
            modifier =
                Modifier
                    .fillMaxWidth(0.82f)
                    .aspectRatio(1f)
                    .graphicsLayer {
                        scaleX = coverScale
                        scaleY = coverScale
                    },
        )
        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = state.artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onBackgroundSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = if (state.isLiked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                contentDescription = if (state.isLiked) "Unlike" else "Like",
                tint = if (state.isLiked) colors.accent else colors.onBackground,
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onToggleLike)
                        .padding(OctaveSpacing.xs)
                        .size(26.dp),
            )
        }

        Spacer(Modifier.height(OctaveSpacing.md))
        Slider(
            value = state.progress,
            onValueChange = onSeek,
            colors =
                SliderDefaults.colors(
                    thumbColor = colors.accent,
                    activeTrackColor = colors.accent,
                    inactiveTrackColor = colors.onBackground.copy(alpha = 0.2f),
                ),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = state.elapsedLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onBackgroundSecondary,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = state.remainingLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onBackgroundSecondary,
            )
        }

        Spacer(Modifier.height(OctaveSpacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = SimpIcons.SkipPrevious,
                contentDescription = "Previous",
                tint = colors.onBackground,
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onPrevious)
                        .padding(OctaveSpacing.sm)
                        .size(32.dp),
            )
            OctaveGlass(
                backdrop = backdrop,
                tier = tier,
                modifier = Modifier.size(OctaveSize.nowPlayingButton),
                shape = CircleShape,
            ) {
                Icon(
                    imageVector = if (state.isPlaying) SimpIcons.PauseCircle else SimpIcons.PlayArrow,
                    contentDescription = if (state.isPlaying) "Pause" else "Play",
                    tint = colors.onBackground,
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .clickable(onClick = onTogglePlay)
                            .padding(OctaveSpacing.md)
                            .size(32.dp),
                )
            }
            Icon(
                imageVector = SimpIcons.SkipNext,
                contentDescription = "Next",
                tint = colors.onBackground,
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onNext)
                        .padding(OctaveSpacing.sm)
                        .size(32.dp),
            )
        }

        Spacer(Modifier.height(OctaveSpacing.lg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlayerAction(icon = SimpIcons.Lyrics, label = "Lyrics", backdrop = backdrop, tier = tier, onClick = onOpenLyrics)
            if (onOpenOutput != null) {
                PlayerAction(
                    icon = SimpIcons.Speaker,
                    label = "Output",
                    backdrop = backdrop,
                    tier = tier,
                    onClick = onOpenOutput,
                )
            }
            PlayerAction(icon = SimpIcons.QueueMusic, label = "Queue", backdrop = backdrop, tier = tier, onClick = onOpenQueue)
        }
        Spacer(Modifier.height(OctaveSpacing.lg))
    }
}

@Composable
private fun PlayerAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onClick: () -> Unit,
) {
    val colors = OctaveTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OctaveGlassIconButton(
            icon = icon,
            contentDescription = label,
            backdrop = backdrop,
            tier = tier,
            onClick = onClick,
            size = 44.dp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onBackgroundSecondary,
        )
    }
}
