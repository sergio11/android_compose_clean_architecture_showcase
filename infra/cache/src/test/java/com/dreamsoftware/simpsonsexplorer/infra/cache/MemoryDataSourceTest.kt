package com.dreamsoftware.simpsonsexplorer.infra.cache

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class MemoryDataSourceTest {

    @Test
    fun `put stores a value that can be retrieved`() {
        val cache = MemoryDataSource<String, Int>()

        cache.put("homer", 1)

        assertEquals(1, cache.get("homer"))
    }

    @Test
    fun `get returns null for an unknown key`() {
        val cache = MemoryDataSource<String, Int>()

        assertNull(cache.get("unknown"))
    }

    @Test
    fun `remove deletes the stored value`() {
        val cache = MemoryDataSource<String, Int>()
        cache.put("homer", 1)

        cache.remove("homer")

        assertNull(cache.get("homer"))
    }

    @Test
    fun `clear evicts every value`() {
        val cache = MemoryDataSource<String, Int>()
        cache.put("homer", 1)
        cache.put("marge", 2)

        cache.clear()

        assertNull(cache.get("homer"))
        assertNull(cache.get("marge"))
    }

    @Test
    fun `least recently used value is evicted when max size is exceeded`() {
        val cache = MemoryDataSource<Int, Int>(maxSize = 2)
        cache.put(1, 1)
        cache.put(2, 2)
        cache.get(1)

        cache.put(3, 3)

        assertNull(cache.get(2))
        assertEquals(1, cache.get(1))
        assertEquals(3, cache.get(3))
    }
}
