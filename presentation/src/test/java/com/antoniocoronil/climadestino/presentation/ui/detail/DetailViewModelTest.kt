package com.antoniocoronil.climadestino.presentation.ui.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather
import com.antoniocoronil.climadestino.domain.model.weather.WeatherCondition
import com.antoniocoronil.climadestino.domain.usecase.location.GetLocationDetailUseCase
import com.antoniocoronil.climadestino.domain.usecase.weather.GetCurrentWeatherUseCase
import com.antoniocoronil.climadestino.presentation.MainDispatcherRule
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.io.IOException

class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getLocationDetail: GetLocationDetailUseCase = mock()
    private val getCurrentWeather: GetCurrentWeatherUseCase = mock()

    private fun createViewModel(id: Long = CADIZ_ID) = DetailViewModel(
        savedStateHandle = SavedStateHandle(mapOf("id" to id)),
        weatherUseCase = getCurrentWeather,
        locationDetailUseCase = getLocationDetail,
    )

    @Test
    fun `loads the location with the id received from navigation`() = runTest {
        // Given
        whenever(getLocationDetail(CADIZ_ID)).thenReturn(Result.success(cadiz))
        whenever(getCurrentWeather(cadiz)).thenReturn(Result.success(weather))

        // When
        createViewModel()
        advanceUntilIdle()

        // Then
        verify(getLocationDetail).invoke(CADIZ_ID)
    }

    @Test(expected = IllegalStateException::class)
    fun `fails fast when the navigation id is missing`() {
        DetailViewModel(
            savedStateHandle = SavedStateHandle(),
            weatherUseCase = getCurrentWeather,
            locationDetailUseCase = getLocationDetail,
        )
    }

    @Test
    fun `shows the location first and then the weather`() = runTest {
        // Given: the weather takes a while, so the intermediate state is observable
        whenever(getLocationDetail(CADIZ_ID)).thenReturn(Result.success(cadiz))
        whenever(getCurrentWeather(cadiz)).doSuspendableAnswer {
            delay(1_000)
            Result.success(weather)
        }

        // When
        val viewModel = createViewModel()

        // Then
        viewModel.uiState.test {
            assertEquals(DetailUiState.Loading, awaitItem())
            assertEquals(DetailUiState.Success(cadiz.toDetailUi(), WeatherUiState.Loading), awaitItem())
            assertEquals(
                DetailUiState.Success(cadiz.toDetailUi(), WeatherUiState.Success(weather.toUi())),
                awaitItem(),
            )
        }
    }

    @Test
    fun `shows Error and does not request the weather when the location fails`() = runTest {
        // Given
        whenever(getLocationDetail(CADIZ_ID)).thenReturn(Result.failure(IOException()))

        // When
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        assertEquals(DetailUiState.Error, viewModel.uiState.value)
        verify(getCurrentWeather, never()).invoke(any())
    }

    @Test
    fun `keeps the location visible when only the weather fails`() = runTest {
        // Given
        whenever(getLocationDetail(CADIZ_ID)).thenReturn(Result.success(cadiz))
        whenever(getCurrentWeather(cadiz)).thenReturn(Result.failure(IOException()))

        // When
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        assertEquals(
            DetailUiState.Success(cadiz.toDetailUi(), WeatherUiState.Error),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `retryWeather reloads only the weather`() = runTest {
        // Given: the first weather request fails, the second one works
        whenever(getLocationDetail(CADIZ_ID)).thenReturn(Result.success(cadiz))
        whenever(getCurrentWeather(cadiz))
            .thenReturn(Result.failure(IOException()))
            .thenReturn(Result.success(weather))
        val viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.retryWeather()
        advanceUntilIdle()

        // Then
        assertEquals(
            DetailUiState.Success(cadiz.toDetailUi(), WeatherUiState.Success(weather.toUi())),
            viewModel.uiState.value,
        )
        verify(getLocationDetail, times(1)).invoke(CADIZ_ID)
        verify(getCurrentWeather, times(2)).invoke(cadiz)
    }

    @Test
    fun `retry reloads the whole screen after the location failed`() = runTest {
        // Given: the first location request fails, the second one works
        whenever(getLocationDetail(CADIZ_ID))
            .thenReturn(Result.failure(IOException()))
            .thenReturn(Result.success(cadiz))
        whenever(getCurrentWeather(cadiz)).thenReturn(Result.success(weather))
        val viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.retry()
        advanceUntilIdle()

        // Then
        assertEquals(
            DetailUiState.Success(cadiz.toDetailUi(), WeatherUiState.Success(weather.toUi())),
            viewModel.uiState.value,
        )
        verify(getLocationDetail, times(2)).invoke(CADIZ_ID)
    }

    @Test
    fun `retryWeather cancels the previous weather request so the last one wins`() = runTest {
        // Given: the first weather request is slow and would succeed with old data
        val oldWeather = weather.copy(temperature = 5.0)
        whenever(getLocationDetail(CADIZ_ID)).thenReturn(Result.success(cadiz))
        whenever(getCurrentWeather(cadiz))
            .doSuspendableAnswer {
                delay(1_000)
                Result.success(oldWeather)
            }
            .thenReturn(Result.success(weather))
        val viewModel = createViewModel()
        runCurrent() // location loaded, first weather request in flight

        // When: retry before the slow request finishes
        viewModel.retryWeather()
        advanceUntilIdle()

        // Then: only the second answer is shown
        assertEquals(
            DetailUiState.Success(cadiz.toDetailUi(), WeatherUiState.Success(weather.toUi())),
            viewModel.uiState.value,
        )
    }

    private companion object {
        const val CADIZ_ID = 2520600L
    }

    private val cadiz = Location(
        id = CADIZ_ID,
        name = "Cádiz",
        country = "España",
        countryCode = "ES",
        region = "Andalucía",
        latitude = 36.52672,
        longitude = -6.2891,
        elevation = 22.0,
        population = 116979,
        timezone = "Europe/Madrid",
    )

    private val weather = CurrentWeather(
        temperature = 18.4,
        apparentTemperature = 17.9,
        humidity = 72,
        condition = WeatherCondition.PARTLY_CLOUDY,
        windSpeed = 14.0,
    )
}
