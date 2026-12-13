package com.maxrave.simpmusic.ui.spotlight

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.octave.OctaveEmptyState
import com.maxrave.simpmusic.ui.octave.OctaveGlass
import com.maxrave.simpmusic.ui.octave.OctaveGlassIconButton
import com.maxrave.simpmusic.ui.octave.OctaveMotion
import com.maxrave.simpmusic.ui.octave.OctavePlayButton
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme
import com.maxrave.simpmusic.ui.octave.SpotlightSegment
import com.maxrave.simpmusic.ui.octave.SpotlightStackMath
import com.maxrave.simpmusic.ui.octave.SpotlightStackState
import com.maxrave.simpmusic.ui.octave.octaveRim
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape

/**
 * Spotlight: a segmented control, a vertical stack of album/playlist cards with a
 * 3D depth effect, then the front item's info, chips and actions (design spec §6).
 *
 * Play and Shuffle only appear once their callbacks are supplied, so the page
 * never shows a button that does nothing.
 */
@Composable
fun SpotlightScreen(
    forYou: List<HomeItem>,
    newReleases: List<HomeItem>,
    tier: GlassTier,
    backdrop: PlatformBackdrop,
    onArtworkChange: (String?) -> Unit = {},
    onOpen: (SpotlightItem) -> Unit,
    modifier: Modifier = Modifier,
    onPlay: ((SpotlightItem) -> Unit)? = null,
    onShuffle: ((SpotlightItem) -> Unit)? = null,
    pinnedItems: List<SpotlightItem> = emptyList(),
) {
    val colors = OctaveTheme.colors
    val forYouItems = remember(forYou) { forYou.toSpotlightItems() }
    val newReleaseItems = remember(newReleases) { newReleases.toSpotlightItems() }
    var segment by rememberSaveable { mutableStateOf(SpotlightSegment.FOR_YOU.name) }
    val selectedSegment = SpotlightSegment.valueOf(segment)
    var index by rememberSaveable { mutableIntStateOf(0) }

    val items =
        when (selectedSegment) {
            SpotlightSegment.FOR_YOU -> if (forYouItems.isEmpty()) newReleaseItems else forYouItems
            SpotlightSegment.NEW_RELEASES -> newReleaseItems
            SpotlightSegment.PINNED -> pinnedItems
        }
    val state = SpotlightStackState(segment = selectedSegment, index = index.coerceIn(0, maxOf(items.size - 1, 0)), count = items.size)
    val front = items.getOrNull(state.index)

    LaunchedEffect(front?.coverUrl) { onArtworkChange(front?.coverUrl) }

    Column(modifier = modifier.fillMaxSize()) {
        SpotLightSegments(
            selected = selectedSegment,
            tier = tier,
            backdrop = backdrop,
            onSelect = {
                segment = it.name
                index = 0
            },
            modifier = Modifier.padding(horizontal = OctaveSpacing.spotlightMargin).padding(top = OctaveSpacing.md),
        )

        when {
            items.isEmpty() && selectedSegment == SpotlightSegment.PINNED ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    OctaveEmptyState(
                        title = "Nothing pinned yet",
                        message = "Pin an album or playlist from its page and it shows up here.",
                    )
                }

            items.isEmpty() ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    OctaveEmptyState(
                        title = "Nothing to show yet",
                        message = "New releases and your recommendations appear here once the home feed loads.",
                    )
                }

            else ->
                SpotlightStack(
                    items = items,
                    index = state.index,
                    onCommit = { index = (state.index + 1).coerceAtMost(items.size - 1) },
                    onBack = { index = (state.index - 1).coerceAtLeast(0) },
                    onOpen = { front?.let(onOpen) },
                    modifier = Modifier.weight(1f),
                )
        }

        if (front != null) {
            Spacer(Modifier.height(OctaveSpacing.lg))
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = OctaveSpacing.spotlightMargin),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = front.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onBackground,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (front.subtitle.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = front.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onBackgroundSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(OctaveSpacing.lg))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onPlay != null) {
                        OctavePlayButton(
                            text = "Play",
                            onClick = { onPlay(front) },
                            icon = SimpIcons.PlayArrow,
                        )
                    }
                    if (onShuffle != null) {
                        OctaveGlassIconButton(
                            icon = SimpIcons.Shuffle,
                            contentDescription = "Shuffle",
                            backdrop = backdrop,
                            tier = tier,
                            onClick = { onShuffle(front) },
                        )
                    }
                }
                Spacer(Modifier.height(OctaveSpacing.lg))
            }
        } else {
            Spacer(Modifier.height(OctaveSpacing.xl))
        }
    }
}

