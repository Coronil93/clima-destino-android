package com.antoniocoronil.climadestino.presentation.ui.search

sealed interface SearchUiState {
    data object EmptyQuery : SearchUiState
    data object Loading : SearchUiState
    data class Success(val locations: List<LocationUi>) : SearchUiState
    data object NoResults : SearchUiState
    data object Error : SearchUiState
}