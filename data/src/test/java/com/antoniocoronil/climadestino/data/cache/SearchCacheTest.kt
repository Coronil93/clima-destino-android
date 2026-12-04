package com.antoniocoronil.climadestino.data.cache

import com.antoniocoronil.climadestino.domain.model.Location
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TestTimeSource

class SearchCacheTest {

    private val time = TestTimeSource()
    private val cache = SearchCache(timeSource = time)

    private val madrid = listOf(location(id = 1, name = "Madrid"))
    private val paris = listOf(location(id = 2, name = "Paris"))
    private val rome = listOf(location(id = 3, name = "Rome"))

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
        cache.put("madrid", madrid)
        time += 3.minutes - 1.milliseconds

        // When
        val result = cache.get("madrid")

        // Then
        assertEquals(madrid, result)
    }

    @Test
    fun `get returns null once the maxAge has expired`() = runTest {
        // Given
        cache.put("madrid", madrid)
        time += 3.minutes

        // When
        val result = cache.get("madrid")

        // Then
        assertNull(result)
    }

    @Test
    fun `different keys do not share entries`() = runTest {
        // Given
        cache.put("madrid", madrid)
        cache.put("paris", paris)

        // When / Then
        assertEquals(madrid, cache.get("madrid"))
        assertEquals(paris, cache.get("paris"))
    }

    @Test
    fun `put on an existing key replaces the data and restarts the maxAge`() = runTest {
        // Given
        cache.put("madrid", madrid)
        time += 2.minutes
        val updated = listOf(location(id = 10, name = "Madrid (updated)"))
        cache.put("madrid", updated)
        time += 2.minutes // 4 min since the first put, 2 min since the second

        // When
        val result = cache.get("madrid")

        // Then
        assertEquals(updated, result)
    }

    // endregion

    // region LRU

    @Test
    fun `put evicts the least recently used entry when the cache is full`() = runTest {
        // Given
        val smallCache = SearchCache(timeSource = time, maxEntries = 2)
        smallCache.put("madrid", madrid)
        smallCache.put("paris", paris)

        // When
        smallCache.put("rome", rome)

        // Then
        assertNull(smallCache.get("madrid"))
        assertEquals(paris, smallCache.get("paris"))
        assertEquals(rome, smallCache.get("rome"))
    }

    @Test
    fun `get marks an entry as recently used so it is not evicted`() = runTest {
        // Given
        val smallCache = SearchCache(timeSource = time, maxEntries = 2)
        smallCache.put("madrid", madrid)
        smallCache.put("paris", paris)
        smallCache.get("madrid") // madrid becomes the most recently used

        // When
        smallCache.put("rome", rome)

        // Then
        assertEquals(madrid, smallCache.get("madrid"))
        assertNull(smallCache.get("paris"))
        assertEquals(rome, smallCache.get("rome"))
    }

    // endregion

    private fun location(id: Long, name: String) = Location(
        id = id,
        name = name,
        country = null,
        countryCode = null,
        region = null,
        latitude = 0.0,
        longitude = 0.0,
        elevation = null,
        population = null,
        timezone = null,
    )
}
