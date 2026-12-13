package com.maxrave.simpmusic.ui.octave

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.home.HomeCard
import com.maxrave.simpmusic.ui.home.OctaveHomeScreen
import com.maxrave.simpmusic.ui.home.toHomeSections
import com.maxrave.simpmusic.ui.library.LibraryData
import com.maxrave.simpmusic.ui.library.OctaveLibraryScreen
import com.maxrave.simpmusic.ui.local.LocalLibrary
import com.maxrave.simpmusic.ui.local.LocalMusicScreen
import com.maxrave.simpmusic.ui.local.LocalTrack
import com.maxrave.simpmusic.ui.media.MediaCard
import com.maxrave.simpmusic.ui.media.MediaTrack
import com.maxrave.simpmusic.ui.spotlight.SpotlightScreen
import com.maxrave.simpmusic.ui.spotlight.SpotlightItem

/**
 * The Octave app frame: a page that crossfades between Home, Spotlight and
 * Library (design spec §4.3) and the floating glass dock underneath it.
 *
 * Pages keep their own scroll/stack state while another tab is open. The dock and
 * a page share one backdrop capture, which is why the capture is passed in and
 * painted behind everything here.
 *
 * [miniPlayer] is a slot rather than part of this file so the app can keep its one
 * real player (queue, seek, expand). When it is present the pages are inset by its
 * height as well as the dock's, per the spec's space rule.
 */
