package com.maxrave.simpmusic.ui.settings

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.ArrowForwardIos
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.octave.GlassQuality
import com.maxrave.simpmusic.ui.octave.OctaveFilterPill
import com.maxrave.simpmusic.ui.octave.OctaveLargeTitle
import com.maxrave.simpmusic.ui.octave.OctaveShapes
import com.maxrave.simpmusic.ui.octave.OctaveSpacing
import com.maxrave.simpmusic.ui.octave.OctaveTheme

/**
 * Settings (design spec §11): Appearance controls that really change the UI
 * (dynamic colour, glass quality, reduce motion), then the sections the caller can
 * open. Sections without a destination are not drawn.
 */
@Composable
fun OctaveSettingsScreen(
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    glassQuality: GlassQuality,
    onGlassQualityChange: (GlassQuality) -> Unit,
    reduceMotion: Boolean,
    onReduceMotionChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    aboutVersion: String? = null,
    onOpenPlayback: (() -> Unit)? = null,
    onOpenStorage: (() -> Unit)? = null,
    onOpenAccount: (() -> Unit)? = null,
    onOpenAbout: (() -> Unit)? = null,
) {
    val colors = OctaveTheme.colors
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = OctaveSpacing.xl),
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
                Icon(
                    imageVector = SimpIcons.ArrowBackIosNew,
                    contentDescription = "Back",
                    tint = colors.onBackground,
                    modifier =
                        Modifier
                            .clip(OctaveShapes.circle)
                            .clickable(onClick = onBack)
                            .padding(OctaveSpacing.sm)
                            .size(20.dp),
                )
                OctaveLargeTitle(text = "Settings")
            }
        }

        item { GroupLabel("Appearance") }
        item {
            Group {
                ToggleRow(
                    title = "Dynamic colour",
                    subtitle = "Tint the app with the playing artwork",
                    checked = dynamicColor,
                    onCheckedChange = onDynamicColorChange,
                )
                Divider()
                Column(Modifier.padding(OctaveSpacing.md)) {
                    Text(
                        text = "Glass quality",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onBackground,
                    )
                    Text(
                        text = "How much blur the dock and sheets use",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onBackgroundSecondary,
                    )
                    Spacer(Modifier.height(OctaveSpacing.sm))
                    Row(horizontalArrangement = Arrangement.spacedBy(OctaveSpacing.xs)) {
                        GlassQuality.entries.forEach { quality ->
                            OctaveFilterPill(
                                text = quality.label,
                                selected = quality == glassQuality,
                                onClick = { onGlassQualityChange(quality) },
                            )
                        }
                    }
                }
                Divider()
                ToggleRow(
                    title = "Reduce motion",
                    subtitle = "Plain crossfades instead of stacks and springs",
                    checked = reduceMotion,
                    onCheckedChange = onReduceMotionChange,
                )
            }
        }

        if (onOpenPlayback != null || onOpenStorage != null || onOpenAccount != null) {
            item { GroupLabel("Library") }
            item {
                Group {
                    onOpenPlayback?.let { LinkRow("Playback", it) }
                    onOpenStorage?.let { LinkRow("Storage", it) }
                    onOpenAccount?.let { LinkRow("Account", it) }
                }
            }
        }

        item { GroupLabel("About") }
        item {
            Group {
                if (onOpenAbout != null) {
                    LinkRow("About Octave", onOpenAbout)
                } else {
                    Box(Modifier.padding(OctaveSpacing.md)) {
                        Text(
                            text = aboutVersion ?: "Octave",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onBackgroundSecondary,
                        )
                    }
                }
            }
        }
    }
}

private val GlassQuality.label: String
    get() =
        when (this) {
            GlassQuality.AUTO -> "Auto"
            GlassQuality.HIGH -> "High"
            GlassQuality.BALANCED -> "Balanced"
            GlassQuality.REDUCED -> "Reduced"
        }

@Composable
private fun GroupLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = OctaveTheme.colors.onBackgroundSecondary,
        modifier =
            Modifier.padding(
                start = OctaveSpacing.screenMargin,
                top = OctaveSpacing.lg,
                bottom = OctaveSpacing.xs,
            ),
    )
}

@Composable
private fun Group(content: @Composable () -> Unit) {
    Column(
        Modifier
            .padding(horizontal = OctaveSpacing.screenMargin)
            .fillMaxWidth()
            .clip(RoundedCornerShape(OctaveSpacing.sm))
            .background(OctaveTheme.colors.onBackground.copy(alpha = 0.06f)),
    ) {
        content()
    }
}

@Composable
private fun Divider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(OctaveTheme.colors.onBackground.copy(alpha = 0.08f)),
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = OctaveTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(OctaveSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onBackground,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onBackgroundSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = colors.onAccent, checkedTrackColor = colors.accent),
        )
    }
}

@Composable
private fun LinkRow(
    title: String,
    onClick: () -> Unit,
) {
    val colors = OctaveTheme.colors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(OctaveSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBackground,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = SimpIcons.ArrowForwardIos,
            contentDescription = null,
            tint = colors.onBackgroundSecondary,
            modifier = Modifier.size(14.dp),
        )
    }
}
