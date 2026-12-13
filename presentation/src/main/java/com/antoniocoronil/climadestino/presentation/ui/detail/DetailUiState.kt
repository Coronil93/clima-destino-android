package com.antoniocoronil.climadestino.presentation.ui.detail

import androidx.annotation.StringRes

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data object Error : DetailUiState
    data class Success(
        val location: LocationDetailUi,
        val weather: WeatherUiState,
    ) : DetailUiState
}

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data object Error : WeatherUiState
    data class Success(val weather: WeatherUi) : WeatherUiState
}

data class LocationDetailUi(
    val name: String,
    val flag: String?,
    val subtitle: String?,
    val localTime: String?,
    val population: String?,
)

data class WeatherUi(
    val temperature: Int,
    val apparentTemperature: Int,
    val humidity: Int,
    val windSpeed: Int,
    @StringRes val conditionLabel: Int,
    val conditionEmoji: String,
)