@Composable
fun OctaveShell(
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    forYou: List<HomeItem>,
    newReleases: List<HomeItem>,
    onOpenAlbum: (String) -> Unit,
    onOpenPlaylist: (String) -> Unit,
    modifier: Modifier = Modifier,
    onPlay: ((SpotlightItem) -> Unit)? = null,
    onShuffle: ((SpotlightItem) -> Unit)? = null,
    onSpotlightArtworkChange: (String?) -> Unit = {},
    homeShelves: List<HomeItem> = emptyList(),
    homeLoading: Boolean = false,
    homeError: Boolean = false,
    onOpenHomeCard: (HomeCard) -> Unit = {},
    onRetryHome: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    library: LibraryData = LibraryData(),
    libraryLoading: Boolean = false,
    libraryError: Boolean = false,
    onOpenLibraryCard: (MediaCard) -> Unit = {},
    onPlayLibraryTrack: (MediaTrack) -> Unit = {},
    onShuffleOffline: (() -> Unit)? = null,
    onRetryLibrary: (() -> Unit)? = null,
    onCreatePlaylist: (() -> Unit)? = null,
    onSearch: ((String) -> Unit)? = null,
    miniPlayer: (@Composable () -> Unit)? = null,
    local: LocalLibrary = LocalLibrary(),
    localScanning: Boolean = false,
    localError: String? = null,
    showLocal: Boolean = true,
    onChooseLocalFolder: () -> Unit = {},
    onRescanLocal: () -> Unit = {},
    onPlayLocalTrack: (LocalTrack) -> Unit = {},
    onShuffleLocal: () -> Unit = {},
    audioAccessGranted: Boolean = false,
    onRequestAudioAccess: () -> Unit = {},
    onLoadMoreHome: (() -> Unit)? = null,
    onPlayHomeSong: ((com.maxrave.simpmusic.ui.home.HomeCard) -> Unit)? = null,
    pinnedItems: List<SpotlightItem> = emptyList(),
) {
    var tab by rememberSaveable { mutableStateOf(OctaveTab.SPOTLIGHT.name) }
    val selected = OctaveTab.valueOf(tab)
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val stateHolder = rememberSaveableStateHolder()
    val colors = OctaveTheme.colors
    // Animated, so the pages' bottom padding (and the pill's own height below) glide with the
    // mini player instead of jumping the moment a song starts or stops.
    val miniPlayerSpaceAnimated by
        animateDpAsState(
            targetValue = if (miniPlayer != null) miniPlayerSpace else 0.dp,
            animationSpec = tween(OctaveMotion.quickMs, easing = OctaveMotion.enterEasing),
            label = "miniPlayerSpace",
        )
    // The dock column sits on the navigation-bar inset, so the pages must reserve that too —
    // reserving only the pills left the last ~24dp (and the Spotlight actions row) under them.
    val navBarSpace =
        with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val bottomSpace = dockSpace + miniPlayerSpaceAnimated + navBarSpace
    // The slot is replaced by null when nothing plays; keep the last pill composed through the
    // exit animation instead of vanishing mid-shrink.
    var shownMiniPlayer by remember { mutableStateOf(miniPlayer) }
    SideEffect {
        if (miniPlayer != null) shownMiniPlayer = miniPlayer
    }

    // Leaving Spotlight clears the shell tint; its card callback sets it again on
    // return. Detail pages theme themselves from their own cover.
    LaunchedEffect(selected) {
        if (selected != OctaveTab.SPOTLIGHT) onSpotlightArtworkChange(null)
    }

    // Background before the inset padding, so the gradient is full-bleed: after it, the strip the
    // keyboard/nav bar vacates below the pills stayed unpainted (the black box). Only the static
    // insets pad this box — never IME: deriving the padding by excluding IME from safeDrawing
    // misfires mid-animation (animated vs final inset values), transiently padding the whole
    // content by the keyboard height on top of the dock's own lift. The dock Column below owns
    // IME + navigation bars, so the pills lift once.
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(colors.backgroundTop, colors.backgroundBottom),
                    ),
                )
                .windowInsetsPadding(
                    WindowInsets.statusBars
                        .union(WindowInsets.displayCutout)
                        .exclude(WindowInsets.navigationBars),
                ),
    ) {
        // The crossfade the header promises: a hard `when` swap read as a cut every time the
        // dock changed tab. Each page keeps its scroll/stack state in the holder, keyed by the
        // page the AnimatedContent hands this instance.
        AnimatedContent(
            targetState = selected,
            transitionSpec = {
                (fadeIn(tween(OctaveMotion.quickMs, easing = OctaveMotion.enterEasing)) +
                    scaleIn(tween(OctaveMotion.quickMs, easing = OctaveMotion.enterEasing), initialScale = 0.98f)) togetherWith
                    fadeOut(tween(OctaveMotion.quickMs / 2))
            },
            label = "octaveTab",
        ) { page ->
            stateHolder.SaveableStateProvider(page.name) {
                when (page) {
                OctaveTab.HOME ->
                    OctaveHomeScreen(
                        sections = remember(homeShelves) { homeShelves.toHomeSections() },
                        onOpenCard = onOpenHomeCard,
                        loading = homeLoading,
                        error = homeError,
                        onRetry = onRetryHome,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.fillMaxSize(),
                        bottomPadding = bottomSpace,
                        onLoadMore = onLoadMoreHome,
                        onPlaySong = onPlayHomeSong,
                    )

                OctaveTab.LIBRARY ->
                    OctaveLibraryScreen(
                        data = library,
                        backdrop = backdrop,
                        tier = tier,
                        onOpenCard = onOpenLibraryCard,
                        onPlayTrack = onPlayLibraryTrack,
                        onShuffleOffline = onShuffleOffline,
                        loading = libraryLoading,
                        error = libraryError,
                        onRetry = onRetryLibrary,
                        onCreatePlaylist = onCreatePlaylist,
                        modifier = Modifier.fillMaxSize(),
                        bottomPadding = bottomSpace,
                    )

                OctaveTab.LOCAL ->
                    LocalMusicScreen(
                        library = local,
                        scanning = localScanning,
                        error = localError,
                        onChooseFolder = onChooseLocalFolder,
                        onRescan = onRescanLocal,
                        onPlayTrack = onPlayLocalTrack,
                        onShuffle = onShuffleLocal,
                        modifier = Modifier.fillMaxSize(),
                        bottomPadding = bottomSpace,
                        audioAccessGranted = audioAccessGranted,
                        onRequestAudioAccess = onRequestAudioAccess,
                    )

                OctaveTab.SPOTLIGHT ->
                    SpotlightScreen(
                        forYou = forYou,
                        newReleases = newReleases,
                        tier = tier,
                        backdrop = backdrop,
                        onArtworkChange = onSpotlightArtworkChange,
                        onOpen = { item ->
                            when (item.kind) {
                                com.maxrave.simpmusic.ui.spotlight.SpotlightKind.ALBUM ->
                                    item.browseId?.let(onOpenAlbum)

                                com.maxrave.simpmusic.ui.spotlight.SpotlightKind.PLAYLIST ->
                                    item.playlistId?.let(onOpenPlaylist)
                            }
                        },
                        onPlay = onPlay,
                        onShuffle = onShuffle,
                        pinnedItems = pinnedItems,
                        modifier = Modifier.fillMaxSize().padding(bottom = bottomSpace),
                    )
                }
            }
        }

        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    // The canonical IME lift: ime ∪ navigationBars tracks the keyboard
                    // animation from the animated inset source and consumes what it pads,
                    // instead of manual getBottom() math that jumps to the final height
                    // while the keyboard is still sliding up.
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
        ) {
            AnimatedVisibility(
                visible = miniPlayer != null,
                enter = fadeIn(tween(OctaveMotion.quickMs, easing = OctaveMotion.enterEasing)) +
                    expandVertically(tween(OctaveMotion.quickMs, easing = OctaveMotion.enterEasing)),
                exit = fadeOut(tween(OctaveMotion.quickMs / 2)) +
                    shrinkVertically(tween(OctaveMotion.quickMs / 2)),
                label = "miniPlayer",
            ) {
                shownMiniPlayer?.invoke()
            }
            OctaveDock(
                backdrop = backdrop,
                tier = tier,
                selected = selected,
                onSelect = { tab = it.name },
                searchExpanded = searchExpanded,
                query = query,
                onQueryChange = { query = it },
                onSearchExpandedChange = { searchExpanded = it },
                onSearch = onSearch,
                tabs = if (showLocal) OctaveTab.entries else OctaveTab.entries.filter { it != OctaveTab.LOCAL },
                visible = true,
            )
        }
    }
}

/** Room the dock takes at the bottom of a page: the pill plus its vertical lift. */
private val dockSpace = OctaveSize.dockHeight + OctaveSize.dockLift * 2

/** Room the mini player adds above the dock: the pill plus the bar's vertical padding. */
private val miniPlayerSpace = OctaveSize.miniPlayerHeight + 8.dp
