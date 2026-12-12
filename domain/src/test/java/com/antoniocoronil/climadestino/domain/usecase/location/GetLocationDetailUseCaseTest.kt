package com.antoniocoronil.climadestino.domain.usecase.location

import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.repository.location.LocationRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.io.IOException

class GetLocationDetailUseCaseTest {

    private val repository: LocationRepository = mock()
    private val getLocationDetail = GetLocationDetailUseCase(repository)

    @Test
    fun `returns location from repository for the given id`() = runTest {
        // Given
        whenever(repository.getById(3117735)).thenReturn(Result.success(location))

        // When
        val result = getLocationDetail(3117735)

        // Then
        assertEquals(location, result.getOrNull())
        verify(repository).getById(3117735)
    }

    @Test
    fun `returns failure when repository fails`() = runTest {
        // Given
        val error = IOException()
        whenever(repository.getById(3117735)).thenReturn(Result.failure(error))

        // When
        val result = getLocationDetail(3117735)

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
