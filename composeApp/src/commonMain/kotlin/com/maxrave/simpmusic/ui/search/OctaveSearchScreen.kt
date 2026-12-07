package com.maxrave.simpmusic.ui.search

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.octave.OctaveAccentPill
import com.maxrave.simpmusic.ui.octave.OctaveArtwork
import com.maxrave.simpmusic.ui.octave.OctaveFilterPill
import com.maxrave.simpmusic.ui.octave.OctaveEmptyState
import com.maxrave.simpmusic.ui.octave.OctaveRow
import com.maxrave.simpmusic.ui.octave.OctaveSectionTitle
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme
import com.maxrave.simpmusic.ui.octave.SearchFilter
import com.maxrave.simpmusic.ui.octave.SearchUiState

/**
 * Search (design spec §8). Before submit it shows recents, charts and genres;
 * while typing, suggestions only; after submit, the result groups behind filter
 * chips. The query is saved to recents by [SearchUiState.submit], not per keystroke.
 */
@Composable
fun OctaveSearchScreen(
    state: SearchUiState,
    results: SearchResults,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    onFilterChange: (SearchFilter) -> Unit,
    onForgetRecent: (String) -> Unit,
    onOpenCard: (MediaCard) -> Unit,
    onPlayTrack: (MediaTrack) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    charts: List<MediaCard> = emptyList(),
    genres: List<MediaCard> = emptyList(),
    suggestions: List<String> = emptyList(),
    loading: Boolean = false,
    error: Boolean = false,
    onRetry: (() -> Unit)? = null,
    bottomPadding: Dp = 0.dp,
) {
    val colors = OctaveTheme.colors
    val focus = remember { FocusRequester() }
    // Arriving straight from the dock's field with a query already sent: raising the
    // keyboard over the results would hide the very thing the user searched for.
    LaunchedEffect(Unit) {
        if (!state.submitted) {
            // The field is only just composed; requestFocus() before its node is laid
            // out throws and takes the page down with it. Nothing needs to happen on
            // the opening frame, so wait for the next one.
            withFrameNanos { }
            focus.requestFocus()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        start = OctaveSpacing.xs,
                        end = OctaveSpacing.screenMargin,
                        top = OctaveSpacing.md,
                        bottom = OctaveSpacing.sm,
                    ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                Icon(
                    imageVector = SimpIcons.ArrowBackIosNew,
                    contentDescription = "Back",
                    tint = colors.onBackground,
                    modifier =
                        Modifier
                            .clickable(onClick = onBack)
                            .padding(OctaveSpacing.sm)
                            .size(20.dp),
                )
            } else {
                Spacer(Modifier.width(OctaveSpacing.xs))
            }
            SearchField(
                query = state.query,
                onQueryChange = onQueryChange,
                onSubmit = onSubmit,
                onClear = onClear,
                focus = focus,
                modifier = Modifier.weight(1f),
            )
        }

        if (!state.submitted) {
            LazyColumn(contentPadding = PaddingValues(bottom = OctaveSpacing.xl + bottomPadding)) {
                if (state.showSuggestions && suggestions.isNotEmpty()) {
                    items(suggestions) { suggestion ->
                        OctaveRow(
                            title = suggestion,
                            subtitle = null,
                            coverUrl = null,
                            onClick = {
                                onQueryChange(suggestion)
                                onSubmit()
                            },
                            modifier = Modifier.padding(horizontal = OctaveSpacing.screenMargin),
                            trailing = {
                                Icon(
                                    imageVector = SimpIcons.Search,
                                    contentDescription = null,
                                    tint = colors.onBackgroundSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        )
                    }
                } else {
                    if (state.recents.isNotEmpty()) {
                        item {
                            OctaveSectionTitle(
                                text = "Recent searches",
                                modifier =
                                    Modifier.padding(
                                        start = OctaveSpacing.screenMargin,
                                        end = OctaveSpacing.screenMargin,
                                        bottom = OctaveSpacing.xs,
                                    ),
                                trailing = {
                                    Text(
                                        text = "Clear",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.accent,
                                        modifier =
                                            Modifier
                                                .clickable { state.recents.forEach(onForgetRecent) }
                                                .padding(OctaveSpacing.xs),
                                    )
                                },
                            )
                        }
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = OctaveSpacing.screenMargin),
                                horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.xs),
                            ) {
                                items(state.recents) { recent ->
                                    Box(
                                        Modifier
                                            .height(32.dp)
                                            .clip(OctaveShapes.pill)
                                            .background(colors.onBackground.copy(alpha = 0.08f))
                                            .clickable {
                                                onQueryChange(recent)
                                                onSubmit()
                                            }
                                            .padding(horizontal = OctaveSpacing.md),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = recent,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.onBackground,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (charts.isNotEmpty()) {
                        item {
                            OctaveSectionTitle(
                                text = "Charts",
                                modifier =
                                    Modifier.padding(
                                        start = OctaveSpacing.screenMargin,
                                        end = OctaveSpacing.screenMargin,
                                        top = OctaveSpacing.lg,
                                        bottom = OctaveSpacing.xs,
                                    ),
                            )
                        }
                        item {
                            ChartRow(charts = charts, onOpen = onOpenCard)
                        }
                    }

                    if (genres.isNotEmpty()) {
                        item {
                            OctaveSectionTitle(
                                text = "Genres",
                                modifier =
                                    Modifier.padding(
                                        start = OctaveSpacing.screenMargin,
                                        end = OctaveSpacing.screenMargin,
                                        top = OctaveSpacing.lg,
                                        bottom = OctaveSpacing.xs,
                                    ),
                            )
                        }
                        itemsIndexed(genres.chunked(2)) { row, pair ->
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = OctaveSpacing.screenMargin,
                                            vertical = 4.dp,
                                        ),
                                horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.sm),
                            ) {
                                pair.forEachIndexed { column, genre ->
                                    GenreTile(
                                        genre = genre,
                                        index = row * 2 + column,
                                        onClick = { onOpenCard(genre) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    if (charts.isEmpty() && genres.isEmpty() && state.recents.isEmpty()) {
                        item {
                            OctaveEmptyState(
                                title = "Search",
                                message = "Find songs, albums, artists and playlists.",
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = OctaveSpacing.xl + bottomPadding)) {
                item {
                    LazyRow(
                        contentPadding =
                            PaddingValues(
                                horizontal = OctaveSpacing.screenMargin,
                                vertical = OctaveSpacing.sm,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.xs),
                    ) {
                        items(SearchFilter.entries) { filter ->
                            OctaveFilterPill(
                                text = filter.label,
                                selected = filter == state.filter,
                                onClick = { onFilterChange(filter) },
                            )
                        }
                    }
                }

                when {
                    error ->
                        item {
                            OctaveEmptyState(
                                title = "Couldn't search",
                                message = "Check your connection and try again.",
                                action = onRetry?.let { retry -> { OctaveAccentPill(text = "Try again", onClick = retry) } },
                            )
                        }

                    loading ->
                        item {
                            Box(
                                Modifier
                                    .padding(OctaveSpacing.screenMargin)
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(OctaveShapes.card)
                                    .background(colors.onBackground.copy(alpha = 0.06f)),
                            )
                        }

                    results.isEmpty ->
                        item {
                            OctaveEmptyState(
                                title = "No results for \"${state.query}\"",
                                message = "Check the spelling, or try a different search.",
                            )
                        }

                    else -> {
                        val visible = results.filtered(state.filter)
                        val top = visible.topResult()
                        if (state.filter == SearchFilter.ALL && top != null) {
                            item {
                                OctaveSectionTitle(
                                    text = "Top result",
                                    modifier =
                                        Modifier.padding(
                                            start = OctaveSpacing.screenMargin,
                                            end = OctaveSpacing.screenMargin,
                                            top = OctaveSpacing.xs,
                                            bottom = OctaveSpacing.xs,
                                        ),
                                )
                            }
                            item {
                                TopResult(card = top, onClick = { onOpenCard(top) })
                            }
                        }
                        if (visible.songs.isNotEmpty()) {
                            item {
                                OctaveSectionTitle(
                                    text = "Songs",
                                    modifier =
                                        Modifier.padding(
                                            start = OctaveSpacing.screenMargin,
                                            end = OctaveSpacing.screenMargin,
                                            top = OctaveSpacing.lg,
                                            bottom = OctaveSpacing.xs,
                                        ),
                                )
                            }
                            items(visible.songs.take(4)) { track ->
                                OctaveRow(
                                    title = track.title,
                                    subtitle = track.subtitle,
                                    coverUrl = track.artworkUrl,
                                    onClick = { onPlayTrack(track) },
                                    modifier = Modifier.padding(horizontal = OctaveSpacing.screenMargin),
                                    trailing = {
                                        if (track.timeLabel.isNotEmpty()) {
                                            Text(
                                                text = track.timeLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onBackgroundSecondary,
                                            )
                                        }
                                    },
                                )
                            }
                        }
                        resultRow("Albums", visible.albums, onOpenCard)
                        resultRow("Artists", visible.artists, onOpenCard)
                        resultRow("Playlists", visible.playlists, onOpenCard)
                    }
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.resultRow(
    title: String,
    cards: List<MediaCard>,
    onOpen: (MediaCard) -> Unit,
) {
    if (cards.isEmpty()) return
    item {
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
    item {
        LazyRow(
            contentPadding = PaddingValues(horizontal = OctaveSpacing.screenMargin),
            horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.sm),
        ) {
            items(cards, key = { it.id }) { card ->
                Column(Modifier.width(120.dp).clickable { onOpen(card) }) {
                    OctaveArtwork(
                        model = card.artworkUrl,
                        contentDescription = card.title,
                        shape = RoundedCornerShape(OctaveSpacing.sm),
                        modifier = Modifier.size(120.dp),
                    )
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OctaveTheme.colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private val SearchFilter.label: String
    get() =
        when (this) {
            SearchFilter.ALL -> "All"
            SearchFilter.SONGS -> "Songs"
            SearchFilter.ALBUMS -> "Albums"
            SearchFilter.ARTISTS -> "Artists"
            SearchFilter.PLAYLISTS -> "Playlists"
        }

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    focus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val colors = OctaveTheme.colors
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(OctaveSpacing.sm))
                .background(colors.onBackground.copy(alpha = 0.08f))
                .padding(horizontal = OctaveSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = SimpIcons.Search,
            contentDescription = null,
            tint = colors.onBackgroundSecondary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(OctaveSpacing.xs))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onBackground),
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            modifier = Modifier.weight(1f).focusRequester(focus),
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onBackgroundSecondary,
                        )
                    }
                    inner()
                }
            },
        )
        if (query.isNotEmpty()) {
            Icon(
                imageVector = SimpIcons.Close,
                contentDescription = "Clear",
                tint = colors.onBackgroundSecondary,
                modifier =
                    Modifier
                        .clickable(onClick = onClear)
                        .padding(OctaveSpacing.xxs)
                        .size(18.dp),
            )
        }
    }
}

@Composable
private fun ChartRow(
    charts: List<MediaCard>,
    onOpen: (MediaCard) -> Unit,
) {
    val colors = OctaveTheme.colors
    LazyRow(
        contentPadding = PaddingValues(horizontal = OctaveSpacing.screenMargin),
        horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.sm),
    ) {
        items(charts, key = { it.id }) { chart ->
            Box(
                modifier =
                    Modifier
                        .width(200.dp)
                        .height(120.dp)
                        .clip(OctaveShapes.row)
                        .clickable { onOpen(chart) },
            ) {
                OctaveArtwork(
                    model = chart.artworkUrl,
                    contentDescription = chart.title,
                    shape = RoundedCornerShape(OctaveSpacing.sm),
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(androidx.compose.ui.graphics.Color.Transparent, colors.scrim),
                            ),
                        ),
                )
                Text(
                    text = chart.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = androidx.compose.ui.graphics.Color.White,
                    modifier =
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(OctaveSpacing.sm),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun GenreTile(
    genre: MediaCard,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OctaveTheme.colors
    val tint = lerp(colors.backgroundTop, colors.accent, 0.18f + 0.12f * (index % 4))
    Box(
        modifier =
            modifier
                .height(88.dp)
                .clip(OctaveShapes.row)
                .background(tint)
                .clickable(onClick = onClick)
                .padding(OctaveSpacing.sm),
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            text = genre.title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TopResult(
    card: MediaCard,
    onClick: () -> Unit,
) {
    val colors = OctaveTheme.colors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = OctaveSpacing.screenMargin)
                .clip(OctaveShapes.row)
                .background(colors.onBackground.copy(alpha = 0.06f))
                .clickable(onClick = onClick)
                .padding(OctaveSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OctaveArtwork(
            model = card.artworkUrl,
            contentDescription = card.title,
            shape = RoundedCornerShape(OctaveSpacing.sm),
            modifier = Modifier.size(72.dp),
        )
        Spacer(Modifier.width(OctaveSpacing.sm))
        Column(Modifier.weight(1f)) {
            Text(
                text = card.title,
                style = MaterialTheme.typography.titleMedium,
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
