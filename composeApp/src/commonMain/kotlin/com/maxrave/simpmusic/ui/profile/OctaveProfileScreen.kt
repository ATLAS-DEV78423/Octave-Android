package com.maxrave.simpmusic.ui.profile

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.ArrowForwardIos
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.octave.GlassTier
import com.maxrave.simpmusic.ui.octave.OctaveArtwork
import com.maxrave.simpmusic.ui.octave.OctaveGlass
import com.maxrave.simpmusic.ui.octave.OctaveGlassIconButton
import com.maxrave.simpmusic.ui.octave.OctaveLargeTitle
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme

/**
 * Profile (design spec §11): who is signed in, then the account, app and about
 * sections. Reached from the avatar on Home.
 */
@Composable
fun OctaveProfileScreen(
    profile: ProfileUi,
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLogs: (() -> Unit)? = null,
    onOpenMixForYou: (() -> Unit)? = null,
    onOpenAnalytics: (() -> Unit)? = null,
    appVersion: String? = null,
    bottomPadding: Dp = 0.dp,
) {
    val colors = OctaveTheme.colors
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = OctaveSpacing.xl + bottomPadding),
    ) {
        item {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            start = OctaveSpacing.xs,
                            end = OctaveSpacing.screenMargin,
                            top = OctaveSpacing.md,
                        ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OctaveGlassIconButton(
                    icon = SimpIcons.ArrowBackIosNew,
                    contentDescription = "Back",
                    backdrop = backdrop,
                    tier = tier,
                    onClick = onBack,
                    size = 40.dp,
                )
                Spacer(Modifier.size(OctaveSpacing.xs))
                OctaveLargeTitle(text = "Profile")
            }
        }

        item {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = OctaveSpacing.screenMargin, vertical = OctaveSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (profile.avatarUrl != null) {
                    OctaveArtwork(
                        model = profile.avatarUrl,
                        contentDescription = profile.displayName,
                        shape = CircleShape,
                        modifier = Modifier.size(72.dp),
                    )
                } else {
                    Box(
                        Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(colors.accent.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = profile.initials,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.accent,
                        )
                    }
                }
                Spacer(Modifier.size(OctaveSpacing.md))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    profile.handle?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onBackgroundSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = if (profile.signedIn) "Signed in to YouTube" else "Not signed in",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onBackgroundSecondary,
                    )
                }
            }
        }

        item { GroupLabel("Account") }
        item {
            Group(backdrop = backdrop, tier = tier) {
                ProfileRow(
                    title = if (profile.signedIn) "Manage YouTube account" else "Sign in to YouTube",
                    subtitle = "Playlists, likes and your library follow the account",
                    onClick = onOpenAccount,
                )
            }
        }

        // The gated listening pages: Mix for You needs a sign-in, Analytics needs local
        // tracking — the same gates the old bottom-bar tabs used, now reachable on a phone.
        val showMix = profile.showMixForYou && onOpenMixForYou != null
        val showAnalytics = profile.showAnalytics && onOpenAnalytics != null
        if (showMix || showAnalytics) {
            item { GroupLabel("Listening") }
            item {
                Group(backdrop = backdrop, tier = tier) {
                    var firstRow = true
                    if (showMix) {
                        ProfileRow(
                            title = "Mix for You",
                            subtitle = "Made from your YouTube listening",
                            onClick = { onOpenMixForYou?.invoke() },
                        )
                        firstRow = false
                    }
                    if (showAnalytics) {
                        if (!firstRow) Divider()
                        ProfileRow(title = "Analytics", subtitle = "Your listening stats", onClick = { onOpenAnalytics?.invoke() })
                    }
                }
            }
        }

        item { GroupLabel("App") }
        item {
            Group(backdrop = backdrop, tier = tier) {
                ProfileRow(title = "Settings", subtitle = "Appearance, playback and storage", onClick = onOpenSettings)
                if (onOpenLogs != null) {
                    Divider()
                    ProfileRow(title = "App logs", subtitle = "What the app recorded this session", onClick = onOpenLogs)
                }
            }
        }

        item { GroupLabel("About") }
        item {
            Group(backdrop = backdrop, tier = tier) {
                ProfileRow(
                    title = "Credits",
                    subtitle = appVersion?.let { "Octave $it" } ?: "The people behind Octave",
                    onClick = onOpenAbout,
                )
            }
        }
    }
}

@Composable
private fun GroupLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = OctaveTheme.colors.onBackgroundSecondary,
        modifier =
            Modifier.padding(
                start = OctaveSpacing.screenMargin + OctaveSpacing.xs,
                end = OctaveSpacing.screenMargin,
                top = OctaveSpacing.lg,
                bottom = OctaveSpacing.xs,
            ),
    )
}

@Composable
private fun Group(
    backdrop: PlatformBackdrop,
    tier: GlassTier,
    content: @Composable () -> Unit,
) {
    OctaveGlass(
        backdrop = backdrop,
        tier = tier,
        modifier = Modifier.fillMaxWidth().padding(horizontal = OctaveSpacing.screenMargin),
        shape = OctaveShapes.card,
    ) {
        Column(Modifier.fillMaxWidth().padding(vertical = OctaveSpacing.xxs)) {
            content()
        }
    }
}

@Composable
private fun Divider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(start = OctaveSpacing.md)
            .background(OctaveTheme.colors.onBackground.copy(alpha = 0.08f)),
    )
}

@Composable
private fun ProfileRow(
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
) {
    val colors = OctaveTheme.colors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = OctaveSpacing.md, vertical = OctaveSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onBackground,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onBackgroundSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(
            imageVector = SimpIcons.ArrowForwardIos,
            contentDescription = null,
            tint = colors.onBackgroundSecondary,
            modifier = Modifier.size(14.dp),
        )
    }
}
