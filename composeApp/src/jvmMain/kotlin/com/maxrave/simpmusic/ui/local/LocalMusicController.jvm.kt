package com.maxrave.simpmusic.ui.local

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private class NoOpLocalMusicController : LocalMusicController {
    override val library: StateFlow<LocalLibrary> = MutableStateFlow(LocalLibrary())
    override val scanning: StateFlow<Boolean> = MutableStateFlow(false)
    override val error: StateFlow<String?> = MutableStateFlow(null)
    override val audioAccessGranted: StateFlow<Boolean> = MutableStateFlow(false)

    override fun requestAudioAccess() = Unit

    override fun importFolder(treeUri: String) = Unit

    override fun rescan() = Unit
}

/** Local files are an Android feature; Desktop hides the tab and never scans. */
@Composable
actual fun rememberLocalMusicController(): LocalMusicController = remember { NoOpLocalMusicController() }
