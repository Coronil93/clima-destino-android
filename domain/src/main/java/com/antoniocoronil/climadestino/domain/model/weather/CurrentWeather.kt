package com.antoniocoronil.climadestino.domain.model.weather

data class CurrentWeather(
    val temperature: Double,
    val apparentTemperature: Double,
    val humidity: Int,
    val condition: WeatherCondition,
    val windSpeed: Double,
)
