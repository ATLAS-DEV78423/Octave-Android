package com.maxrave.simpmusic.ui.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.domain.extension.now
import com.maxrave.simpmusic.ui.octave.OctaveAccentPill
import com.maxrave.simpmusic.ui.octave.OctaveArtwork
import com.maxrave.simpmusic.ui.octave.OctaveEmptyState
import com.maxrave.simpmusic.ui.octave.OctaveLargeTitle
import com.maxrave.simpmusic.ui.octave.OctaveSectionTitle
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme
import com.maxrave.simpmusic.ui.icon.Person
import com.maxrave.simpmusic.ui.icon.SimpIcons

/**
 * Home (design spec §5): the greeting and the shelves the backend actually sends,
 * as rows of square covers. Loading, empty, error and pull-to-refresh are all
 * present; sections the data does not carry are not invented here.
 */
@Composable
fun OctaveHomeScreen(
    sections: List<HomeSection>,
    onOpenCard: (HomeCard) -> Unit,
    modifier: Modifier = Modifier,
    greeting: String = greetingFor(remember { now().hour }),
    loading: Boolean = false,
    error: Boolean = false,
    onRetry: (() -> Unit)? = null,
    onOpenMore: ((HomeSection) -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    bottomPadding: Dp = 0.dp,
) {
    var refreshing by remember { mutableStateOf(false) }
    LaunchedEffect(loading) {
        if (refreshing && !loading) refreshing = false
    }

    PullToRefreshBox(
        isRefreshing = refreshing && loading,
        onRefresh = {
            if (onRetry != null) {
                refreshing = true
                onRetry()
            }
        },
        modifier = modifier.fillMaxWidth(),
        state = rememberPullToRefreshState(),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = OctaveSpacing.xl + bottomPadding),
        ) {
            item {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                start = OctaveSpacing.screenMargin,
                                end = OctaveSpacing.xs,
                                top = OctaveSpacing.md,
                                bottom = OctaveSpacing.lg,
                            ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OctaveLargeTitle(
                        text = greeting,
                        modifier = Modifier.weight(1f),
                    )
                    if (onOpenSettings != null) {
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                imageVector = SimpIcons.Person,
                                contentDescription = "Profile and settings",
                                tint = OctaveTheme.colors.onBackground,
                            )
                        }
                    }
                }
            }

            when {
                loading && sections.isEmpty() -> item { HomeSkeleton() }

                error && sections.isEmpty() ->
                    item {
                        OctaveEmptyState(
                            title = "Couldn't load Home",
                            message = "Check your connection and try again.",
                            action =
                                if (onRetry != null) {
                                    {
                                        OctaveAccentPill(text = "Try again", onClick = onRetry)
                                    }
                                } else {
                                    null
                                },
                        )
                    }

                sections.isEmpty() ->
                    item {
                        OctaveEmptyState(
                            title = "Nothing here yet",
                            message = "Listen to something and your shelves will fill in.",
                        )
                    }

                else ->
                    sections.forEachIndexed { index, section ->
                        // Indexed keys: two shelves can share a title, and duplicate keys crash.
                        item(key = "title-$index") {
                            OctaveSectionTitle(
                                text = section.title,
                                modifier =
                                    Modifier.padding(
                                        start = OctaveSpacing.screenMargin,
                                        end = OctaveSpacing.screenMargin,
                                        bottom = OctaveSpacing.sm,
                                    ),
                                trailing =
                                    if (onOpenMore != null) {
                                        {
                                            Text(
                                                text = "See all",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = OctaveTheme.colors.accent,
                                                modifier =
                                                    Modifier
                                                        .clickable { onOpenMore(section) }
                                                        .padding(OctaveSpacing.xs),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                            )
                        }
                        item(key = "row-$index") {
                            HomeRow(
                                cards = section.cards,
                                onOpenCard = onOpenCard,
                            )
                        }
                        item(key = "spacer-$index") {
                            Spacer(Modifier.height(OctaveSpacing.lg))
                        }
                    }
            }
        }
    }
}

@Composable
private fun HomeRow(
    cards: List<HomeCard>,
    onOpenCard: (HomeCard) -> Unit,
) {
    val colors = OctaveTheme.colors
    LazyRow(
        contentPadding = PaddingValues(horizontal = OctaveSpacing.screenMargin),
        horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.sm),
    ) {
        items(cards, key = { it.id }) { card ->
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(if (pressed) 0.96f else 1f, label = "cardScale")
            Column(
                modifier =
                    Modifier
                        .width(150.dp)
                        .clickable(interactionSource = interactionSource, indication = LocalIndication.current) { onOpenCard(card) }
                        .graphicsLayer { scaleX = scale; scaleY = scale },
            ) {
                OctaveArtwork(
                    model = card.coverUrl,
                    contentDescription = card.title,
                    shape = RoundedCornerShape(OctaveSpacing.sm),
                    modifier = Modifier.size(150.dp),
                )
                Spacer(Modifier.height(OctaveSpacing.xs))
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onBackground,
                    maxLines = 2,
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

/** Same geometry as the real rows, pulsing while the feed loads. */
@Composable
private fun HomeSkeleton() {
    val colors = OctaveTheme.colors
    val alpha by
        rememberInfiniteTransition(label = "homeSkeleton")
            .animateFloat(
                initialValue = 0.35f,
                targetValue = 0.7f,
                animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                label = "homeSkeletonAlpha",
            )
    Column(
        modifier = Modifier.padding(horizontal = OctaveSpacing.screenMargin),
        verticalArrangement = Arrangement.spacedBy(OctaveSpacing.lg),
    ) {
        repeat(3) {
            Column {
                Box(
                    Modifier
                        .width(140.dp)
                        .height(22.dp)
                        .clip(OctaveShapes.row)
                        .background(colors.onBackground.copy(alpha = alpha * 0.25f)),
                )
                Spacer(Modifier.height(OctaveSpacing.md))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.sm)) {
                    items(4) {
                        Column {
                            Box(
                                Modifier
                                    .size(150.dp)
                                    .clip(RoundedCornerShape(OctaveSpacing.sm))
                                    .background(colors.onBackground.copy(alpha = alpha * 0.18f)),
                            )
                            Spacer(Modifier.height(OctaveSpacing.xs))
                            Box(
                                Modifier
                                    .width(110.dp)
                                    .height(14.dp)
                                    .clip(OctaveShapes.row)
                                    .background(colors.onBackground.copy(alpha = alpha * 0.2f)),
                            )
                        }
                    }
                }
            }
        }
    }
}
