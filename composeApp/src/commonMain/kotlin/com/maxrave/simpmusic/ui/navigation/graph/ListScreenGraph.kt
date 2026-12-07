package com.maxrave.simpmusic.ui.navigation.graph

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.BrowseDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.LocalPlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.MoreAlbumsDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PodcastDestination
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.detail.OctaveAlbumRoute
import com.maxrave.simpmusic.ui.detail.OctavePlaylistRoute
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.screen.library.LocalPlaylistScreen
import com.maxrave.simpmusic.ui.screen.other.AlbumScreen
import com.maxrave.simpmusic.ui.screen.other.ArtistScreen
import com.maxrave.simpmusic.ui.screen.other.BrowseScreen
import com.maxrave.simpmusic.ui.screen.other.MoreAlbumsScreen
import com.maxrave.simpmusic.ui.screen.other.PlaylistScreen
import com.maxrave.simpmusic.ui.screen.other.PodcastScreen
import com.maxrave.simpmusic.ui.theme.ForceDarkContent

@ExperimentalMaterial3Api
@ExperimentalFoundationApi
fun NavGraphBuilder.listScreenGraph(
    innerPadding: PaddingValues,
    navController: NavController,
    backdrop: PlatformBackdrop? = null,
    tier: GlassTier = GlassTier.FLAT,
) {
    // With the Octave shell behind it (the phone experience) a card opens the Octave
    // detail page, so the page matches the card that opened it. Everywhere else the
    // previous screens stay, because they draw chrome those layouts still rely on.
    // Detail pages enter with a shorter, partial slide: the NavHost default slides both
    // full screens for 300ms, which is most of the perceived open lag on this page.
    val detailEnter =
        fadeIn(tween(180)) + slideInHorizontally(tween(180)) { -it / 3 }
    val detailExit =
        fadeOut(tween(120)) + slideOutHorizontally(tween(120)) { it / 3 }
    screen<AlbumDestination>(
        enterTransition = detailEnter,
        exitTransition = detailExit,
        popEnterTransition = detailEnter,
        popExitTransition = detailExit,
    ) { entry ->
        val data = entry.toRoute<AlbumDestination>()
        ForceDarkContent {
            if (backdrop != null) {
                OctaveAlbumRoute(
                    navController = navController,
                    browseId = data.browseId,
                    backdrop = backdrop,
                    tier = tier,
                )
            } else {
                AlbumScreen(
                    browseId = data.browseId,
                    navController = navController,
                )
            }
        }
    }
    screen<ArtistDestination> { entry ->
        val data = entry.toRoute<ArtistDestination>()
        ForceDarkContent {
            ArtistScreen(
                channelId = data.channelId,
                navController = navController,
            )
        }
    }
    screen<LocalPlaylistDestination> { entry ->
        val data = entry.toRoute<LocalPlaylistDestination>()
        ForceDarkContent {
            LocalPlaylistScreen(
                id = data.id,
                navController = navController,
            )
        }
    }
    screen<MoreAlbumsDestination> { entry ->
        val data = entry.toRoute<MoreAlbumsDestination>()
        MoreAlbumsScreen(
            innerPadding = innerPadding,
            navController = navController,
            type = data.type,
            id = data.id,
        )
    }
    screen<BrowseDestination> { entry ->
        val data = entry.toRoute<BrowseDestination>()
        BrowseScreen(
            innerPadding = innerPadding,
            navController = navController,
            browseId = data.browseId,
            params = data.params,
            title = data.title,
        )
    }
    screen<PlaylistDestination>(
        enterTransition = detailEnter,
        exitTransition = detailExit,
        popEnterTransition = detailEnter,
        popExitTransition = detailExit,
    ) { entry ->
        val data = entry.toRoute<PlaylistDestination>()
        ForceDarkContent {
            if (backdrop != null) {
                OctavePlaylistRoute(
                    navController = navController,
                    playlistId = data.playlistId,
                    isYourYouTubePlaylist = data.isYourYouTubePlaylist,
                    backdrop = backdrop,
                    tier = tier,
                )
            } else {
                PlaylistScreen(
                    playlistId = data.playlistId,
                    isYourYouTubePlaylist = data.isYourYouTubePlaylist,
                    navController = navController,
                )
            }
        }
    }
    screen<PodcastDestination> { entry ->
        val data = entry.toRoute<PodcastDestination>()
        ForceDarkContent {
            PodcastScreen(
                podcastId = data.podcastId,
                navController = navController,
            )
        }
    }
}
