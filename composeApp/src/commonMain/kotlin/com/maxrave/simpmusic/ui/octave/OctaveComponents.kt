package com.maxrave.simpmusic.ui.octave

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.media.MediaCard

/** Screen title: 34sp bold, with an optional line under it. */
@Composable
fun OctaveLargeTitle(
    text: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = OctaveTheme.colors
    Column(modifier = modifier) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onBackground,
        )
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onBackgroundSecondary,
            )
        }
    }
}

/** Section header with an optional trailing action. */
@Composable
fun OctaveSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            color = OctaveTheme.colors.onBackground,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/** Small glass chip: type, year, track count. */
@Composable
fun OctaveChip(
    text: String,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    modifier: Modifier = Modifier,
) {
    OctaveGlass(
        backdrop = backdrop,
        tier = tier,
        modifier = modifier.height(28.dp),
        shape = OctaveShapes.pill,
    ) {
        // Centred in the pill: left at the Box default this sat in the pill's top edge.
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = OctaveTheme.colors.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
                    .wrapContentSize(Alignment.Center),
        )
    }
}

/** The filled accent pill: Play, 52dp tall. */
@Composable
fun OctavePlayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val colors = OctaveTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, label = "playScale")
    Row(
        modifier =
            modifier
                .height(OctaveSize.playButton)
                .clip(OctaveShapes.pill)
                .background(colors.accent)
                .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
                .padding(horizontal = 24.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onAccent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = colors.onAccent,
        )
    }
}

/** Round glass button used for Shuffle/More and every icon-only action. */
@Composable
fun OctaveGlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = OctaveSize.playButton,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, label = "glassScale")
    OctaveGlass(
        backdrop = backdrop,
        tier = tier,
        modifier = modifier.size(size).graphicsLayer { scaleX = scale; scaleY = scale },
        shape = CircleShape,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = OctaveTheme.colors.onBackground,
            modifier =
                Modifier
                    .align(Alignment.Center)
                    .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
                    .padding(14.dp),
        )
    }
}

/** Filter chip row pill: accent when selected, quiet fill otherwise. */
@Composable
fun OctaveFilterPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OctaveTheme.colors
    Box(
        modifier =
            modifier
                .height(32.dp)
                .clip(OctaveShapes.pill)
                .background(if (selected) colors.accent else colors.onBackground.copy(alpha = 0.08f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
                .padding(horizontal = OctaveSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.onAccent else colors.onBackground,
            maxLines = 1,
        )
    }
}

/** Filled accent pill for retry and other one-off actions. */
@Composable
fun OctaveAccentPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OctaveTheme.colors
    Box(
        modifier =
            modifier
                .clip(OctaveShapes.pill)
                .background(colors.accent)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
                .padding(horizontal = OctaveSpacing.lg, vertical = OctaveSpacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = colors.onAccent,
        )
    }
}

/** Square cover with the Octave thumbnail radius. */
@Composable
fun OctaveArtwork(
    model: Any?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    shape: androidx.compose.ui.graphics.Shape = OctaveCoverShape,
) {
    Box(modifier.clip(shape).background(OctaveTheme.colors.glassTint)) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
    }
}

/**
 * A titled row of square cards: used by Genre, Search result rows and anywhere else
 * that shelves MediaCards. [cardSize] is the width; the artwork is square.
 */
@Composable
fun OctaveCardShelf(
    cards: List<MediaCard>,
    onOpen: (MediaCard) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    cardSize: Dp = 150.dp,
) {
    val colors = OctaveTheme.colors
    Column(modifier) {
        if (title != null) {
            OctaveSectionTitle(
                text = title,
                modifier =
                    Modifier.padding(
                        start = OctaveSpacing.screenMargin,
                        end = OctaveSpacing.screenMargin,
                        top = OctaveSpacing.lg,
                        bottom = OctaveSpacing.xs,
                    ),
            )
        }
        LazyRow(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = OctaveSpacing.screenMargin),
            horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.sm),
        ) {
            items(cards, key = { it.id }) { card ->
                Column(Modifier.width(cardSize).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onOpen(card) }) {
                    OctaveArtwork(
                        model = card.artworkUrl,
                        contentDescription = card.title,
                        shape = OctaveShapes.thumbnail,
                        modifier = Modifier.size(cardSize),
                    )
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (card.subtitle != null) {
                        Text(
                            text = card.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onBackgroundSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/** Empty state: a quiet title, one line, one action. */
@Composable
fun OctaveEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = OctaveTheme.colors
    Column(
        modifier = modifier.fillMaxWidth().padding(OctaveSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onBackgroundSecondary,
        )
        if (action != null) {
            Spacer(Modifier.height(16.dp))
            action()
        }
    }
}

@Composable
fun OctaveDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(OctaveTheme.colors.onBackground.copy(alpha = 0.08f)),
    )
}

/** Spotlight's own icon: two stacked cards, as the spec asks. */
@Composable
fun SpotlightGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier.size(size)) {
        val unit = this.size.width / 24f
        val radius = CornerRadius(3f * unit, 3f * unit)
        // Back card.
        drawRoundRect(
            color = tint.copy(alpha = 0.45f),
            topLeft = Offset(7f * unit, 4f * unit),
            size = Size(13f * unit, 16f * unit),
            cornerRadius = radius,
        )
        // Front card.
        drawRoundRect(
            color = tint,
            topLeft = Offset(4f * unit, 7f * unit),
            size = Size(14f * unit, 14f * unit),
            cornerRadius = radius,
        )
    }
}

/** A row that behaves like the detail rows: cover, two lines, trailing. */
@Composable
fun OctaveRow(
    title: String,
    subtitle: String?,
    coverUrl: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = OctaveTheme.colors
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(OctaveSize.trackRow)
                .clip(OctaveShapes.row)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
                .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OctaveArtwork(
            model = coverUrl,
            modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onBackgroundSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailing?.invoke()
    }
}

/** The 1dp specular rim used on covers and glass edges. */
@Composable
fun Modifier.octaveRim(shape: androidx.compose.ui.graphics.Shape = OctaveShapes.card): Modifier =
    border(1.dp, OctaveTheme.colors.rim.copy(alpha = 0.35f), shape)
