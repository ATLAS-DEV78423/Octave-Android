package com.maxrave.simpmusic.ui.local

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest

/**
 * One folder, chosen once through SAF, or — until one is chosen — the whole device
 * music library from MediaStore, so a fresh install finds the songs already in the
 * Music folder instead of opening on an empty tab. The scan walks the tree with
 * [DocumentsContract] directly (no DocumentFile dependency), reads tags with
 * [MediaMetadataRetriever], copies embedded covers into the app cache as file URIs
 * and keeps the result as JSON so a restart does not re-tag unchanged files.
 */
private class AndroidLocalMusicController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val requestPermission: (String) -> Unit,
) : LocalMusicController {
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    private val indexFile = File(context.filesDir, "local_music.json")

    private val _library = MutableStateFlow(loadIndex())
    override val library: StateFlow<LocalLibrary> = _library.asStateFlow()

    private val _scanning = MutableStateFlow(false)
    override val scanning: StateFlow<Boolean> = _scanning.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    override val error: StateFlow<String?> = _error.asStateFlow()

    private val _audioAccessGranted = MutableStateFlow(hasAudioAccess())
    override val audioAccessGranted: StateFlow<Boolean> = _audioAccessGranted.asStateFlow()

    init {
        if (_library.value.folderUri != null || _audioAccessGranted.value) rescan()
    }

    override fun requestAudioAccess() {
        if (hasAudioAccess()) {
            _audioAccessGranted.value = true
            rescan()
        } else {
            requestPermission(audioPermission)
        }
    }

    fun onAudioPermissionResult(granted: Boolean) {
        _audioAccessGranted.value = granted && hasAudioAccess()
        if (_audioAccessGranted.value) rescan()
    }

    private val audioPermission: String
        get() =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_AUDIO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }

    private fun hasAudioAccess(): Boolean =
        context.checkSelfPermission(audioPermission) == PackageManager.PERMISSION_GRANTED

    override fun importFolder(treeUri: String) {
        val uri = Uri.parse(treeUri)
        val kept =
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }.isSuccess
        if (!kept) {
            _error.value = "Couldn't keep access to that folder."
            return
        }
        _error.value = null
        _library.value =
            LocalLibrary(
                folderUri = treeUri,
                folderName = folderName(uri),
            )
        rescan()
    }

    override fun rescan() {
        if (_scanning.value) return
        _scanning.value = true
        _error.value = null
        scope.launch {
            try {
                val library =
                    withContext(Dispatchers.IO) {
                        val folder = _library.value.folderUri
                        if (folder != null) {
                            if (!hasPermission(folder)) throw SecurityException("folder permission lost")
                            scan(Uri.parse(folder))
                        } else if (_audioAccessGranted.value) {
                            scanMediaLibrary()
                        } else {
                            _library.value
                        }
                    }
                _library.value = library
                withContext(Dispatchers.IO) { saveIndex(library) }
            } catch (e: SecurityException) {
                _audioAccessGranted.value = hasAudioAccess()
                _error.value =
                    if (_library.value.folderUri == null) {
                        "Lost music access. Allow it again to scan this device."
                    } else {
                        "Lost access to that folder. Choose it again."
                    }
            } catch (e: Exception) {
                _error.value = e.message?.takeIf { it.isNotBlank() } ?: "Couldn't read that folder."
            } finally {
                _scanning.value = false
            }
        }
    }

    private fun scan(folder: Uri): LocalLibrary {
        val previous = _library.value
        val candidates = mutableListOf<Candidate>()
        walk(folder, DocumentsContract.getTreeDocumentId(folder), candidates)

        android.util.Log.d("LocalScan", "candidates=${candidates.size}")
        val tracks = tracksFrom(candidates)
        android.util.Log.d("LocalScan", "tracks=${tracks.size}")
        return previous.copy(
            folderName = previous.folderName ?: folderName(folder),
            tracks = sortedForPlayback(mergeScanned(previous.tracks, tracks)),
        )
    }

    /**
     * The device library, for when no folder was ever picked: every MediaStore music
     * row (notification tones are not music there, and the sub-30s guard catches rows
     * mis-flagged as music). Media URIs need no persisted grant, only the audio
     * permission the scan is gated on.
     */
    private fun scanMediaLibrary(): LocalLibrary {
        val previous = _library.value
        val candidates = mutableListOf<Candidate>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        context.contentResolver.query(
            collection,
            arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.MIME_TYPE,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.DATE_MODIFIED,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.IS_MUSIC,
            ),
            null,
            null,
            MediaStore.Audio.Media.TITLE + " ASC",
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val mimeIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val sizeIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val modifiedIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
            val durationIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val musicIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.IS_MUSIC)
            while (cursor.moveToNext()) {
                if (cursor.getInt(musicIndex) == 0) continue
                val duration = cursor.getLong(durationIndex)
                if (duration in 1 until DEVICE_MUSIC_MIN_DURATION_MS) continue
                val id = cursor.getLong(idIndex)
                candidates +=
                    Candidate(
                        uri = ContentUris.withAppendedId(collection, id).toString(),
                        name = cursor.getString(nameIndex) ?: id.toString(),
                        mime = cursor.getString(mimeIndex),
                        size = cursor.getLong(sizeIndex),
                        // MediaStore dates are seconds; the SAF walk reports milliseconds.
                        modified = cursor.getLong(modifiedIndex) * 1000,
                    )
            }
        }

        android.util.Log.d("LocalScan", "media candidates=${candidates.size}")
        val tracks = tracksFrom(candidates)
        return previous.copy(
            folderName = previous.folderName ?: "Music",
            tracks = sortedForPlayback(mergeScanned(previous.tracks, tracks)),
        )
    }

    private fun tracksFrom(candidates: List<Candidate>): List<LocalTrack> {
        val cached = _library.value.tracks.associateBy { it.uri }
        return candidates.map { candidate ->
            val old = cached[candidate.uri]
            if (old != null && old.isSameFile(candidate.toBasicTrack()) && coverStillThere(old.artworkUri)) {
                old.copy(title = old.title.ifBlank { candidate.displayTitle() })
            } else {
                extract(candidate)
            }
        }
    }

    private fun walk(
        tree: Uri,
        parentId: String,
        out: MutableList<Candidate>,
    ) {
        val children =
            DocumentsContract.buildChildDocumentsUriUsingTree(tree, parentId)
        context.contentResolver.query(
            children,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            ),
            null,
            null,
            null,
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE)
            val modifiedIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            while (cursor.moveToNext()) {
                val id = cursor.getString(idIndex) ?: continue
                val name = cursor.getString(nameIndex) ?: ""
                val mime = cursor.getString(mimeIndex)
                if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                    walk(tree, id, out)
                } else if (isAudio(name, mime)) {
                    out +=
                        Candidate(
                            uri = DocumentsContract.buildDocumentUriUsingTree(tree, id).toString(),
                            name = name,
                            mime = mime ?: mimeFor(name),
                            size = cursor.getLong(sizeIndex),
                            modified = cursor.getLong(modifiedIndex),
                        )
                }
            }
        }
    }

    private fun extract(candidate: Candidate): LocalTrack {
        val uri = Uri.parse(candidate.uri)
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val title =
                retriever.metadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?: candidate.displayTitle()
            val artist = retriever.metadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val album = retriever.metadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            val durationMs =
                retriever.metadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            val trackNumber =
                retriever.metadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)
                    ?.substringBefore('/')
                    ?.trim()
                    ?.toIntOrNull()
            val artwork = retriever.embeddedPicture?.let { writeCover(candidate, it) }
            LocalTrack(
                uri = candidate.uri,
                title = title.trim().takeIf { it.isNotEmpty() } ?: candidate.displayTitle(),
                artist = artist?.trim()?.takeIf { it.isNotEmpty() },
                album = album?.trim()?.takeIf { it.isNotEmpty() },
                durationSeconds = durationMs?.let { (it / 1000).toInt().takeIf { seconds -> seconds > 0 } },
                trackNumber = trackNumber,
                artworkUri = artwork,
                mimeType = candidate.mime,
                sizeBytes = candidate.size,
                modifiedAt = candidate.modified,
            )
        } catch (e: Exception) {
            // A corrupt file should not abort the rest of the folder.
            candidate.toBasicTrack()
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun writeCover(
        candidate: Candidate,
        bytes: ByteArray,
    ): String? =
        runCatching {
            val dir = File(context.cacheDir, "local_covers").apply { mkdirs() }
            val name = sha1("${candidate.uri}:${candidate.modified}") + ".jpg"
            val file = File(dir, name)
            if (!file.exists()) file.writeBytes(bytes)
            file.toURI().toString()
        }.getOrNull()

    /** Cache files can be cleared by the system; re-read the cover when that happened. */
    private fun coverStillThere(artworkUri: String?): Boolean {
        if (artworkUri == null) return true
        val path = runCatching { Uri.parse(artworkUri).path }.getOrNull() ?: return true
        return File(path).exists()
    }

    private fun hasPermission(folder: String): Boolean =
        context.contentResolver.persistedUriPermissions.any { it.uri.toString() == folder && it.isReadPermission }

    private fun folderName(tree: Uri): String? =
        runCatching {
            val docUri =
                DocumentsContract.buildDocumentUriUsingTree(
                    tree,
                    DocumentsContract.getTreeDocumentId(tree),
                )
            context.contentResolver
                .query(
                    docUri,
                    arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                    null,
                    null,
                    null,
                )?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()

    private fun loadIndex(): LocalLibrary =
        runCatching {
            if (indexFile.exists()) json.decodeFromString<LocalLibrary>(indexFile.readText()) else LocalLibrary()
        }.getOrDefault(LocalLibrary())

    private fun saveIndex(library: LocalLibrary) {
        runCatching {
            val temp = File(indexFile.parentFile, "${indexFile.name}.tmp")
            temp.writeText(json.encodeToString(library))
            if (!temp.renameTo(indexFile)) {
                indexFile.writeText(temp.readText())
                temp.delete()
            }
        }
    }

    private fun MediaMetadataRetriever.metadata(key: Int): String? =
        extractMetadata(key)?.takeIf { it.isNotBlank() && it != "null" }

    private data class Candidate(
        val uri: String,
        val name: String,
        val mime: String?,
        val size: Long,
        val modified: Long,
    ) {
        fun displayTitle(): String = name.substringBeforeLast('.').ifBlank { name }

        fun toBasicTrack(): LocalTrack =
            LocalTrack(
                uri = uri,
                title = displayTitle(),
                mimeType = mime,
                sizeBytes = size,
                modifiedAt = modified,
            )
    }
}

private val AUDIO_EXTENSIONS =
    setOf("mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "mka")

/** Rows shorter than this are tones, not songs, however MediaStore flagged them. */
private const val DEVICE_MUSIC_MIN_DURATION_MS = 30_000L

private fun isAudio(
    name: String,
    mime: String?,
): Boolean {
    if (mime?.startsWith("audio/") == true) return true
    return name.substringAfterLast('.', "").lowercase() in AUDIO_EXTENSIONS
}

private fun mimeFor(name: String): String? =
    when (name.substringAfterLast('.', "").lowercase()) {
        "mp3" -> "audio/mpeg"
        "m4a", "aac" -> "audio/mp4"
        "flac" -> "audio/flac"
        "ogg", "opus" -> "audio/ogg"
        "wav" -> "audio/wav"
        "mka" -> "audio/x-matroska"
        else -> null
    }

private fun sha1(value: String): String =
    MessageDigest
        .getInstance("SHA-1")
        .digest(value.toByteArray())
        .joinToString("") { "%02x".format(it) }

@Composable
actual fun rememberLocalMusicController(): LocalMusicController {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val controllerRef = remember { mutableStateOf<AndroidLocalMusicController?>(null) }
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            controllerRef.value?.onAudioPermissionResult(granted)
        }
    return remember(context) {
        AndroidLocalMusicController(context, scope) { permission -> launcher.launch(permission) }
            .also { controllerRef.value = it }
    }
}
