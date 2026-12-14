package com.antoniocoronil.climadestino.presentation.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.usecase.location.GetLocationDetailUseCase
import com.antoniocoronil.climadestino.domain.usecase.weather.GetCurrentWeatherUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val weatherUseCase: GetCurrentWeatherUseCase,
    private val locationDetailUseCase: GetLocationDetailUseCase
) : ViewModel() {

    private val locationId: Long =
        checkNotNull(savedStateHandle[ID_KEY]) { "DetailViewModel requires the '$ID_KEY' navigation argument" }

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private var location: Location? = null
    private var loadJob: Job? = null

    init {
        load()
    }

    /** Retries the whole screen (the location could not be loaded). */
    fun retry() = load()

    /** Retries only the weather card; the header stays on screen. */
    fun retryWeather() {
        val location = location ?: return
        loadJob?.cancel()
        loadJob = viewModelScope.launch { loadWeather(location) }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            _uiState.value = DetailUiState.Loading
            locationDetailUseCase(locationId).onSuccess { location ->
                    this@DetailViewModel.location = location
                    _uiState.value =
                        DetailUiState.Success(location.toDetailUi(), WeatherUiState.Loading)
                    loadWeather(location)
                }.onFailure { _uiState.value = DetailUiState.Error }
        }
    }

    private suspend fun loadWeather(location: Location) {
        updateWeather(WeatherUiState.Loading)
        weatherUseCase(location).onSuccess { updateWeather(WeatherUiState.Success(it.toUi())) }
            .onFailure { updateWeather(WeatherUiState.Error) }
    }

    private fun updateWeather(weather: WeatherUiState) {
        _uiState.update { state ->
            if (state is DetailUiState.Success) state.copy(weather = weather) else state
        }
    }

    private companion object {
        const val ID_KEY = "id"   // must match DetailDestination.id
    }
}