@Composable
private fun SpotLightSegments(
    selected: SpotlightSegment,
    tier: GlassTier,
    backdrop: PlatformBackdrop,
    onSelect: (SpotlightSegment) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OctaveTheme.colors
    var pressedIndex by remember { mutableIntStateOf(-1) }
    OctaveGlass(
        backdrop = backdrop,
        tier = tier,
        modifier = modifier.fillMaxWidth().height(40.dp),
        shape = OctaveShapes.pill,
    ) {
        Row(Modifier.fillMaxSize().padding(3.dp)) {
            SpotlightSegment.entries.forEachIndexed { i, segment ->
                val isSelected = segment == selected
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                LaunchedEffect(pressed) {
                    pressedIndex = if (pressed) i else if (pressedIndex == i) -1 else pressedIndex
                }
                val magneticScale =
                    if (pressedIndex >= 0) {
                        val dist = kotlin.math.abs(i - pressedIndex)
                        when (dist) {
                            0 -> 1.25f
                            1 -> 0.9f
                            else -> 0.95f
                        }
                    } else if (isSelected) {
                        1.08f
                    } else {
                        1f
                    }
                val scale by animateFloatAsState(magneticScale, animationSpec = OctaveMotion.smooth, label = "segMag")
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(if (isSelected) colors.accent.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable(interactionSource = interactionSource, indication = null) { onSelect(segment) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
                        Text(
                            text = segment.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) colors.onBackground else colors.onBackgroundSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private val SpotlightSegment.label: String
    get() =
        when (this) {
            SpotlightSegment.FOR_YOU -> "For You"
            SpotlightSegment.NEW_RELEASES -> "New Releases"
            SpotlightSegment.PINNED -> "Pinned"
        }

/**
 * The stack itself: four cards, the front one following the finger, the rest
 * shrinking, lifting, tilting back and darkening (design spec §6.3, §6.4).
 */
@Composable
private fun SpotlightStack(
    items: List<SpotlightItem>,
    index: Int,
    onCommit: () -> Unit,
    onBack: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var dragY by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val cardWidth = maxWidth * 0.72f
        val cardHeightPx = with(androidx.compose.ui.platform.LocalDensity.current) { cardWidth.toPx() }
        val composed = minOf(items.size - index, SpotlightStackMath.COMPOSED_CARDS)

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .pointerInput(items.size, index) {
                        // Follow the finger from the first pixel. detectVerticalDragGestures waits
                        // for touch slop, so the card hung still for a moment before it moved —
                        // the freeze this gesture had.
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val tracker = VelocityTracker().apply { addPosition(down.uptimeMillis, down.position) }
                            var released = false
                            while (!released) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    released = true
                                } else {
                                    val dy = change.positionChange().y
                                    if (dy != 0f) {
                                        dragY = (dragY + dy).coerceIn(-cardHeightPx, cardHeightPx)
                                        change.consume()
                                    }
                                }
                                tracker.addPosition(change.uptimeMillis, change.position)
                            }
                            val progress = SpotlightStackMath.dragProgress(dragY, cardHeightPx)
                            // A flick counts as a commit too; the old gesture passed no velocity,
                            // so a quick swipe snapped back.
                            val velocity = tracker.calculateVelocity().y
                            val commit =
                                cardHeightPx > 0f &&
                                    SpotlightStackMath.shouldCommit(progress, velocity) &&
                                    index < items.size - 1
                            scope.launch {
                                val anim = Animatable(dragY)
                                if (commit) {
                                    anim.animateTo(cardHeightPx, tween(100, easing = FastOutSlowInEasing)) { dragY = value }
                                    onCommit()
                                    // Same frame as the advance, so the new front card never
                                    // flashes in the old one's place.
                                    dragY = 0f
                                } else {
                                    anim.animateTo(0f, OctaveMotion.smooth) { dragY = value }
                                }
                            }
                        }
                    },
            contentAlignment = Alignment.Center,
        ) {
            // Back cards first so the front one draws on top of them.
            for (depth in composed - 1 downTo 0) {
                val item = items[index + depth]
                val layer = SpotlightStackMath.layer(depth)
                val isFront = depth == 0
                Box(
                    modifier =
                        Modifier
                            .size(cardWidth)
                            .graphicsLayer {
                                val dragFraction =
                                    if (isFront && cardHeightPx > 0f) {
                                        (dragY / cardHeightPx).coerceIn(-1f, 1f)
                                    } else {
                                        0f
                                    }
                                translationY = -layer.offsetAbove.toPx() + if (isFront) dragY else 0f
                                val scale = layer.scale * (1f - 0.04f * kotlin.math.abs(dragFraction))
                                scaleX = scale
                                scaleY = scale
                                alpha = layer.alpha * (1f - 0.5f * dragFraction.coerceAtLeast(0f))
                                rotationX = layer.tiltDegrees
                                transformOrigin = TransformOrigin(0.5f, 0f)
                                cameraDistance = 32f * density
                            },
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(OctaveShapes.largeCard)
                            .octaveRim(OctaveShapes.largeCard),
                    ) {
                        AsyncImage(
                            model = item.coverUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (depth > 0) {
                            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = layer.scrim)))
                        }
                        if (isFront) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onOpen),
                            )
                        }
                    }
                }
            }
        }
    }
}
