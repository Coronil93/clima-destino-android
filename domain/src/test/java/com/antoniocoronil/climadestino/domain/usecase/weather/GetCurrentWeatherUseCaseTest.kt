package com.antoniocoronil.climadestino.domain.usecase.weather

import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather
import com.antoniocoronil.climadestino.domain.model.weather.WeatherCondition
import com.antoniocoronil.climadestino.domain.repository.weather.WeatherRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.io.IOException

class GetCurrentWeatherUseCaseTest {

    private val repository: WeatherRepository = mock()
    private val getCurrentWeather = GetCurrentWeatherUseCase(repository)

    @Test
    fun `returns current weather from repository for the given location`() = runTest {
        // Given
        whenever(repository.getCurrentWeather(location)).thenReturn(Result.success(weather))

        // When
        val result = getCurrentWeather(location)

        // Then
        assertEquals(weather, result.getOrNull())
        verify(repository).getCurrentWeather(location)
    }

    @Test
    fun `returns failure when repository fails`() = runTest {
        // Given
        val error = IOException()
        whenever(repository.getCurrentWeather(location)).thenReturn(Result.failure(error))

        // When
        val result = getCurrentWeather(location)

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

    private val weather = CurrentWeather(
        temperature = 12.1,
        apparentTemperature = 10.4,
        humidity = 65,
        condition = WeatherCondition.PARTLY_CLOUDY,
        windSpeed = 9.7,
    )
}
