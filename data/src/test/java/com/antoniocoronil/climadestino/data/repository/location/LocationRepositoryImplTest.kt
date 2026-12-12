package com.antoniocoronil.climadestino.data.repository.location

import com.antoniocoronil.climadestino.data.cache.MemoryCache
import com.antoniocoronil.climadestino.data.remote.geocoding.GeocodingApi
import com.antoniocoronil.climadestino.data.remote.geocoding.dto.LocationDto
import com.antoniocoronil.climadestino.data.remote.geocoding.dto.SearchResponseDto
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TestTimeSource

class LocationRepositoryImplTest {

    private val api: GeocodingApi = mock()
    private val time = TestTimeSource()
    private val repository = LocationRepositoryImpl(
        api = api,
        searchCache = MemoryCache(maxEntries = 10, timeSource = time),
        locationCache = MemoryCache(maxEntries = 100, timeSource = time),
    )

    private val madridDto = LocationDto(id = 1, name = "Madrid", latitude = 40.4, longitude = -3.7)
    private val madridResponse = SearchResponseDto(locations = listOf(madridDto))

    // region search

    @Test
    fun `search returns mapped locations from the api`() = runTest {
        // Given
        whenever(api.search("madrid")).thenReturn(madridResponse)

        // When
        val result = repository.search("madrid")

        // Then
        assertEquals(listOf(1L), result.getOrThrow().map { it.id })
    }

    @Test
    fun `search within the max age is served from the cache without calling the api`() = runTest {
        // Given
        whenever(api.search("madrid")).thenReturn(madridResponse)
        repository.search("madrid")
        time += 2.minutes

        // When
        val result = repository.search("madrid")

        // Then
        assertEquals(listOf(1L), result.getOrThrow().map { it.id })
        verify(api, times(1)).search("madrid")
    }

    @Test
    fun `search after the max age calls the api again`() = runTest {
        // Given
        whenever(api.search("madrid")).thenReturn(madridResponse)
        repository.search("madrid")
        time += 3.minutes

        // When
        repository.search("madrid")

        // Then
        verify(api, times(2)).search("madrid")
    }

    @Test
    fun `search normalizes the query so case and spaces share one cache entry`() = runTest {
        // Given
        whenever(api.search("madrid")).thenReturn(madridResponse)

        // When
        repository.search("  Madrid ")
        repository.search("madrid")

        // Then
        verify(api, times(1)).search("madrid")
    }

    @Test
    fun `search returns an empty list when the response has no results`() = runTest {
        // Given
        whenever(api.search("zzzqqq")).thenReturn(SearchResponseDto(locations = null))

        // When
        val result = repository.search("zzzqqq")

        // Then
        assertEquals(emptyList<Any>(), result.getOrThrow())
    }

    @Test
    fun `search returns failure on a network error`() = runTest {
        // Given
        whenever(api.search("madrid")).thenAnswer { throw IOException("timeout") }

        // When
        val result = repository.search("madrid")

        // Then
        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun `search returns failure on an http error`() = runTest {
        // Given
        val httpError = HttpException(Response.error<Any>(500, "".toResponseBody()))
        whenever(api.search("madrid")).thenAnswer { throw httpError }

        // When
        val result = repository.search("madrid")

        // Then
        assertTrue(result.exceptionOrNull() is HttpException)
    }

    @Test
    fun `search does not cache failures`() = runTest {
        // Given
        whenever(api.search("madrid"))
            .thenAnswer { throw IOException("timeout") }
            .thenReturn(madridResponse)
        repository.search("madrid")

        // When
        val result = repository.search("madrid")

        // Then
        assertTrue(result.isSuccess)
        verify(api, times(2)).search("madrid")
    }

    @Test
    fun `search rethrows cancellation instead of returning failure`() = runTest {
        // Given
        whenever(api.search("madrid")).thenAnswer { throw CancellationException("cancelled") }

        // When
        val thrown = try {
            repository.search("madrid")
            null
        } catch (e: CancellationException) {
            e
        }

        // Then
        assertNotNull(thrown)
    }

    // endregion

    // region getById

    @Test
    fun `getById returns the mapped location`() = runTest {
        // Given
        whenever(api.getById(1)).thenReturn(madridDto)

        // When
        val result = repository.getById(1)

        // Then
        assertEquals("Madrid", result.getOrThrow().name)
    }

    @Test
    fun `getById returns failure when the api fails`() = runTest {
        // Given
        val notFound = HttpException(Response.error<Any>(400, "".toResponseBody()))
        whenever(api.getById(99)).thenAnswer { throw notFound }

        // When
        val result = repository.getById(99)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `getById after a search is served from the cache without calling the api`() = runTest {
        // Given
        whenever(api.search("madrid")).thenReturn(madridResponse)
        repository.search("madrid")

        // When
        val result = repository.getById(1)

        // Then
        assertEquals("Madrid", result.getOrThrow().name)
        verify(api, never()).getById(any())
    }

    @Test
    fun `getById twice within the max age calls the api only once`() = runTest {
        // Given
        whenever(api.getById(1)).thenReturn(madridDto)
        repository.getById(1)
        time += 2.minutes

        // When
        repository.getById(1)

        // Then
        verify(api, times(1)).getById(1)
    }

    @Test
    fun `getById after the max age calls the api again`() = runTest {
        // Given
        whenever(api.getById(1)).thenReturn(madridDto)
        repository.getById(1)
        time += 3.minutes

        // When
        repository.getById(1)

        // Then
        verify(api, times(2)).getById(1)
    }

    // endregion
}
