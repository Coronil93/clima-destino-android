package com.antoniocoronil.climadestino.presentation.ui.search

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.usecase.location.SearchLocationsUseCase
import com.antoniocoronil.climadestino.presentation.MainDispatcherRule
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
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

class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val searchLocations: SearchLocationsUseCase = mock()

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) =
        SearchViewModel(searchLocations, savedStateHandle)

    @Test
    fun `initial state is EmptyQuery`() = runTest {
        // Given
        val viewModel = createViewModel()

        // Then
        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())
        }
    }

    @Test
    fun `query shorter than min length stays EmptyQuery without calling use case`() = runTest {
        // Given
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())

            // When
            viewModel.onQueryChange("ma")
            advanceUntilIdle()

            // Then
            expectNoEvents()
        }
        verify(searchLocations, never()).invoke(any())
    }

    @Test
    fun `valid query emits Loading then Success with mapped locations`() = runTest {
        // Given
        whenever(searchLocations("madrid")).thenReturn(Result.success(listOf(madrid)))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())

            // When
            viewModel.onQueryChange("madrid")

            // Then
            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Success(listOf(madrid.toUi())), awaitItem())
        }
    }

    @Test
    fun `empty result emits NoResults`() = runTest {
        // Given
        whenever(searchLocations("xyzxyz")).thenReturn(Result.success(emptyList()))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())

            // When
            viewModel.onQueryChange("xyzxyz")

            // Then
            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.NoResults, awaitItem())
        }
    }

    @Test
    fun `failure emits Error`() = runTest {
        // Given
        whenever(searchLocations("madrid")).thenReturn(Result.failure(IOException()))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())

            // When
            viewModel.onQueryChange("madrid")

            // Then
            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Error, awaitItem())
        }
    }

    @Test
    fun `two quick queries only search the second one`() = runTest {
        // Given
        whenever(searchLocations("paris")).thenReturn(Result.success(listOf(paris)))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())

            // When: the second query arrives before the debounce of the first one ends
            viewModel.onQueryChange("madrid")
            advanceTimeBy(100)
            viewModel.onQueryChange("paris")

            // Then
            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Success(listOf(paris.toUi())), awaitItem())
        }
        verify(searchLocations, never()).invoke("madrid")
    }

    @Test
    fun `new query cancels a request in progress and its result is never shown`() = runTest {
        // Given: the madrid request is slow
        whenever(searchLocations("madrid")).doSuspendableAnswer {
            delay(1_000)
            Result.success(listOf(madrid))
        }
        whenever(searchLocations("paris")).thenReturn(Result.success(listOf(paris)))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())

            // When: paris is typed while the madrid request is in progress
            viewModel.onQueryChange("madrid")
            assertEquals(SearchUiState.Loading, awaitItem())
            advanceTimeBy(500)
            viewModel.onQueryChange("paris")

            // Then: only paris arrives, even after the madrid request would have finished
            assertEquals(SearchUiState.Success(listOf(paris.toUi())), awaitItem())
            advanceTimeBy(2_000)
            expectNoEvents()
        }
        verify(searchLocations).invoke("madrid")
    }

    @Test
    fun `deleting below min length cancels a request in progress and its result is never shown`() = runTest {
        // Given: the madrid request is slow
        whenever(searchLocations("madrid")).doSuspendableAnswer {
            delay(1_000)
            Result.success(listOf(madrid))
        }
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())

            // When: the user deletes the text while the request is in progress
            viewModel.onQueryChange("madrid")
            assertEquals(SearchUiState.Loading, awaitItem())
            advanceTimeBy(500)
            viewModel.onQueryChange("ma")

            // Then: back to EmptyQuery and the madrid result never arrives
            assertEquals(SearchUiState.EmptyQuery, awaitItem())
            advanceTimeBy(2_000)
            expectNoEvents()
        }
    }

    @Test
    fun `retry with the same query searches again`() = runTest {
        // Given
        whenever(searchLocations("madrid"))
            .thenReturn(Result.failure(IOException()))
            .thenReturn(Result.success(listOf(madrid)))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())
            viewModel.onQueryChange("madrid")
            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Error, awaitItem())

            // When
            viewModel.retry()

            // Then
            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Success(listOf(madrid.toUi())), awaitItem())
        }
        verify(searchLocations, times(2)).invoke("madrid")
    }

    @Test
    fun `adding trailing spaces does not search again`() = runTest {
        // Given
        whenever(searchLocations("madrid")).thenReturn(Result.success(listOf(madrid)))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())
            viewModel.onQueryChange("madrid")
            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Success(listOf(madrid.toUi())), awaitItem())

            // When
            viewModel.onQueryChange("madrid ")
            advanceUntilIdle()

            // Then
            expectNoEvents()
        }
        verify(searchLocations, times(1)).invoke("madrid")
    }

    @Test
    fun `query restored from SavedStateHandle is searched again`() = runTest {
        // Given: process death restored the last query
        whenever(searchLocations("madrid")).thenReturn(Result.success(listOf(madrid)))
        val viewModel = createViewModel(SavedStateHandle(mapOf("query" to "madrid")))

        // Then
        assertEquals("madrid", viewModel.query.value)
        viewModel.uiState.test {
            assertEquals(SearchUiState.EmptyQuery, awaitItem())
            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Success(listOf(madrid.toUi())), awaitItem())
        }
    }

    private val madrid = location(id = 3117735, name = "Madrid")
    private val paris = location(id = 2988507, name = "París")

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
