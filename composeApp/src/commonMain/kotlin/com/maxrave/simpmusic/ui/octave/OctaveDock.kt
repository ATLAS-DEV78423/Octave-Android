package com.maxrave.simpmusic.ui.octave

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.Home
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.MusicNote
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.SimpIcons

/** The dock destinations (design spec §4.1, plus the Local files tab). */
enum class OctaveTab { HOME, SPOTLIGHT, LIBRARY, LOCAL }

/**
 * Floating glass dock: Home, Spotlight, Library, plus a separate search circle
 * that morphs the dock into a search field (§4.1, §4.4).
 */
@Composable
fun OctaveDock(
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    selected: OctaveTab,
    onSelect: (OctaveTab) -> Unit,
    searchExpanded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    tabs: List<OctaveTab> = OctaveTab.entries,
    onSearch: ((String) -> Unit)? = null,
    visible: Boolean = true,
) {
    val colors = OctaveTheme.colors
    var pressedIndex by remember { mutableIntStateOf(-1) }
    var tabsWidthPx by remember { mutableIntStateOf(0) }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandHorizontally(),
        exit = fadeOut() + shrinkHorizontally(),
    ) {
        Row(
            modifier =
                modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = OctaveSize.dockInset,
                        vertical = OctaveSize.dockLift,
                    ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OctaveGlass(
                backdrop = backdrop,
                tier = tier,
                modifier = Modifier.weight(1f).height(OctaveSize.dockHeight),
                shape = OctaveShapes.pill,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (searchExpanded) {
                        SearchField(
                            query = query,
                            onQueryChange = onQueryChange,
                            onBack = { onSearchExpandedChange(false) },
                            onSubmit = { onSearch?.invoke(query) },
                        )
                    } else {
                        // One glass lens slides between the tabs and follows a press before it
                        // commits, the way iOS 26's magnetic lens does. It replaces the
                        // per-tab filled cell, whose stretched pill read as a square behind
                        // whichever icon was tapped.
                        val density = LocalDensity.current
                        val slot = with(density) { tabsWidthPx.toDp() / tabs.size.coerceAtLeast(1) }
                        val lensIndex =
                            (if (pressedIndex in tabs.indices) pressedIndex else tabs.indexOf(selected)).coerceAtLeast(0)
                        val lensOffset by animateDpAsState(
                            targetValue = slot * lensIndex + (slot - OctaveSize.dockLens) / 2,
                            animationSpec =
                                spring(
                                    dampingRatio = 0.8f,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            label = "dockLens",
                        )
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .onSizeChanged { tabsWidthPx = it.width },
                        ) {
                            Box(
                                Modifier
                                    .offset(x = lensOffset)
                                    .align(Alignment.CenterStart)
                                    .size(OctaveSize.dockLens)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                colors.accent.copy(alpha = 0.30f),
                                                colors.accent.copy(alpha = 0.08f),
                                            ),
                                        ),
                                    ).border(0.5.dp, colors.accent.copy(alpha = 0.40f), CircleShape),
                            )
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                tabs.forEachIndexed { i, tab ->
                                    DockTab(
                                        tab = tab,
                                        index = i,
                                        pressedIndex = pressedIndex,
                                        onPressChange = { pressing ->
                                            pressedIndex = if (pressing) i else if (pressedIndex == i) -1 else pressedIndex
                                        },
                                        selected = tab == selected,
                                        tint = colors.onBackground,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onSelect(tab) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = !searchExpanded,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally(),
            ) {
                Row {
                    Spacer(Modifier.width(12.dp))
                    OctaveGlass(
                        backdrop = backdrop,
                        tier = tier,
                        modifier = Modifier.size(OctaveSize.searchCircle),
                        shape = CircleShape,
                    ) {
                        Icon(
                            imageVector = SimpIcons.Search,
                            contentDescription = null,
                            tint = colors.onBackground,
                            modifier =
                                Modifier
                                    .align(Alignment.Center)
                                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSearchExpandedChange(true) }
                                    .padding(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockTab(
    tab: OctaveTab,
    index: Int,
    pressedIndex: Int,
    onPressChange: (Boolean) -> Unit,
    selected: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    LaunchedEffect(pressed) { onPressChange(pressed) }
    val magneticScale =
        if (pressedIndex >= 0) {
            val dist = kotlin.math.abs(index - pressedIndex)
            when (dist) {
                0 -> 1.25f
                1 -> 0.85f
                else -> 0.95f
            }
        } else if (selected) {
            1.1f
        } else {
            1f
        }
    val scale by animateFloatAsState(magneticScale, animationSpec = OctaveMotion.smooth, label = "dockMag")
    Box(
        modifier =
            modifier
                .fillMaxHeight()
                .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // Magnetic micro-interaction: the pressed tab grows, its neighbours lean in; the
        // lens itself is drawn once by the dock and slides under the icon.
        Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
            DockIcon(tab = tab, tint = tint.copy(alpha = if (selected) 1f else 0.65f))
        }
    }
}

@Composable
private fun DockIcon(
    tab: OctaveTab,
    tint: Color,
) {
    val icon: ImageVector? =
        when (tab) {
            OctaveTab.HOME -> SimpIcons.Home
            OctaveTab.LIBRARY -> SimpIcons.LibraryMusic
            OctaveTab.LOCAL -> SimpIcons.MusicNote
            OctaveTab.SPOTLIGHT -> null
        }
    if (icon != null) {
        Icon(imageVector = icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(24.dp))
    } else {
        SpotlightGlyph(tint = tint, size = 24.dp)
    }
}

private val OctaveTab.label: String
    get() =
        when (this) {
            OctaveTab.HOME -> "Home"
            OctaveTab.SPOTLIGHT -> "Spotlight"
            OctaveTab.LIBRARY -> "Library"
            OctaveTab.LOCAL -> "Local"
        }

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
) {
    val colors = OctaveTheme.colors
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        // The field expands in through AnimatedVisibility, so on the frame it is composed
        // its focus node is not attached yet and requestFocus() throws (the dock's search
        // button used to do nothing: the throw killed the frame and the field never opened).
        // One frame later the node is laid out and focus can be taken.
        withFrameNanos { }
        focusRequester.requestFocus()
        keyboard?.show()
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = SimpIcons.ArrowBackIosNew,
            contentDescription = "Close search",
            tint = colors.onBackground,
            modifier =
                Modifier
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onBack)
                    .padding(12.dp)
                    .size(20.dp),
        )
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onBackground),
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions =
                KeyboardOptions(
                    imeAction = ImeAction.Search,
                ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    keyboard?.hide()
                    onSubmit()
                },
            ),
            modifier = Modifier.weight(1f).focusRequester(focusRequester),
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
        Spacer(Modifier.width(8.dp))
        // The magnifier is the field's search button: tapping it submits, the same as
        // the keyboard's search action. It used to be decoration that did nothing.
        Icon(
            imageVector = SimpIcons.Search,
            contentDescription = "Search",
            tint = colors.onBackgroundSecondary,
            modifier =
                Modifier
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        keyboard?.hide()
                        onSubmit()
                    }.padding(OctaveSpacing.xxs)
                    .size(20.dp),
        )
    }
}
