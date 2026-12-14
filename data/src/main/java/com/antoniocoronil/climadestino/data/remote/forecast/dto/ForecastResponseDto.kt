package com.antoniocoronil.climadestino.data.remote.forecast.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ForecastResponseDto(
    val current: CurrentWeatherDto,
)
