package com.antoniocoronil.climadestino.data.cache

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TestTimeSource

class MemoryCacheTest {

    private val time = TestTimeSource()
    private val cache = MemoryCache<String, String>(maxEntries = 10, timeSource = time)

    // region maxAge

    @Test
    fun `get returns null when the key was never stored`() = runTest {
        // When
        val result = cache.get("madrid")

        // Then
        assertNull(result)
    }

    @Test
    fun `get returns stored data before the maxAge expires`() = runTest {
        // Given
        cache.put("madrid", "Madrid")
        time += 3.minutes - 1.milliseconds

        // When
        val result = cache.get("madrid")

        // Then
        assertEquals("Madrid", result)
    }

    @Test
    fun `get returns null once the maxAge has expired`() = runTest {
        // Given
        cache.put("madrid", "Madrid")
        time += 3.minutes

        // When
        val result = cache.get("madrid")

        // Then
        assertNull(result)
    }

    @Test
    fun `different keys do not share entries`() = runTest {
        // Given
        cache.put("madrid", "Madrid")
        cache.put("paris", "Paris")

        // When / Then
        assertEquals("Madrid", cache.get("madrid"))
        assertEquals("Paris", cache.get("paris"))
    }

    @Test
    fun `put on an existing key replaces the data and restarts the maxAge`() = runTest {
        // Given
        cache.put("madrid", "Madrid")
        time += 2.minutes
        cache.put("madrid", "Madrid (updated)")
        time += 2.minutes // 4 min since the first put, 2 min since the second

        // When
        val result = cache.get("madrid")

        // Then
        assertEquals("Madrid (updated)", result)
    }

    // endregion

    // region LRU

    @Test
    fun `put evicts the least recently used entry when the cache is full`() = runTest {
        // Given
        val smallCache = MemoryCache<String, String>(maxEntries = 2, timeSource = time)
        smallCache.put("madrid", "Madrid")
        smallCache.put("paris", "Paris")

        // When
        smallCache.put("rome", "Rome")

        // Then
        assertNull(smallCache.get("madrid"))
        assertEquals("Paris", smallCache.get("paris"))
        assertEquals("Rome", smallCache.get("rome"))
    }

    @Test
    fun `get marks an entry as recently used so it is not evicted`() = runTest {
        // Given
        val smallCache = MemoryCache<String, String>(maxEntries = 2, timeSource = time)
        smallCache.put("madrid", "Madrid")
        smallCache.put("paris", "Paris")
        smallCache.get("madrid") // madrid becomes the most recently used

        // When
        smallCache.put("rome", "Rome")

        // Then
        assertEquals("Madrid", smallCache.get("madrid"))
        assertNull(smallCache.get("paris"))
        assertEquals("Rome", smallCache.get("rome"))
    }

    // endregion

    // region validation

    @Test(expected = IllegalArgumentException::class)
    fun `constructor rejects maxEntries lower than 1`() {
        MemoryCache<String, String>(maxEntries = 0, timeSource = time)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `constructor rejects a maxAge that is not positive`() {
        MemoryCache<String, String>(maxEntries = 10, maxAge = Duration.ZERO, timeSource = time)
    }

    // endregion
}
