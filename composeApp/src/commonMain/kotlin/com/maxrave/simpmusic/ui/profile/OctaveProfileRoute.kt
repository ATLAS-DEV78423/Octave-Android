package com.maxrave.simpmusic.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.simpmusic.ui.navigation.destination.home.AnalyticsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.AppLogDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.CreditDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.SettingsDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.MixForYouDestination
import com.maxrave.simpmusic.ui.navigation.destination.login.LoginDestination
import com.maxrave.simpmusic.ui.octave.ArtworkPalette
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.octave.OctaveTheme
import com.maxrave.simpmusic.ui.octave.isDarkAppTheme
import com.maxrave.simpmusic.viewModel.HomeViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * The profile page the Home avatar opens. The account name and picture are the
 * ones Home already loaded for its greeting, so the page opens instantly instead
 * of asking YouTube again.
 */
@Composable
fun OctaveProfileRoute(
    navController: NavHostController,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val accountInfo by homeViewModel.accountInfo.collectAsStateWithLifecycle()
    val signedIn by sharedViewModel.isUserLoggedInFlow().collectAsStateWithLifecycle(initialValue = false)
    val localTracking by
        sharedViewModel.getLocalTrackingEnabled().collectAsStateWithLifecycle(initialValue = DataStoreManager.FALSE)

    val profile =
        remember(accountInfo, signedIn, localTracking) {
            ProfileUi(
                name = accountInfo?.first,
                signedIn = signedIn,
                avatarUrl = accountInfo?.second,
                localTrackingEnabled = localTracking == DataStoreManager.TRUE,
            )
        }

    val isDark = isDarkAppTheme()
    OctaveTheme(palette = ArtworkPalette.neutralFor(isDark), isDark = isDark) {
        val colors = OctaveTheme.colors
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(colors.backgroundTop, colors.backgroundBottom)))
                    .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            OctaveProfileScreen(
                profile = profile,
                backdrop = backdrop,
                tier = tier,
                onBack = { navController.navigateUp() },
                onOpenSettings = { navController.navigate(SettingsDestination) },
                onOpenAccount = { navController.navigate(LoginDestination) },
                onOpenAbout = { navController.navigate(CreditDestination) },
                onOpenLogs = { navController.navigate(AppLogDestination) },
                onOpenMixForYou = { navController.navigate(MixForYouDestination) },
                onOpenAnalytics = { navController.navigate(AnalyticsDestination) },
            )
        }
    }
}
