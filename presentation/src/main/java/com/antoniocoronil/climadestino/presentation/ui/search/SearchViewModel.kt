package com.antoniocoronil.climadestino.presentation.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.usecase.location.SearchLocationsUseCase
import com.antoniocoronil.climadestino.domain.usecase.location.SearchLocationsUseCase.Companion.MIN_QUERY_LENGTH
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchLocations: SearchLocationsUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

    private val retryCount = MutableStateFlow(0)

    /** flatMapLatest cancels the previous search (debounce or request) when a new query arrives. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SearchUiState> =
        combine(query.map { it.trim() }.distinctUntilChanged(), retryCount) { cleanQuery, _ -> cleanQuery }
            .flatMapLatest { cleanQuery ->
                if (cleanQuery.length < MIN_QUERY_LENGTH) {
                    flowOf<SearchUiState>(SearchUiState.EmptyQuery)
                } else {
                    flow {
                        emit(SearchUiState.Loading)
                        delay(DEBOUNCE)
                        emit(searchLocations(cleanQuery).toUiState())
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, SearchUiState.EmptyQuery)

    fun onQueryChange(value: String) {
        savedStateHandle[QUERY_KEY] = value
    }

    fun retry() {
        retryCount.update { it + 1 }
    }

    private fun Result<List<Location>>.toUiState(): SearchUiState = fold(
        onSuccess = { locations ->
            if (locations.isEmpty()) SearchUiState.NoResults
            else SearchUiState.Success(locations.map { it.toUi() })
        },
        onFailure = { SearchUiState.Error },
    )

    private companion object {
        const val QUERY_KEY = "query"
        val DEBOUNCE = 300.milliseconds
    }
}
