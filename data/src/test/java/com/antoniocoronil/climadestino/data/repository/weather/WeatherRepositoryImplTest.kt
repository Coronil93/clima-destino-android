package com.antoniocoronil.climadestino.data.repository.weather

import com.antoniocoronil.climadestino.data.cache.MemoryCache
import com.antoniocoronil.climadestino.data.remote.forecast.ForecastApi
import com.antoniocoronil.climadestino.data.remote.forecast.dto.CurrentWeatherDto
import com.antoniocoronil.climadestino.data.remote.forecast.dto.ForecastResponseDto
import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather
import com.antoniocoronil.climadestino.domain.model.weather.WeatherCondition
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TestTimeSource

class WeatherRepositoryImplTest {

    private val api: ForecastApi = mock()
    private val time = TestTimeSource()
    private val repository = WeatherRepositoryImpl(
        api = api,
        weatherCache = MemoryCache(maxEntries = 10, timeSource = time),
    )

    private val madrid = Location(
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
    private val cadiz = madrid.copy(id = 2520600, name = "Cádiz", latitude = 36.5271, longitude = -6.2886)

    private val response = ForecastResponseDto(
        current = CurrentWeatherDto(
            temperature2m = 12.1,
            apparentTemperature = 10.4,
            relativeHumidity2m = 65,
            weatherCode = 2,
            windSpeed10m = 9.7,
        ),
    )

    @Test
    fun `getCurrentWeather returns the mapped weather requested with the location coordinates`() = runTest {
        // Given
        whenever(api.getForecast(40.4165, -3.70256)).thenReturn(response)

        // When
        val result = repository.getCurrentWeather(madrid)

        // Then
        val expected = CurrentWeather(
            temperature = 12.1,
            apparentTemperature = 10.4,
            humidity = 65,
            condition = WeatherCondition.PARTLY_CLOUDY,
            windSpeed = 9.7,
        )
        assertEquals(expected, result.getOrThrow())
        verify(api).getForecast(40.4165, -3.70256)
    }

    @Test
    fun `getCurrentWeather within the max age is served from the cache without calling the api`() = runTest {
        // Given
        whenever(api.getForecast(any(), any())).thenReturn(response)
        repository.getCurrentWeather(madrid)
        time += 2.minutes

        // When
        val result = repository.getCurrentWeather(madrid)

        // Then
        assertTrue(result.isSuccess)
        verify(api, times(1)).getForecast(any(), any())
    }

    @Test
    fun `getCurrentWeather after the max age calls the api again`() = runTest {
        // Given
        whenever(api.getForecast(any(), any())).thenReturn(response)
        repository.getCurrentWeather(madrid)
        time += 3.minutes

        // When
        repository.getCurrentWeather(madrid)

        // Then
        verify(api, times(2)).getForecast(any(), any())
    }

    @Test
    fun `getCurrentWeather caches each location under its own id`() = runTest {
        // Given
        whenever(api.getForecast(any(), any())).thenReturn(response)
        repository.getCurrentWeather(madrid)

        // When
        repository.getCurrentWeather(cadiz)

        // Then
        verify(api).getForecast(40.4165, -3.70256)
        verify(api).getForecast(36.5271, -6.2886)
    }

    @Test
    fun `getCurrentWeather returns failure on a network error`() = runTest {
        // Given
        whenever(api.getForecast(any(), any())).thenAnswer { throw IOException("timeout") }

        // When
        val result = repository.getCurrentWeather(madrid)

        // Then
        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun `getCurrentWeather returns failure on an http error`() = runTest {
        // Given
        val httpError = HttpException(Response.error<Any>(500, "".toResponseBody()))
        whenever(api.getForecast(any(), any())).thenAnswer { throw httpError }

        // When
        val result = repository.getCurrentWeather(madrid)

        // Then
        assertTrue(result.exceptionOrNull() is HttpException)
    }

    @Test
    fun `getCurrentWeather does not cache failures`() = runTest {
        // Given
        whenever(api.getForecast(any(), any()))
            .thenAnswer { throw IOException("timeout") }
            .thenReturn(response)
        repository.getCurrentWeather(madrid)

        // When
        val result = repository.getCurrentWeather(madrid)

        // Then
        assertTrue(result.isSuccess)
        verify(api, times(2)).getForecast(any(), any())
    }

    @Test
    fun `getCurrentWeather rethrows cancellation instead of returning failure`() = runTest {
        // Given
        whenever(api.getForecast(any(), any())).thenAnswer { throw CancellationException("cancelled") }

        // When
        val thrown = try {
            repository.getCurrentWeather(madrid)
            null
        } catch (e: CancellationException) {
            e
        }

        // Then
        assertNotNull(thrown)
    }
}
