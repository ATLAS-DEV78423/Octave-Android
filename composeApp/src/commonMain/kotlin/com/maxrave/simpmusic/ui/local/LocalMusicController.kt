package com.maxrave.simpmusic.ui.local

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.StateFlow

/**
 * Owns the imported folder and its scanned index. Android implements it with SAF and
 * MediaMetadataRetriever; Desktop returns an empty controller so the Local tab can be
 * hidden there without branching inside the screen.
 */
interface LocalMusicController {
    val library: StateFlow<LocalLibrary>
    val scanning: StateFlow<Boolean>
    val error: StateFlow<String?>

    /** Whether the app may read the device music library (MediaStore) without a folder pick. */
    val audioAccessGranted: StateFlow<Boolean>

    /** Asks for device-music access; granting it scans the library on its own. */
    fun requestAudioAccess()

    /** Persists read access to [treeUri], then rescans that folder. */
    fun importFolder(treeUri: String)

    /** Re-reads the saved folder; unchanged files keep their cached tags. */
    fun rescan()
}

@Composable
expect fun rememberLocalMusicController(): LocalMusicController
