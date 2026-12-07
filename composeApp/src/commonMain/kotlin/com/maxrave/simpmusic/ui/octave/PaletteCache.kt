package com.maxrave.simpmusic.ui.octave

/**
 * LRU cache for palettes built from cover art (design spec §2.1 step 6). ~100 entries,
 * keyed by the cover URL, read and written off the main thread by the provider.
 */
class PaletteCache<V>(
    val maxSize: Int = 100,
) {
    private val entries = LinkedHashMap<String, V>()

    val size: Int get() = entries.size

    /** Reads an entry and marks it as the most recently used. */
    fun get(key: String): V? {
        val value = entries.remove(key) ?: return null
        entries[key] = value
        return value
    }

    fun put(
        key: String,
        value: V,
    ) {
        entries.remove(key)
        entries[key] = value
        while (entries.size > maxSize) {
            val oldest = entries.keys.firstOrNull() ?: break
            entries.remove(oldest)
        }
    }
}
