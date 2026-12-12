package com.antoniocoronil.climadestino.domain.usecase.location

import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.repository.location.LocationRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.io.IOException

class SearchLocationsUseCaseTest {

    private val repository: LocationRepository = mock()
    private val searchLocations = SearchLocationsUseCase(repository)

    @Test
    fun `returns empty list without calling repository when query is shorter than min length`() = runTest {
        // When
        val result = searchLocations("ma")

        // Then
        assertEquals(emptyList<Location>(), result.getOrNull())
        verify(repository, never()).search(any())
    }

    @Test
    fun `returns empty list without calling repository when query is only spaces`() = runTest {
        // When
        val result = searchLocations("     ")

        // Then
        assertEquals(emptyList<Location>(), result.getOrNull())
        verify(repository, never()).search(any())
    }

    @Test
    fun `calls repository when trimmed query has exactly min length`() = runTest {
        // Given
        whenever(repository.search("rom")).thenReturn(Result.success(listOf(location)))

        // When
        val result = searchLocations(" rom ")

        // Then
        assertEquals(listOf(location), result.getOrNull())
    }

    @Test
    fun `trims query before calling repository`() = runTest {
        // Given
        whenever(repository.search("madrid")).thenReturn(Result.success(listOf(location)))

        // When
        searchLocations("  madrid  ")

        // Then
        verify(repository).search("madrid")
    }

    @Test
    fun `returns repository result`() = runTest {
        // Given
        whenever(repository.search("madrid")).thenReturn(Result.success(listOf(location)))

        // When
        val result = searchLocations("madrid")

        // Then
        assertEquals(listOf(location), result.getOrNull())
    }

    @Test
    fun `returns failure when repository fails`() = runTest {
        // Given
        val error = IOException()
        whenever(repository.search("madrid")).thenReturn(Result.failure(error))

        // When
        val result = searchLocations("madrid")

        // Then
        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())
    }

    private val location = Location(
        id = 3117735,
        name = "Madrid",
        country = "España",
        countryCode = "ES",
        region = "Comunidad de Madrid",
        latitude = 40.4165,
        longitude = -3.70256,
        elevation = 667.0,
        population = 3255944,
        timezone = "Europe/Madrid",
    )
}
