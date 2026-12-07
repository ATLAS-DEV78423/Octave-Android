package com.maxrave.simpmusic.ui.octave

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PaletteCacheTest {
    @Test
    fun returnsWhatWasPut() {
        val cache = PaletteCache<String>(maxSize = 3)
        cache.put("a", "scheme-a")
        assertEquals("scheme-a", cache.get("a"))
    }

    @Test
    fun missesReturnNull() {
        val cache = PaletteCache<String>(maxSize = 3)
        assertNull(cache.get("missing"))
    }

    @Test
    fun evictsTheLeastRecentlyUsedEntry() {
        val cache = PaletteCache<String>(maxSize = 2)
        cache.put("a", "a")
        cache.put("b", "b")
        cache.get("a") // "b" is now the oldest
        cache.put("c", "c")
        assertEquals("a", cache.get("a"))
        assertNull(cache.get("b"))
        assertEquals("c", cache.get("c"))
    }

    @Test
    fun neverGrowsPastTheLimit() {
        val cache = PaletteCache<Int>(maxSize = 100)
        repeat(250) { cache.put("cover-$it", it) }
        assertEquals(100, cache.size)
        assertNull(cache.get("cover-0"))
        assertEquals(249, cache.get("cover-249"))
    }

    @Test
    fun overwritingKeepsTheSizeStable() {
        val cache = PaletteCache<String>(maxSize = 2)
        cache.put("a", "first")
        cache.put("a", "second")
        assertEquals(1, cache.size)
        assertEquals("second", cache.get("a"))
    }
}
